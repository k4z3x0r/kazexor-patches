"""Đối chiếu hai bản đóng gói giống nhau, một bản chọn tính năng và một bản bỏ chọn."""
import argparse
import hashlib
import json
import re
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
    args = parser.parse_args()
    result = {app: compare(ROOT, args.inputs, args.build_tools, app,
                           args.zalo_patched if app == "zalo" else None) for app in ("locket", "zalo")}
    with args.output.open("x", encoding="utf8", newline="\n") as stream:
        stream.write(json.dumps(result, indent=2) + "\n")
    print(json.dumps(result))
