"""Đo tương đồng tại lần nhập Zalo, giữ mã băm và số lượng, không xuất mã nguồn."""
import argparse
import io
import json
import subprocess
import zipfile
from collections import Counter
from pathlib import Path

from compare_sources import significant
from test_origins import IMPORT, UPSTREAM, oid
from verify_history import HEADS, HERE, HISTORY, digest, read_tree, require

TARGET = HISTORY / "import-review.json"
SUFFIX = (".java", ".kt")


def normalize(data):
    return data.replace(b"app.template.", b"app.zaxor.").replace(b"app/template/", b"app/zaxor/").replace(
        b"\r\n", b"\n")


def read_blobs(blobs):
    raw = subprocess.check_output(["git", "cat-file", "--batch"], cwd=HERE,
                                  input="".join(h + "\n" for h in blobs).encode())
    output = io.BytesIO(raw)
    for key in blobs:
        header, kind, length = output.readline().split()
        value = output.read(int(length))
        require(header.decode() == key == oid(value) and kind == b"blob" and output.readline() == b"\n", key)
        yield value


def generate(archive):
    initial = read_tree(IMPORT)
    parent = read_tree(IMPORT + "^")
    branches = {branch: read_tree(commit) for branch, commit in HEADS.items()}
    paths = sorted(p for p in initial if p not in parent and p.endswith(SUFFIX) and "/test/" not in p and
                   any(p in tree for tree in branches.values()))
    blobs = sorted({tree[path] for path in paths for tree in (initial, *branches.values()) if path in tree})
    local = dict(zip(blobs, read_blobs(blobs), strict=True))
    prefix = "morphe-patches-" + UPSTREAM + "/"
    with zipfile.ZipFile(archive) as z:
        require(sum(i.file_size for i in z.infolist()) < 100_000_000 and
                len(set(z.namelist())) == len(z.namelist()), "Lưu trữ không hợp lệ")
        originals = {n[len(prefix):]: z.read(n) for n in z.namelist()
                     if n.startswith(prefix) and n.endswith(SUFFIX) and "/test/" not in n}
    inventory = "".join(oid(originals[k]) + "\t" + k + "\n" for k in sorted(originals))
    require(digest(inventory.encode()) == "ecdd24a999f6dd4aa85207dd39ebd94d32800cd14b5b24ec6e3d29cb982018df",
            "Cây đối chiếu khác bản lưu Git")
    lines = {k: significant(normalize(v)) for k, v in originals.items()}
    result = []
    for path in paths:
        data = normalize(local[initial[path]])
        imported = significant(data)
        expected = path.replace("extensions/zalo/", "extensions/extension/").replace("/app/zaxor/", "/app/template/")
        best = max(sorted(lines), key=lambda k: (len(lines[k] & imported), k == expected, Path(k).name == Path(path).name))
        common = lines[best] & imported
        exact = data == normalize(originals[best])
        heads = {}
        for branch, tree in branches.items():
            if path not in tree:
                continue
            current = significant(normalize(local[tree[path]]))
            heads[branch] = dict(blob=tree[path], lines=len(current), threeWay=len(common & current))
        result.append(dict(path=path, imported=initial[path], upstreamPath=best, upstreamBlob=oid(originals[best]),
                           expectedPath=best == expected, equalNormalized=exact, importLines=len(imported),
                           upstreamLines=len(lines[best]), shared=len(common), heads=heads))
    return dict(source=UPSTREAM, imported=IMPORT, treeHash=digest(inventory.encode()), sourceFiles=len(lines),
                files=result)


def supported(item, branch):
    return item["expectedPath"] and item["heads"][branch]["threeWay"] > 0 and (item["equalNormalized"] or
            (item["shared"] >= 10 and 10 * item["shared"] >= 7 * item["importLines"] and
             item["heads"][branch]["threeWay"] >= 5))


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
        require(result == json.loads(TARGET.read_bytes()), "Sai chỉ mục nhập mã")
    print(result["treeHash"], result["sourceFiles"], len(result["files"]))
    print("Cùng đường dẫn", sum(item["expectedPath"] for item in result["files"]))
    print("Trùng sau chuẩn hóa", sum(item["equalNormalized"] for item in result["files"]))
    print("Hỗ trợ đối chiếu", Counter(b for item in result["files"] for b in item["heads"] if supported(item, b)))
