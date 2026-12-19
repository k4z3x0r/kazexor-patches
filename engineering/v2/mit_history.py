"""Đối chiếu toàn bộ blob ở các thẻ 1.x mà không giải nén hay chạy thành phần cũ."""
import csv
import hashlib
import io
import json
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[2]
HERE = ROOT / "engineering"
HISTORY = HERE / "v2/history"
OUTPUT = HERE / "historical-mit.tsv"


def norm(text):
    return re.sub(rb"[^a-z0-9]+", b"", text.lower())


def inventory():
    reference = (HISTORY / "pandadog-MIT.txt").read_bytes()
    body = norm(reference[reference.index(b"Permission is hereby"):])
    credit = norm(b"Copyright (c) 2025-2026 pandadog")
    source = list(csv.DictReader((HERE / "history-reconciliation.tsv").read_text(encoding="utf8").splitlines(),
                                 delimiter="\t"))
    assets = {row["tag"]: row for row in map(json.loads, (HISTORY / "assets.jsonl").read_bytes().splitlines())}
    if len(source) != 378 or len(assets) != 373 or len({r["tag"] for r in source}) != len(source):
        raise ValueError("Sai phạm vi thẻ hoặc gói lịch sử")
    output = io.StringIO()
    writer = csv.writer(output, delimiter="\t", lineterminator="\n")
    writer.writerow(("tag", "commit", "scope", "blobs", "creditFiles", "fullTextFiles", "combinedFiles",
                     "mppNoticePaths", "decision"))
    cache = {}
    with subprocess.Popen(["git", "cat-file", "--batch"], cwd=ROOT, stdin=subprocess.PIPE,
                          stdout=subprocess.PIPE) as proc:
        for row in source:
            tag, commit = row["tag"], row["commit"]
            if not re.fullmatch(r"[0-9a-f]{40}", commit):
                raise ValueError(tag)
            tree = subprocess.check_output(["git", "ls-tree", "-rz", commit], cwd=ROOT)
            credits, bodies, combined = [], [], []
            count = 0
            for node in tree.rstrip(b"\0").split(b"\0"):
                meta, path = node.split(b"\t", 1)
                _, kind, oid = meta.split()
                if kind != b"blob":
                    raise ValueError("Không thể kiểm tra đối tượng " + path.decode())
                count += 1
                if oid not in cache:
                    proc.stdin.write(oid + b"\n")
                    proc.stdin.flush()
                    obj, typ, size = proc.stdout.readline().split()
                    data = proc.stdout.read(int(size))
                    if obj != oid or typ != b"blob" or len(data) != int(size) or proc.stdout.read(1) != b"\n":
                        raise ValueError(oid)
                    lower = data.lower()
                    compact = norm(data) if b"pandadog" in lower or b"permission" in lower else b""
                    cache[oid] = credit in compact, body in compact
                has_credit, has_body = cache[oid]
                if has_credit:
                    credits.append(path.decode())
                if has_body:
                    bodies.append(path.decode())
                if has_credit and has_body:
                    combined.append(path.decode())
            asset = assets.get(tag)
            if (asset is None) != (row["followUp"] == "TAG_ONLY") or (asset and
                    (asset["sha256"] != row["sha256"] or asset["commit"] != commit)):
                raise ValueError("Liên kết tài sản sai " + tag)
            def paths(values):
                return "|".join(sorted(values)) or "-"
            writer.writerow((tag, commit, row["followUp"], count, paths(credits), paths(bodies), paths(combined),
                             paths(asset["notices"]) if asset else "N/A",
                             "TEXT_PRESENT" if combined else "REVIEW_REQUIRED"))
        proc.stdin.close()
        if proc.wait():
            raise RuntimeError("Không đọc hết đối tượng Git")
    print("blobs", len(cache), "tags", len(source))
    return output.getvalue().encode("utf8")


if __name__ == "__main__":
    result = inventory()
    if sys.argv[1:] == ["--write"] and not OUTPUT.exists():
        OUTPUT.write_bytes(result)
    if result != OUTPUT.read_bytes().replace(b"\r\n", b"\n"):
        raise SystemExit("Bảng đối chiếu MIT đã thay đổi")
    print("PASS", hashlib.sha256(result).hexdigest())
