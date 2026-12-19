"""Đối chiếu nội dung nén trong nguồn với chuỗi DEX của MPE, không chạy mã 1.x."""
import argparse
import base64
import gzip
import io
import json
import re
import struct
import subprocess
import time
import zipfile
from pathlib import Path

from translation_outputs import CACHES
from verify_history import HERE, HISTORY, digest, git, read_tree, require, rows

TARGET = HISTORY / "packed-claims.json"


def strings(data, limit=1024):
    require(data.startswith(b"dex\n") and struct.unpack_from("<I", data, 32)[0] == len(data), "Sai DEX")
    count, offset = struct.unpack_from("<II", data, 56)
    require(0 < count < 1_000_000 and offset + 4 * count <= len(data), "Sai bảng chuỗi")
    for i in range(count):
        pos, = struct.unpack_from("<I", data, offset + 4 * i)
        for _ in range(5):
            pos += 1
            if data[pos-1] < 128:
                break
        else:
            raise ValueError("Sai chiều dài chuỗi")
        end = data.index(b"\0", pos)
        if limit is None or end - pos <= limit:
            yield data[pos:end]


def inspect(oid):
    text = git("cat-file", "blob", oid).decode()
    block = text.split("String[] PACKED_CHUNKS = new String[] {", 1)[1].split("\n    };", 1)[0]
    chunks = json.loads("[" + block + "]")
    packed = base64.b64decode("".join(chunks), validate=True)
    with gzip.GzipFile(fileobj=io.BytesIO(packed)) as stream:
        raw = stream.read(20_000_001)
    require(len(raw) <= 20_000_000 and raw.endswith(b"\n"), oid)
    lines = raw[:-1].decode().split("\n")
    require(len(lines) == 60 and all("\t" in line for line in lines), oid)
    cells = sum(bool(re.search(r"clean[\s‐‑–_-]*room", value, re.I))
                for line in lines for value in line.split("\t")[1:])
    return dict(claimCells=cells, chunks=len(chunks), unpackedSHA256=digest(raw)), chunks


def published(asset, affected, cache):
    tag, name, size = asset["tag"], asset["name"], asset["size"]
    require(re.fullmatch(r"v\d+\.\d+\.\d+(-dev\.\d+)?", tag) and
            name == "patches-" + tag[1:] + ".mpp" and 0 < size < 100_000_000, tag)
    url = "https://github.com/k4z3x0r/kazexor-patches/releases/download/" + tag + "/" + name
    if cache and (cache / name).is_file():
        data = (cache / name).read_bytes()
    else:
        data = subprocess.check_output(["curl", "--disable", "--proto", "=https", "--proto-redir", "=https",
                                        "-fsSL", "--max-filesize", str(size), "--max-time", "180",
                                        "--retry", "3", url])
        time.sleep(0.3)
    require(len(data) == size and digest(data) == asset["sha256"], tag)
    hits = {}
    with zipfile.ZipFile(io.BytesIO(data)) as archive:
        require(len(archive.namelist()) == len(set(archive.namelist())) and
                sum(i.file_size for i in archive.infolist()) < 650_000_000, tag)
        for app, chunks in affected.items():
            path = "extensions/" + app + ".mpe"
            body = archive.read(path)
            require(digest(body) == asset["extensions"][path], path)
            entries = set(strings(body))
            hits[app] = sum(chunk.encode("ascii") in entries for chunk in chunks)
    return hits


def evidence(collect=None, cache=None):
    tags = rows("tags.jsonl")
    assets = {r["tag"]: r for r in rows("assets.jsonl")}
    paths = sorted(p for p in read_tree(CACHES) if p.endswith("/AuroraAppL10nGenerated.java"))
    require(len(paths) == 20, "Sai nhóm ứng dụng")
    queries = [r["commit"] + ":" + p for r in tags for p in paths]
    ids = subprocess.check_output(["git", "cat-file", "--batch-check=%(objectname)"], cwd=HERE,
                                  input=("\n".join(queries) + "\n").encode()).decode().splitlines()
    require(len(ids) == len(queries), "Không đủ truy vấn Git")
    prepared, report, matches = {}, {}, {}
    saved = {} if collect else json.loads(TARGET.read_bytes())["matches"]
    for i, row in enumerate(tags):
        tag = row["tag"]
        found = {}
        for j, path in enumerate(paths):
            oid = ids[i * len(paths) + j]
            if oid.endswith(" missing"):
                continue
            if oid not in prepared:
                prepared[oid] = inspect(oid)
            record, parts = prepared[oid]
            if record["claimCells"]:
                app = path.split("/")[1]
                report.setdefault(tag, {})[app] = dict(blob=oid, **record)
                found[app] = parts
        if not found or not row["release"]:
            continue
        asset = assets[tag]
        if collect:
            require(re.fullmatch(r"v\d+\.\d+\.\d+(-dev\.\d+)?", tag), tag)
            file = collect / (tag + ".json")
            if not file.exists():
                result = dict(sha256=asset["sha256"], chunksFound=published(asset, found, cache))
                with file.open("x", encoding="utf8", newline="\n") as out:
                    out.write(json.dumps(result) + "\n")
            match = json.loads(file.read_bytes())
            print(tag, match["chunksFound"], flush=True)
        else:
            match = saved[tag]
        require(match["sha256"] == asset["sha256"] and match["chunksFound"].keys() == found.keys() and
                all(match["chunksFound"][app] == len(chunks) for app, chunks in found.items()), tag)
        matches[tag] = match
    return dict(paths=paths, distinctTables=len(prepared), tags=report, matches=matches)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--collect", type=Path)
    parser.add_argument("--cache", type=Path)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    if args.collect:
        args.collect.mkdir(exist_ok=True)
    result = evidence(args.collect, args.cache)
    require(digest(json.dumps(result, sort_keys=True, separators=(",", ":")).encode()) ==
            "df76c4ab92e2a465a7a14c0d9f82be6c5cb522569397f77a6d0ae5097f9e7bdb", "Sai kết quả đối chiếu MPE")
    if args.output:
        require(args.collect, "Cần đọc trực tiếp MPP")
        with args.output.open("x", encoding="utf8", newline="\n") as stream:
            stream.write(json.dumps(result, indent=2) + "\n")
    else:
        require(json.loads(TARGET.read_bytes()) == result, "Sai bằng chứng chuỗi nén")
    print(len(result["tags"]), len(result["matches"]), result["distinctTables"])
