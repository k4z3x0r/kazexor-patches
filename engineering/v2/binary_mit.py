"""Đối chiếu thông báo MIT trong MPP 1.x và từng MPE dạng DEX, không thực thi mã."""
import argparse
from concurrent.futures import ThreadPoolExecutor
import csv
import hashlib
import io
import json
from pathlib import Path
import re
import subprocess
import zipfile

HERE = Path(__file__).resolve().parent
HISTORY = HERE / "history"
LEDGER = HERE.parent / "binary-mit.tsv"
LEDGER_SHA256 = "7e8d2be143290ceaea32dd65c01eb1e29070616abbdd73dce98158aee919a7a7"
PINS = {
    "assets.jsonl": "34c195b95f3668e376a46bbcfc78acc8332fa64fe64f8e1be3b0894b602c6fac",
    "asset-contents.jsonl": "71bb13ddeabc5abb63e2f69bf6e0da52040b4feb727dae50f1730baf2440f93b",
    "pandadog-MIT.txt": "b7b41578ce6b8d42fd7ebbb89d7c85d0e7085cdeabf8920d8e1b68b77d60f682",
}
COLUMNS = ("tag", "sha256", "entries", "dexMpe", "expandedBytes", "namePaths",
           "creditPaths", "permissionPaths", "combinedPaths", "contiguousPaths")
DELETE = bytes(i for i in range(256) if not 97 <= i <= 122 and not 48 <= i <= 57)


def require(ok, detail):
    if not ok:
        raise ValueError(detail)


def digest(data):
    return hashlib.sha256(data).hexdigest()


def pinned(name):
    data = (HISTORY / name).read_bytes().replace(b"\r\n", b"\n")
    require(digest(data) == PINS[name], name)
    return data


def catalog():
    assets = list(map(json.loads, pinned("assets.jsonl").splitlines()))
    rows = list(map(json.loads, pinned("asset-contents.jsonl").splitlines()))
    require(len(assets) == len(rows) == len({a["tag"] for a in assets}) == 373, "Thiếu bản phát hành")
    for asset, row in zip(assets, rows, strict=True):
        tag = asset["tag"]
        require(re.fullmatch(r"v1\.\d+\.\d+(?:-dev\.\d+)?", tag) and
                asset["name"] == f"patches-{tag[1:]}.mpp" and 0 < asset["size"] < 100_000_000 and
                row["tag"] == tag and row["sha256"] == asset["sha256"] and
                row["dexMpe"] == row["mpe"] == len(asset["extensions"]), tag)
        asset["entries"] = row["entries"]
    return assets


def normalize(data):
    return data.lower().translate(None, DELETE)


def reference():
    text = pinned("pandadog-MIT.txt")
    start = text.index(b"Copyright")
    marker = text.index(b"Permission is hereby")
    return normalize(text[start:marker]), normalize(text[marker:])


def match(data, target):
    credit, permission = target
    lower = data.lower()
    if b"pandadog" not in lower and b"permission" not in lower:
        return (False,) * 5
    compact = lower.translate(None, DELETE)
    has_credit = credit in compact
    has_text = permission in compact
    return (b"pandadog" in compact, has_credit, has_text,
            has_credit and has_text, credit + permission in compact)


def load(asset, cache, download):
    path = cache / asset["name"]
    size = asset["size"]
    if path.is_file():
        require(path.stat().st_size == size, path.name)
        raw = path.read_bytes()
    else:
        require(download, f"Thiếu MPP trong bộ đệm: {path.name}")
        url = ("https://github.com/k4z3x0r/kazexor-patches/releases/download/"
               + asset["tag"] + "/" + asset["name"])
        raw = subprocess.check_output(["curl", "--disable", "--proto", "=https", "--proto-redir",
                                       "=https", "-fsSL", "--max-time", "180", "--max-filesize",
                                       str(size), "--retry", "2", url])
    require(len(raw) == size and digest(raw) == asset["sha256"], path.name)
    return raw


def scan(asset, raw, target):
    tag = asset["tag"]
    matches = [[] for _ in range(5)]
    extensions = {}
    total = 0
    count = 0
    with zipfile.ZipFile(io.BytesIO(raw)) as archive:
        names = archive.namelist()
        require(len(names) == len(set(names)) <= 10_000 and
                sum(i.file_size for i in archive.infolist()) <= 650_000_000, tag)
        for entry in archive.infolist():
            name = entry.filename
            require(name == entry.orig_filename and entry.file_size <= 150_000_000 and
                    entry.compress_type in (zipfile.ZIP_STORED, zipfile.ZIP_DEFLATED)
                    and not entry.flag_bits & 1, tag)
            if entry.is_dir():
                require(entry.file_size == 0, tag)
                continue
            content = archive.read(entry)
            require(len(content) == entry.file_size, tag)
            total += len(content)
            count += 1
            if name.lower().endswith(".mpe"):
                require(re.match(rb"dex\n\d{3}\x00", content), tag)
                extensions[name] = digest(content)
            for paths, found in zip(matches, match(content, target), strict=True):
                if found:
                    require(not re.search(r"[\t\r\n|]", name) and name[0] not in "=+-@", tag)
                    paths.append(name)
    require(count == asset["entries"] and extensions == asset["extensions"], tag)
    return (tag, asset["sha256"], count, len(extensions), total, *("|".join(sorted(m)) or "-" for m in matches))


def encode(rows):
    output = io.StringIO()
    writer = csv.writer(output, delimiter="\t", lineterminator="\n")
    writer.writerow(COLUMNS)
    writer.writerows(rows)
    return output.getvalue().encode("utf8")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--cache", type=Path, help="Thư mục chứa các MPP theo tên công bố")
    parser.add_argument("--download", action="store_true", help="Tải công khai khi thiếu tệp trong bộ đệm")
    parser.add_argument("--write", action="store_true", help="Chỉ tạo sổ mới khi chưa có tệp")
    parser.add_argument("--workers", type=int, choices=(1, 2, 3), default=2)
    args = parser.parse_args()
    assets, target = catalog(), reference()
    if args.cache is None:
        require(not args.download and not args.write, "Cần --cache")
        data = LEDGER.read_bytes().replace(b"\r\n", b"\n")
        require(digest(data) == LEDGER_SHA256, "Sai mã băm sổ MIT")
        rows = list(csv.DictReader(data.decode("utf8").splitlines(), delimiter="\t"))
        require(len(rows) == len(assets), "Thiếu kết quả")
        for r, a in zip(rows, assets, strict=True):
            require(r["tag"] == a["tag"] and r["sha256"] == a["sha256"] and
                    int(r["entries"]) == a["entries"] and int(r["dexMpe"]) == len(a["extensions"]) and
                    0 < int(r["expandedBytes"]) <= 650_000_000, a["tag"])
        print("Sổ ngoại tuyến", len(rows), "MPP", sum(int(r["dexMpe"]) for r in rows), "MPE")
        return

    def collect(asset):
        return scan(asset, load(asset, args.cache, args.download), target)

    with ThreadPoolExecutor(args.workers) as pool:
        rows = list(pool.map(collect, assets))
    report = encode(rows)
    if args.write:
        with LEDGER.open("xb") as output:
            output.write(report)
    require(report == LEDGER.read_bytes().replace(b"\r\n", b"\n"), "Sai kết quả quét")
    print("PASS", len(rows), digest(report))


if __name__ == "__main__":
    main()
