"""Kiểm kê các tệp đã được Gradle ghim mã băm. Không thực thi mã từ tệp JAR."""
import argparse
import hashlib
import json
import re
import subprocess
import tempfile
import xml.etree.ElementTree as ET
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
METADATA = "gradle/verification-metadata.xml"
REPORT = "docs/dependency-evidence.json"
PLUGIN = "software.morphe:morphe-patches-gradle-plugin:2.3.1"
PLUGIN_LICENSE = "https://github.com/MorpheApp/morphe-patches-gradle-plugin/blob/v2.3.1/LICENSE"


def require(condition, detail):
    if not condition:
        raise ValueError(detail)


def sha(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def inventory(root):
    data = ET.parse(root / METADATA)
    require(data.findtext("./{*}configuration/{*}verify-metadata") == "true", "Gradle metadata verification off")
    require(data.find("./{*}configuration/{*}trusted-artifacts") is None,
            "Unreviewed Gradle verification exception")
    result = {}
    for item in data.findall("./{*}components/{*}component"):
        coordinate = ":".join(item.attrib[k] for k in ("group", "name", "version"))
        require(coordinate not in result, "Duplicate component " + coordinate)
        files = {}
        for artifact in item.findall("{*}artifact"):
            name = artifact.attrib["name"]
            value = artifact.find("{*}sha256")
            require(name not in files and len(artifact.findall("{*}sha256")) == 1 and
                    re.fullmatch("[0-9a-f]{64}", value.attrib["value"]), "Missing or duplicate hash " + name)
            require(not list(value), "Multiple approved hashes need individual review " + name)
            files[name] = value.attrib["value"]
        require(files, "Empty coordinate " + coordinate)
        result[coordinate] = files
    return result


def resolve_license(cache, coordinate, supplemental=None):
    if coordinate == PLUGIN:
        return {"source": PLUGIN_LICENSE, "declared": ["GPL-3.0-only"], "terms": "Morphe Project Name Restriction"}
    chain = []
    current = coordinate
    while current not in {row["coordinate"] for row in chain}:
        parts = current.split(":")
        require(len(parts) == 3 and all(re.fullmatch(r"[\w.+-]+", s) and s not in (".", "..")
                                        for s in parts), "Unexpected dependency coordinate")
        poms = list(cache.joinpath(*parts).glob("*/*.pom"))
        if not poms and supplemental:
            poms = list(supplemental.joinpath(*parts).glob("*.pom"))
        require(len(poms) == 1, "Need unique POM " + current)
        pom = poms[0]
        chain.append({"coordinate": current, "sha256": sha(pom)})
        project = ET.parse(pom)
        declarations = project.findall("./{*}licenses/{*}license")
        if declarations:
            return {"pomChain": chain, "declared": [e.findtext("{*}name") for e in declarations],
                    "urls": [e.findtext("{*}url") for e in declarations]}
        parent = project.find("{*}parent")
        require(parent is not None, "No declared license " + current)
        current = ":".join(parent.findtext("{*}" + k) for k in ("groupId", "artifactId", "version"))
    raise ValueError("Cyclic POM chain " + coordinate)


def fetch_missing(cache, supplemental, report):
    """Chỉ bổ sung tệp vắng mặt vào thư mục tạm. Không ghi vào bộ nhớ đệm Gradle."""
    pins = {k: dict(v) for k, v in inventory(ROOT).items()}
    for row in report.values():
        for pom in row.get("license", {}).get("pomChain", []):
            coordinate = pom["coordinate"]
            group, name, version = coordinate.split(":")
            pins[coordinate].setdefault(f"{name}-{version}.pom", pom["sha256"])
    for coordinate, files in pins.items():
        parts = coordinate.split(":")
        require(all(re.fullmatch(r"[\w+-]+(?:\.[\w+-]+)*", s) for s in parts), coordinate)
        for filename, expected in files.items():
            require(re.fullmatch(r"[\w.+-]+", filename) and filename not in (".", ".."), filename)
            present = list(cache.joinpath(*parts).glob("*/" + filename))
            if present:
                require(all(sha(p) == expected for p in present), "Cached file mismatch " + filename)
                continue
            group, name, version = parts
            target = supplemental.joinpath(*parts, filename)
            target.parent.mkdir(parents=True, exist_ok=True)
            base = "https://repo.maven.apache.org/maven2/"
            url = base + "/".join([group.replace(".", "/"), name, version, filename])
            print("Maven Central:", filename, flush=True)
            subprocess.run(["curl", "--disable", "--proto", "=https", "--fail", "--silent", "--show-error",
                            "--location", "--proto-redir", "=https", "--max-redirs", "3",
                            "--write-out", "HTTP %{http_code}, bytes %{size_download}, redirects %{num_redirects}\\n",
                            "--max-time", "90", "--retry", "2", "--output", str(target), url], check=True)
            actual = sha(target)
            require(actual == expected, f"Downloaded file mismatch {filename}: {actual} expected {expected}")


def generate(cache, supplemental=None):
    records = {}
    for coordinate, files in inventory(ROOT).items():
        parts = coordinate.split(":")
        require(all(re.fullmatch(r"[\w.+-]+", s) and s not in (".", "..") for s in parts), coordinate)
        entry = {"files": files}
        for name, expected in files.items():
            require(re.fullmatch(r"[\w.+-]+", name) and name not in (".", ".."), name)
            matched = [p for p in cache.joinpath(*parts).glob("*/" + name) if sha(p) == expected]
            if not matched and supplemental:
                file = supplemental.joinpath(*parts, name)
                if file.is_file() and sha(file) == expected:
                    matched = [file]
            require(matched, "Missing verified artifact " + name)
            if name.endswith(".jar"):
                with zipfile.ZipFile(matched[0]) as jar:
                    notices = {key: hashlib.sha256(jar.read(key)).hexdigest() for key in jar.namelist()
                               if re.search(r"(^|/)(LICENSE|NOTICE|COPYING)([.-].*)?$", key, re.I)}
                    if notices:
                        entry.setdefault("embeddedNotices", {})[name] = notices
        if any(f.endswith((".jar", ".signature")) for f in files):
            entry["license"] = resolve_license(cache, coordinate, supplemental)
        records[coordinate] = entry
    return records


def verify(root):
    actual = json.loads((root / REPORT).read_bytes())
    expected = inventory(root)
    require(set(actual) == set(expected), "Dependency evidence coverage changed")
    for component, files in expected.items():
        row = actual[component]
        require(row["files"] == files, "Dependency hash drift " + component)
        if all(name.endswith((".module", ".pom")) for name in files):
            continue
        declaration = row.get("license", {})
        labels = declaration.get("declared", [])
        require(isinstance(labels, list) and labels and all(isinstance(v, str) and v.strip() and
                v.casefold().strip() not in {"unknown", "none", "noassertion", "unverified"} for v in labels),
                "Missing license " + component)
        if component == PLUGIN:
            require(declaration.get("source") == PLUGIN_LICENSE and labels == ["GPL-3.0-only"] and
                    declaration.get("terms") == "Morphe Project Name Restriction", "Plugin terms missing")
            continue
        urls = declaration.get("urls", [])
        require(len(urls) == len(labels) and all(re.fullmatch(r"https?://\S+", url) for url in urls),
                "Invalid license reference " + component)
        chain = declaration.get("pomChain", [])
        require(chain and chain[0]["coordinate"] == component, "Unrelated license " + component)
        require(len({p["coordinate"] for p in chain}) == len(chain), "Cyclic POM chain " + component)
        for index, pom in enumerate(chain):
            require(re.fullmatch("[0-9a-f]{64}", pom["sha256"]), "Invalid POM evidence")
            require(pom["coordinate"] in expected, "Unknown POM " + component)
            pins = expected[pom["coordinate"]]
            pinned_poms = [h for name, h in pins.items() if name.endswith(".pom")]
            if pinned_poms:
                require(pom["sha256"] in pinned_poms, "POM digest mismatch " + component)
            else:
                require(index == 0 and any(name.endswith(".module") for name in pins),
                        "Unpinned POM parent " + component)
        for archive, notices in row.get("embeddedNotices", {}).items():
            require(archive in files and archive.endswith(".jar") and notices and
                    all(re.fullmatch("[0-9a-f]{64}", value) for value in notices.values()),
                    "Invalid notice evidence " + component)
    return len(expected), sum(map(len, expected.values()))


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--cache", type=Path, help="Đường dẫn Gradle caches/modules-2/files-2.1 đã phân giải")
    parser.add_argument("--output", type=Path, help="Ghi bản đối chiếu riêng để rà soát")
    parser.add_argument("--complete-from-central", action="store_true",
                        help="Đối chiếu tệp thiếu bằng Maven Central trong thư mục tạm")
    args = parser.parse_args()
    if args.complete_from_central and (args.output or not args.cache):
        parser.error("Chỉ bổ sung khi kiểm tra bộ nhớ đệm với hồ sơ đã duyệt")
    if args.output:
        if not args.cache or args.output.resolve() == (ROOT / REPORT).resolve():
            parser.error("Dùng tệp đầu ra riêng, không tự thay bằng chứng đã duyệt")
        args.output.write_text(json.dumps(generate(args.cache), indent=2, ensure_ascii=False) + "\n",
                               encoding="utf8", newline="\n")
    else:
        print(verify(ROOT))
        if args.cache:
            report = json.loads((ROOT / REPORT).read_bytes())
            with tempfile.TemporaryDirectory() as temp:
                if args.complete_from_central:
                    fetch_missing(args.cache, Path(temp), report)
                require(generate(args.cache, Path(temp)) == report,
                        "Gradle cache or POM license chain differs from reviewed evidence")
            print("PASS: artifacts, license declarations, POM parents and embedded notices")
