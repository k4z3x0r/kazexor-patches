"""Chỉ mục bổ sung theo thẻ, không ghi mô tả hoặc thay tệp phát hành."""
import argparse
import collections
import json
import re
import subprocess
from pathlib import Path

from verify_history import HERE, HISTORY, digest, git, require, rows

TARGET = HISTORY / "notice-review.jsonl"


def review():
    tags = rows("tags.jsonl")
    scans = {r["tag"]: r for r in rows("asset-contents.jsonl")}
    contexts = {r["tag"]: r["entries"] for r in rows("claim-context.jsonl")}
    packed = json.loads((HISTORY / "packed-claims.json").read_bytes())["tags"]
    sil = {r["tag"] for r in json.loads((HISTORY / "language-sources.json").read_bytes())["tags"]}
    corrections = {r["tag"]: r for r in rows("corrections.jsonl")}
    queries = [r["commit"] + ":NOTICE" for r in tags]
    ids = subprocess.check_output(["git", "cat-file", "--batch-check=%(objectname)"], cwd=HERE,
                                  input=("\n".join(queries) + "\n").encode()).decode().splitlines()
    blobs = {oid: git("cat-file", "blob", oid) for oid in set(ids) if re.fullmatch(r"[0-9a-f]{40}", oid)}
    require(len(blobs) == 45, "Tập thông báo đã đổi")
    for row, oid in zip(tags, ids, strict=True):
        tag = row["tag"]
        require(oid in blobs or oid.endswith(" missing"), tag)
        notice = blobs.get(oid, b"")
        lines = [i for i, line in enumerate(notice.decode().splitlines(), 1)
                 if re.search(r"clean[\s‐‑–_-]*room", line, re.I)]
        public = bool(row["release"])
        require(public == (tag in corrections) == (tag in scans), tag)
        matches = sorted(path for path, info in contexts.get(tag, {}).items()
                         if digest(notice) in info["dexStrings"])
        extra = []
        if public and "A" not in row["correction"] and (lines or tag in contexts or tag in packed):
            extra.append("AUTH")
        if public and tag in sil:
            extra.append("SIL")
        yield dict(tag=tag, commit=row["commit"], notice=oid if oid in blobs else None, noticeLines=lines,
                   releaseId=row["release"]["id"] if public else None,
                   lastVerifiedBody=corrections[tag]["after"] if public else None,
                   scannedEntries=scans[tag]["claimEntries"] if public else None,
                   exactNoticeInReviewedDex=matches, packedApps=sorted(packed.get(tag, {})),
                   silSource=tag in sil, previous=row["correction"] if public else [], proposed=extra)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    report = list(review())
    require(len(report) == 378 and sum("AUTH" in r["proposed"] for r in report) == 64 and
            sum("SIL" in r["proposed"] for r in report) == 289 and
            sum(r["exactNoticeInReviewedDex"] == ["extensions/threads.mpe"] for r in report) == 62,
            "Sai phạm vi thông báo bổ sung")
    if args.output:
        with args.output.open("x", encoding="utf8", newline="\n") as out:
            for item in report:
                out.write(json.dumps(item, separators=(",", ":")) + "\n")
    else:
        require(rows(TARGET.name) == report, "Sai chỉ mục đính chính bổ sung")
    print(len(report), collections.Counter(tuple(r["proposed"]) for r in report))
    print("NOTICE", sum(bool(r["noticeLines"]) for r in report),
          "trùng DEX", sum(bool(r["exactNoticeInReviewedDex"]) for r in report))
