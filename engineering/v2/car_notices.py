"""Đối chiếu giấy phép AndroidX Car App ở từng thẻ và từng gói cục bộ, chỉ đọc."""
import argparse
import csv
import io
from pathlib import Path
import re
import subprocess
from zipfile import ZipFile

from verify_history import HERE, HISTORY, digest, require, rows

NOTICE = "car-app-ports/LICENSE.androidx-car-app.txt"
SOURCE = "patches/src/main/resources/" + NOTICE
REPORT = HISTORY / "car-notices.tsv"
END = b"END OF TERMS AND CONDITIONS"


def terms(data):
    require(data.count(END) == 1, "Thiếu hoặc trùng kết thúc điều khoản")
    return b" ".join(data.partition(END)[0].split())


def source_index(tags):
    requests = []
    for item in tags:
        require(re.fullmatch(r"[0-9a-f]{40}", item["commit"]), item["tag"])
        requests.append(item["commit"] + ":" + SOURCE)
    commits = subprocess.check_output(["git", "cat-file", "--batch-check=%(objecttype)"], cwd=HERE,
                                      input="".join(t["commit"] + "\n" for t in tags).encode())
    require(commits.splitlines() == [b"commit"] * len(tags), "Thiếu commit lịch sử")
    output = subprocess.check_output(["git", "cat-file", "--batch"], cwd=HERE,
                                     input=("\n".join(requests) + "\n").encode())
    stream = io.BytesIO(output)
    result = {}
    for request, item in zip(requests, tags, strict=True):
        header = stream.readline().rstrip(b"\n")
        if header == (request + " missing").encode():
            data = None
        else:
            require(re.fullmatch(rb"[0-9a-f]{40} blob [0-9]+", header), item["tag"])
            size = int(header.split()[-1])
            require(0 < size < 100_000, item["tag"])
            data = stream.read(size)
            require(len(data) == size and stream.read(1) == b"\n", item["tag"])
        result[item["tag"]] = data
    require(not stream.read(), "Dữ liệu Git thừa")
    return result


def inspect_asset(asset, folder):
    name = asset["name"]
    require(re.fullmatch(r"patches-\d+\.\d+\.\d+(?:-dev\.\d+)?\.mpp", name)
            and name == "patches-" + asset["tag"][1:] + ".mpp", "Sai tên MPP")
    path = folder / name
    require(not path.is_symlink() and path.stat().st_size == asset["size"] < 100_000_000, name)
    raw = path.read_bytes()
    require(digest(raw) == asset["sha256"], "Sai băm " + name)
    with ZipFile(io.BytesIO(raw)) as archive:
        matches = [entry for entry in archive.infolist() if entry.filename == NOTICE]
        require(len(matches) == int(NOTICE in asset["notices"]), "Sai số mục " + name)
        if not matches:
            return None
        require(0 < matches[0].file_size < 100_000, name)
        return archive.read(matches[0])


def generate(folder):
    tags = rows("tags.jsonl")
    assets = rows("assets.jsonl")
    by_tag = {a["tag"]: a for a in assets}
    require(len(tags) == len({r["tag"] for r in tags}) == 378 and len(assets) == len(by_tag) == 373
            and set(by_tag) == {t["tag"] for t in tags if t["release"]}, "Sai phạm vi")
    source = source_index(tags)
    reference = terms((HERE.parents[1] / "licenses/Apache-2.0.txt").read_bytes())
    text = io.StringIO()
    writer = csv.writer(text, delimiter="\t", lineterminator="\n")
    writer.writerow(["tag", "commit", "mppSha256", "sourceNoticeSha256", "mppNoticeSha256", "result"])
    for item in tags:
        tag, commit = item["tag"], item["commit"]
        original, asset = source[tag], by_tag.get(tag)
        if original is not None:
            require(terms(original) == reference, "Khác điều khoản Apache " + tag)
        packaged = None
        if asset:
            require(asset["commit"] == commit, tag)
            packaged = inspect_asset(asset, folder)
            require(original == packaged, "Nội dung nguồn khác gói " + tag)
        result = "TAG_ONLY" if not asset else "MATCH" if packaged is not None else "PATH_ABSENT"
        writer.writerow([tag, commit, asset["sha256"] if asset else "-", digest(original) if original else "-",
                         digest(packaged) if packaged else "-", result])
    return text.getvalue()


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("cache", type=Path)
    parser.add_argument("--write", action="store_true")
    args = parser.parse_args()
    report = generate(args.cache)
    if args.write:
        with REPORT.open("x", encoding="utf8", newline="\n") as out:
            out.write(report)
    require(REPORT.read_text(encoding="utf8") == report, "Sai sổ AndroidX")
    print("PASS", digest(report.encode()))
