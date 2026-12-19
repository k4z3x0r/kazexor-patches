"""Đối chiếu tên lớp giao diện đã biên dịch với sổ nguồn, không chạy mã 1.x."""
import argparse
import collections
import csv
import io
from pathlib import Path
import re
import subprocess
import tempfile
import zipfile

from binary_mit import catalog, digest, load, require
from dev_followup import REV, SHA, TAG

ROOT = Path(__file__).resolve().parents[2]
LEDGER = ROOT / "engineering/glass-classes.tsv"
LEDGER_HASH = "0c874a09f313f3049d276ddff015fcbdc828cb7f043d0b3dbaef7d9ee32921b3"
PREFIX = "app/zaxor/extension/zalo/navigation/liquidglass/"
SOURCE = "extensions/zalo/src/main/java/" + PREFIX + "LiquidGlassView.java"
EXT = "extensions/zalo.mpe"
LAST_MPE = "971c9e4bc35c9441664763b4eb4bba73586bc3ae07b48c87a0aac4d2230c8152"
COLUMNS = ("tag", "commit", "scope", "sourceBlob", "mppSha256", "mpeSha256", "classDefined", "topLevelClasses")


def definitions(data):
    names = re.findall(rb"^  Class descriptor\s*: 'L([^'\r\n]+);'\r?$", data, re.M)
    require(names and len(names) == len(set(names)) == len(re.findall(rb"^  Class descriptor\b", data, re.M)),
            "Thiếu hoặc trùng khai báo lớp")
    return sorted(name[len(PREFIX):].decode("ascii") for name in names
                  if name.startswith(PREFIX.encode()) and b"$" not in name and b"/" not in name[len(PREFIX):])


def inspect(raw, expected, tool, temp):
    with zipfile.ZipFile(io.BytesIO(raw)) as archive:
        require(archive.namelist().count(EXT) == 1, "Sai số phần mở rộng Zalo")
        info = archive.getinfo(EXT)
        require(info.orig_filename == EXT and 0 < info.file_size <= 150_000_000, "Sai mục Zalo")
        data = archive.read(info)
    require(digest(data) == expected and data.startswith(b"dex\n"), "Sai băm MPE")
    path = temp / "classes.dex"
    path.write_bytes(data)
    result = subprocess.run([tool, path], capture_output=True, timeout=60)
    require(result.returncode == 0, "Không đọc được DEX")
    return definitions(result.stdout)


def inputs():
    with (ROOT / "engineering/history-reconciliation.tsv").open(encoding="utf8") as f:
        source = {r["tag"]: r for r in csv.DictReader(f, delimiter="\t")}
    assets = catalog()
    for a in assets:
        r = source[a["tag"]]
        require(r["commit"] == a["commit"] and r["sha256"] == a["sha256"], a["tag"])
        yield a, r["followUp"], r["liquidGlassBlob"]
    blob = subprocess.check_output(["git", "rev-parse", REV + ":" + SOURCE], cwd=ROOT).decode().strip()
    yield dict(tag=TAG, commit=REV, name="patches-1.159.1-dev.1.mpp", size=9366343,
               sha256=SHA, extensions={EXT: LAST_MPE}), "FOLLOWUP", blob


def scan(cache, latest, tool):
    table = io.StringIO()
    writer = csv.writer(table, delimiter="\t", lineterminator="\n")
    writer.writerow(COLUMNS)
    seen = {}
    with tempfile.TemporaryDirectory() as tmp:
        for a, scope, blob in inputs():
            raw = load(a, latest if a["tag"] == TAG else cache, False)
            h = a["extensions"][EXT]
            classes = inspect(raw, h, tool, Path(tmp))
            require(seen.setdefault(h, classes) == classes, "Cùng MPE khác kết quả")
            writer.writerow([a["tag"], a["commit"], scope, blob, a["sha256"], h,
                             int("LiquidGlassView" in classes), "|".join(classes) or "-"])
    return table.getvalue().encode()

def verify(data):
    rows = csv.DictReader(io.StringIO(data.decode("utf8")), delimiter="\t")
    require(rows.fieldnames == list(COLUMNS), "Sai cột sổ lớp")
    counts = collections.Counter()
    unique = {}
    for row, (asset, scope, blob) in zip(rows, inputs(), strict=True):
        h = asset["extensions"][EXT]
        expected = [asset["tag"], asset["commit"], scope, blob, asset["sha256"], h]
        require(list(row.values())[:6] == expected and None not in row, asset["tag"])
        names = row["topLevelClasses"].split("|") if row["topLevelClasses"] != "-" else []
        require(sorted(set(names)) == names and all(re.fullmatch(r"[A-Za-z0-9_]+", n) for n in names)
                and unique.setdefault(h, names) == names, "Danh sách lớp không nhất quán")
        require(row["classDefined"] == str(int("LiquidGlassView" in names)), "Sai chỉ báo lớp")
        counts[scope, row["classDefined"]] += 1
    return counts, len(unique)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--scan", nargs=3, type=Path, metavar=("CACHE", "FOLLOWUP", "DEXDUMP"))
    args = parser.parse_args()
    data = LEDGER.read_bytes().replace(b"\r\n", b"\n")
    require(digest(data) == LEDGER_HASH, "Sai băm biên bản")
    counts, unique = verify(data)
    if args.scan:
        require(scan(*args.scan) == data, "Kết quả đọc lại MPP khác sổ")
    print("PASS", dict(counts), unique, "MPE", "DEX" if args.scan else "ledger")


if __name__ == "__main__":
    main()
