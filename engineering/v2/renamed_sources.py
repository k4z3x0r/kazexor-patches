"""Tìm bằng chứng bổ sung sau đổi tiền tố lớp, không xuất nội dung hoặc thay tiêu chí đợt trước."""
import argparse
import json
import zipfile
from collections import Counter
from pathlib import Path

from import_review import SUFFIX, TARGET, UPSTREAM, normalize, oid, read_blobs, significant, supported
from verify_history import HISTORY, digest, require, rows

REVIEW = HISTORY / "renamed-sources.json"


def normalize_prefix(raw):
    return normalize(raw).replace(b"Nezumi", b"Zaxor")


def destination(path):
    return path.replace("extensions/zalo/", "extensions/extension/").replace(
        "/app/zaxor/", "/app/template/").replace("Zaxor", "Nezumi")


def evidence(item, branch):
    head = item["heads"][branch]
    unique = head["uniqueRetained"]
    return unique >= 5 and (item["equalNormalized"] or
            (item["shared"] >= 10 and 10 * item["shared"] >= 7 * item["importLines"]) or
            (unique >= 25 and 100 * item["shared"] >= 85 * item["upstreamLines"]))


def generate(archive):
    previous = json.loads(TARGET.read_bytes())
    prefix = "morphe-patches-" + UPSTREAM + "/"
    with zipfile.ZipFile(archive) as z:
        require(sum(i.file_size for i in z.infolist()) < 100_000_000 and
                len(set(z.namelist())) == len(z.namelist()), "Lưu trữ không hợp lệ")
        originals = {n[len(prefix):]: z.read(n) for n in z.namelist()
                     if n.startswith(prefix) and n.endswith(SUFFIX) and "/test/" not in n}
    inventory = "".join(oid(originals[k]) + "\t" + k + "\n" for k in sorted(originals))
    require(digest(inventory.encode()) == previous["treeHash"] ==
            "ecdd24a999f6dd4aa85207dd39ebd94d32800cd14b5b24ec6e3d29cb982018df", "Sai cây đối chiếu")
    lines = {k: significant(normalize_prefix(v)) for k, v in originals.items()}
    counts = Counter(line for values in lines.values() for line in values)
    old = {(r["branch"], r["path"]): r for r in rows("files.jsonl")}
    candidates = [r for r in previous["files"] if destination(r["path"]) in lines and
                  any(not supported(r, b) for b in r["heads"])]
    keys = sorted({key for r in candidates for key in [r["imported"], *[h["blob"] for h in r["heads"].values()]]})
    blobs = dict(zip(keys, read_blobs(keys), strict=True))
    results = []
    for row in candidates:
        name = destination(row["path"])
        raw = normalize_prefix(blobs[row["imported"]])
        imported = significant(raw)
        shared = imported & lines[name]
        heads = {}
        for branch, head in row["heads"].items():
            if supported(row, branch):
                continue
            saved = old[branch, row["path"]]
            require(head["blob"] == saved["blob"] and saved["classification"] == "UPSTREAM_DERIVED",
                    row["path"])
            retained = shared & significant(normalize_prefix(blobs[head["blob"]]))
            heads[branch] = dict(blob=head["blob"], retained=len(retained),
                                 uniqueRetained=sum(counts[line] == 1 for line in retained))
        results.append(dict(path=row["path"], imported=row["imported"], source=name, sourceBlob=oid(originals[name]),
                            importLines=len(imported), upstreamLines=len(lines[name]), shared=len(shared),
                            equalNormalized=raw == normalize_prefix(originals[name]), heads=heads))
    return dict(sourceCommit=UPSTREAM, importCommit=previous["imported"], files=results)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--archive", type=Path, required=True)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    result = generate(args.archive)
    if args.output:
        with args.output.open("x", encoding="utf8", newline="\n") as stream:
            stream.write(json.dumps(result, indent=2) + "\n")
    else:
        require(result == json.loads(REVIEW.read_bytes()), "Sai dữ liệu đối chiếu đổi tên")
    print(len(result["files"]), Counter(b for r in result["files"] for b in r["heads"] if evidence(r, b)))
