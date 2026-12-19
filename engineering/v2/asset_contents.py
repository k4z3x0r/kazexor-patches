"""Chỉ đọc các mục ZIP của MPP đã ghim, không nạp lớp hay ghi nhị phân ra đĩa."""
import argparse
import concurrent.futures
import io
import json
import re
import subprocess
import time
import zipfile
from pathlib import Path

from language_sources import DATA, SUMMARY
from verify_history import HISTORY, digest, git, require, rows


def references():
    data = json.loads(SUMMARY.read_bytes())
    tags = {r["tag"] for r in data["tags"] if r["releaseId"]}
    selected = rows("assets.jsonl")
    require(len(selected) == 373 and sum(r["tag"] in tags for r in selected) == len(tags) == 289,
            "Phạm vi dữ liệu không khớp")
    table = data["sources"][DATA]
    binary = git("cat-file", "blob", table["sourceBlob"])
    codes = {line.partition(b"\t")[0] for line in binary.splitlines()[1:] if line}
    require(digest(binary) == table["sha256"] and len(codes) == 7928, DATA)
    exact = {table["sha256"]} | {r["sha256"] for r in data["registries"].values()}
    require(len(exact) == 7, "Thiếu phiên bản dữ liệu")
    return selected, codes, exact, binary.splitlines()[0]


def scan(asset, codes, exact, header, cache):
    tag, name, size = asset["tag"], asset["name"], asset["size"]
    require(re.fullmatch(r"v[0-9]+(?:\.[0-9]+){2}(?:-dev\.[0-9]+)?", tag)
            and name == "patches-" + tag[1:] + ".mpp" and 0 < size < 100_000_000, tag)
    url = "https://github.com/k4z3x0r/kazexor-patches/releases/download/" + tag + "/" + name
    if cache and (cache / name).is_file():
        data = (cache / name).read_bytes()
    else:
        data = subprocess.check_output(["curl", "--disable", "--proto", "=https", "--proto-redir", "=https",
                                        "-fsSL", "--max-filesize", str(size), "--max-time", "180",
                                        "--retry", "3", url])
    require(len(data) == size and digest(data) == asset["sha256"], tag)
    result = dict(tag=tag, sha256=asset["sha256"], entries=0, mpe=0, dexMpe=0, exactFiles=0, headers=0,
                  registryFields=0, suspectFilenames=0, claimEntries=0, maxMpeCodes=0, unionMpeCodes=0)
    union, extensions = set(), {}
    with zipfile.ZipFile(io.BytesIO(data)) as archive:
        names = archive.namelist()
        require(len(names) == len(set(names)) and sum(x.file_size for x in archive.infolist()) < 650_000_000, tag)
        for entry in archive.infolist():
            if entry.is_dir():
                continue
            content = archive.read(entry)
            sha = digest(content)
            result["entries"] += 1
            result["exactFiles"] += sha in exact
            result["headers"] += header in content
            result["registryFields"] += b'"iso639_3"' in content
            result["suspectFilenames"] += bool(re.search(r"iso[-_]?639[-_]?3|global-language-registry", entry.filename, re.I))
            lower = content.lower()
            result["claimEntries"] += any(key in lower for key in
                                          (b"clean-room", b"clean room", b"cleanroom", b"clean_room"))
            if entry.filename.endswith(".mpe"):
                extensions[entry.filename] = sha
                result["mpe"] += 1
                if content.startswith(b"dex\n"):
                    result["dexMpe"] += 1
                    found = codes.intersection(re.findall(rb"\x03([a-z]{3})\x00", content))
                    union.update(found)
                    result["maxMpeCodes"] = max(result["maxMpeCodes"], len(found))
    require(extensions == asset["extensions"], tag)
    result["unionMpeCodes"] = len(union)
    return result


def verify(report, selected):
    require(len(report) == len(selected) == 373, "Thiếu kết quả")
    for row, item in zip(report, selected, strict=True):
        require(row["tag"] == item["tag"] and row["sha256"] == item["sha256"] and
                row["entries"] >= row["mpe"] == len(item["extensions"]) >= row["dexMpe"] >= 0 and
                0 <= row["maxMpeCodes"] <= row["unionMpeCodes"] <= 7928 and
                all(type(v) is int and 0 <= v <= row["entries"] for k, v in row.items()
                    if k not in ("tag", "sha256", "maxMpeCodes", "unionMpeCodes")), item["tag"])
    canonical = "".join(json.dumps(r, separators=(",", ":")) + "\n" for r in report)
    require(digest(canonical.encode()) == "71bb13ddeabc5abb63e2f69bf6e0da52040b4feb727dae50f1730baf2440f93b",
            "Sai nội dung hồ sơ tài sản")
    print("SHA-256", digest(canonical.encode()))
    for key in report[0]:
        if type(report[0][key]) is int:
            print(key, sum(r[key] for r in report), max(r[key] for r in report), sum(bool(r[key]) for r in report))
    return canonical


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--collect", type=Path)
    parser.add_argument("--cache", type=Path)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    selected, codes, exact, header = references()
    if args.collect:
        args.collect.mkdir(exist_ok=True)

        def collect(asset):
            tag = asset["tag"]
            require(re.fullmatch(r"v[0-9a-z.-]+", tag), "Tên thẻ")
            path = args.collect / (tag + ".json")
            if not path.exists():
                try:
                    record = scan(asset, codes, exact, header, args.cache)
                    with path.open("x", encoding="utf8", newline="\n") as out:
                        out.write(json.dumps(record, separators=(",", ":")) + "\n")
                    print(tag, "PASS", flush=True)
                except (ValueError, OSError, subprocess.CalledProcessError, zipfile.BadZipFile) as error:
                    print(tag, "FAIL", type(error).__name__, flush=True)
                    return None
                time.sleep(0.4)
            return json.loads(path.read_bytes())

        with concurrent.futures.ThreadPoolExecutor(max_workers=2) as pool:
            report = list(pool.map(collect, selected))
        require(None not in report, "Thiếu lượt, cần thử lại")
        result = verify(report, selected)
        if args.output:
            with args.output.open("x", encoding="utf8", newline="\n") as stream:
                stream.write(result)
    else:
        verify(rows("asset-contents.jsonl"), selected)
