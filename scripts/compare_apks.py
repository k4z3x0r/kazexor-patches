"""Đối chiếu hai bản đóng gói giống nhau, một bản chọn tính năng và một bản bỏ chọn."""
import argparse
import hashlib
import json
import re
import subprocess
import zipfile
from pathlib import Path

from validate_stock import ROOT, require, run, sha


def entries(file):
    with zipfile.ZipFile(file) as archive:
        require(len(set(archive.namelist())) == len(archive.namelist()), "Duplicate APK entry")
        result = {}
        for name in archive.namelist():
            with archive.open(name) as stream:
                result[name] = hashlib.file_digest(stream, "sha256").hexdigest()
        return result


def resource_names(raw):
    result = {}
    for line in raw.splitlines():
        match = re.fullmatch(r"\s*resource (0x[0-9a-fA-F]+) (\S+).*", line)
        if match:
            require(match[1] not in result, "Duplicate resource ID")
            result[match[1]] = match[2]
    require(result, "No resource table")
    return result


def logical_table(dumps):
    """Giữ nguyên từng cấu hình. Chỉ quy đổi tham chiếu kiểu có tên đã đối chiếu."""
    names, ids, rows = {}, {}, {}
    for raw in dumps:
        resource = current = None
        for line in raw.replace("\r\n", "\n").split("\n"):
            if line.startswith("    resource "):
                _, rid, name, *flags = line.split()
                require(names.setdefault(name, rid) == rid and ids.setdefault(rid, name) == name,
                        "Conflicting split resource identity")
                resource, current = (rid, name, tuple(flags)), None
            elif line.startswith("      ("):
                qualifier, separator, value = line.strip().partition(")")
                require(resource and separator, "Invalid resource configuration")
                current = (resource, qualifier)
                require(current not in rows, "Duplicate split configuration")
                rows[current] = [value]
            elif current and (line.startswith("        ") or (line.startswith("      ") and
                              resource[1].startswith(("string/", "plurals/", "array/")))):
                rows[current].append(line)
            elif line.strip():
                require(line.startswith(("Binary APK", "Package ", "  type ")), "Unknown resource format")
                resource = current = None
    require(rows, "Empty split table")
    return names, rows


def normalize_style(line, names):
    def parent(match):
        require(names.get(match[1]) == match[2], "Style parent mismatch")
        return "parent=" + match[2]

    def attribute(match):
        require(names.get("attr/" + match[1]) == match[2], "Style attribute mismatch")
        return match[2] + "="

    line = re.sub(r"parent=([\w.]+/[\w.]+) \((0x[0-9a-f]+)\)", parent, line)
    line = re.sub(r"(?<= )([\w.]+)\((0x[0-9a-f]+)\)=", attribute, line)
    return re.sub(r"(?<=@)[\w.]+/[\w.]+", lambda m: names.get(m[0], m[0]), line)


def compare_tables(stock, merged):
    names, rows = logical_table(stock)
    after, values = logical_table([merged])
    require("xml/splits0" in names and after == {k: v for k, v in names.items() if k != "xml/splits0"},
            "Unexpected merged resource names")
    removed = rows.keys() - values.keys()
    require(len(removed) == 1 and next(iter(removed))[0][1] == "xml/splits0" and
            not values.keys() - rows.keys(), "Unexpected merged configurations")
    resolved = 0
    for key, lines in values.items():
        if rows[key] != lines:
            require(key[0][1].startswith("style/") and
                    [normalize_style(line, names) for line in rows[key]] ==
                    [normalize_style(line, after) for line in lines], "Changed merged resource value")
            resolved += 1
    return dict(stockNames=len(names), mergedNames=len(after), stockConfigurations=len(rows),
                mergedConfigurations=len(values), normalizedStyles=resolved)


def check_merge(root, folder, tools, inputs, app, record):
    spec = json.loads((root / "docs/compatibility/stock.json").read_bytes())[app]
    aapt = tools / ("aapt2.exe" if (tools / "aapt2.exe").is_file() else "aapt2")
    control = inputs / f"{app}-control.apk"
    require(sha(control) == record["control"]["signed"], "Wrong merge control")
    dumps, original = [], {}

    def resources(path):
        # Không đưa giá trị tài nguyên vào nhật ký khi công cụ thất bại.
        result = subprocess.run([aapt, "dump", "resources", path], capture_output=True)
        require(result.returncode == 0 and not result.stderr, "Cannot read merge resources")
        return result.stdout.decode("utf-8")

    def payload(members):
        return {k: v for k, v in members.items() if k not in {"AndroidManifest.xml", "resources.arsc",
                "META-INF/MANIFEST.MF"} and not re.fullmatch(r"META-INF/[^/]+\.(SF|RSA|DSA|EC)", k)}

    for part, expected in spec["parts"].items():
        path = folder / app / part
        require(sha(path) == expected, "Unexpected split input")
        members = entries(path)
        if "resources.arsc" in members:
            dumps.append(resources(path))
        for key, value in payload(members).items():
            require(original.setdefault(key, value) == value, "Conflicting split payload")
    merged = payload(entries(control))
    removed = {"res/xml/splits0.xml", "stamp-cert-sha256"}
    require(original.keys() - merged.keys() == removed and
            merged == {k: v for k, v in original.items() if k not in removed}, "Unexpected merge payload")
    return dict(compare_tables(dumps, resources(control)),
                stockFiles=len(original), mergedFiles=len(merged), removed=sorted(removed))



def compare(root, inputs, tools, app, patched=None):
    def tool(name, ext):
        win = tools / (name + ext)
        return win if win.exists() else tools / name
    runtime = json.loads((root / "engineering/runtime.json").read_bytes())
    baseline = json.loads((root / "docs/compatibility/stock.json").read_bytes())
    validation = json.loads((root / "engineering/validation.json").read_bytes())
    xml = "res/xml/" + ("sharing_shortcut" if app == "zalo" else "locket_widget_info") + ".xml"
    archives, tables, records = [], [], []
    for variant in ("control", "test"):
        path = patched if variant == "test" and patched is not None else inputs / f"{app}-{variant}.apk"
        cert = run(tool("apksigner", ".bat"), "verify", "--print-certs", path)
        require(re.findall(r"Signer #\d+ certificate SHA-256 digest: (\w+)", cert) ==
                [runtime["testCertificateSHA256"]], "Unexpected test signer")
        run(tool("zipalign", ".exe"), "-c", "-p", "4", path)
        info = run(tool("aapt2", ".exe"), "dump", "badging", path).splitlines()[0]
        require(all(f"{k}='{baseline[app][k]}'" in info for k in ("name", "versionCode", "versionName")),
                "Wrong package")
        filemap = entries(path)
        archives.append(filemap)
        table = run(tool("aapt2", ".exe"), "dump", "resources", path)
        tables.append(resource_names(table))
        records.append({"signed": sha(path), "table": filemap["resources.arsc"], "xml": filemap[xml],
                        "manifest": filemap["AndroidManifest.xml"]})
    control, test = archives
    require(records[1]["signed"] == runtime[app]["signed"], "Wrong patched file")
    require(control.keys() == test.keys(), "File list mismatch")
    signature_files = {"META-INF/MANIFEST.MF", "META-INF/V2-LOCAL.RSA", "META-INF/V2-LOCAL.SF"}
    changes = sorted(k for k in control if control[k] != test[k] and k not in signature_files)
    require(xml in changes and set(changes) <= {xml, "resources.arsc"}, "Unexpected APK change")
    require(tables[0].keys() == tables[1].keys(), "Resource IDs changed")
    changed_names = sum(tables[0][key] != tables[1][key] for key in tables[0])
    dex = sum(key.endswith(".dex") for key in control)
    require(dex == validation["apps"][app]["dexUnchanged"], "Unexpected DEX count")
    return dict(control=records[0], patched=records[1], changedEntries=changes,
                archiveEntries=len(control), dexUnchanged=dex, resourceIds=len(tables[0]),
                renamedResources=changed_names, tableUnchanged=control["resources.arsc"] == test["resources.arsc"])


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("inputs", type=Path)
    parser.add_argument("build_tools", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--zalo-patched", type=Path, help="APK Zalo ký thử từ lần dựng phân biệt hoa thường")
    parser.add_argument("--stock-dir", type=Path, help="Đối chiếu thêm các phần gốc trước khi gộp")
    args = parser.parse_args()
    result = {app: compare(ROOT, args.inputs, args.build_tools, app,
                           args.zalo_patched if app == "zalo" else None) for app in ("locket", "zalo")}
    if args.stock_dir:
        for app, record in result.items():
            record["merge"] = check_merge(ROOT, args.stock_dir, args.build_tools, args.inputs, app, record)
    with args.output.open("x", encoding="utf8", newline="\n") as stream:
        stream.write(json.dumps(result, indent=2) + "\n")
    print(json.dumps(result))
