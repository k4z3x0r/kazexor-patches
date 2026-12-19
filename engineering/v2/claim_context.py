"""Tách bằng chứng về nhãn 1.x không được chỉ ra ở bước rà tài liệu ban đầu."""
import argparse
import io
import json
import re
import subprocess
import time
import zipfile
from pathlib import Path

from packed_claims import strings
from verify_history import HISTORY, digest, require, rows

PATTERN = re.compile(rb"clean[- _]?room", re.I)


def inspect(asset):
    tag, name, size = asset["tag"], asset["name"], asset["size"]
    require(re.fullmatch(r"v\d+\.\d+\.\d+(-dev\.\d+)?", tag) and
            name == "patches-" + tag[1:] + ".mpp" and 0 < size < 100_000_000, tag)
    url = "https://github.com/k4z3x0r/kazexor-patches/releases/download/" + tag + "/" + name
    data = subprocess.check_output(["curl", "--disable", "--proto", "=https", "--proto-redir", "=https",
                                    "-fsSL", "--max-filesize", str(size), "--max-time", "180", "--retry", "3", url])
    require(len(data) == size and digest(data) == asset["sha256"], tag)
    entries = {}
    with zipfile.ZipFile(io.BytesIO(data)) as archive:
        require(len(archive.namelist()) == len(set(archive.namelist())) and
                sum(i.file_size for i in archive.infolist()) < 650_000_000, tag)
        for item in archive.infolist():
            content = archive.read(item)
            if not PATTERN.search(content):
                continue
            matches = []
            if content.startswith(b"dex\n"):
                matches = [s for s in strings(content, limit=None) if PATTERN.search(s)]
            entries[item.filename] = dict(sha256=digest(content), dexStrings=sorted(digest(s) for s in matches))
            for value in matches:
                hit = PATTERN.search(value)
                print(tag, item.filename, digest(value)[:12],
                      repr(value[max(0, hit.start()-38):hit.end()+42]), flush=True)
    return dict(tag=tag, entries=entries)


def run(collect=None):
    tags = {r["tag"]: r for r in rows("tags.jsonl")}
    assets = {r["tag"]: r for r in rows("assets.jsonl")}
    subset = {r["tag"]: r["claimEntries"] for r in rows("asset-contents.jsonl")
              if r["claimEntries"] and not tags[r["tag"]]["claimMatches"]}
    require(len(subset) == 62, "Sai số thẻ cần xem thêm")
    if collect:
        collect.mkdir(exist_ok=True)
        report = []
        for tag in subset:
            require(re.fullmatch(r"v\d+\.\d+\.\d+", tag), tag)
            path = collect / (tag + ".json")
            if not path.exists():
                result = inspect(assets[tag])
                with path.open("x", encoding="utf8", newline="\n") as out:
                    out.write(json.dumps(result, separators=(",", ":")) + "\n")
                time.sleep(0.3)
            report.append(json.loads(path.read_bytes()))
    else:
        report = rows("claim-context.jsonl")
    require([r["tag"] for r in report] == list(subset), "Sai tập bằng chứng")
    for row in report:
        tag = row["tag"]
        require(len(row["entries"]) == subset[tag], tag)
        for path, item in row["entries"].items():
            if path.endswith(".mpe"):
                require(item["sha256"] == assets[tag]["extensions"][path], path)
    return "".join(json.dumps(r, separators=(",", ":")) + "\n" for r in report)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--collect", type=Path)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    text = run(args.collect)
    require(digest(text.encode()) == "82b5bdc328b2248715c189e93e88e469b7d0aca57ff194caa93aad8c1cf8df8f",
            "Kết quả kiểm tra ngữ cảnh đã thay đổi")
    if args.output:
        require(args.collect, "Cần đọc MPP")
        with args.output.open("x", encoding="utf8", newline="\n") as out:
            out.write(text)
    print(digest(text.encode()))
