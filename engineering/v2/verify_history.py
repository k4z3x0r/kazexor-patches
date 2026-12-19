"""Đọc đối tượng Git 1.x và đối chiếu chỉ mục. Không chạy mã của các phiên bản cũ."""
import argparse
import collections
import gzip
import hashlib
import json
import re
import subprocess
from pathlib import Path

HERE = Path(__file__).resolve().parent
HISTORY = HERE / "history"
HEADS = {"dev": "d822105c78cc3ae77fc285e6b88d436bd380d0f0",
         "main": "a476c2e29164f793bc5274e04d3301a434c716ee"}


def require(test, detail):
    if not test:
        raise ValueError(detail)


def git(*args):
    return subprocess.check_output(["git", "-c", "core.quotePath=false", *args], cwd=HERE)


def rows(file):
    return list(map(json.loads, (HISTORY / file).read_bytes().splitlines()))


def digest(data):
    return hashlib.sha256(data).hexdigest()


def snapshots(head):
    added, seen = {}, {}
    raw = git("log", "--topo-order", "--reverse", "--raw", "--no-abbrev", "--no-renames",
              "--format=%H", "--root", "--diff-merges=first-parent", head)
    for line in raw.decode().splitlines():
        if not line:
            continue
        if not line.startswith(":"):
            require(re.fullmatch("[a-f0-9]{40}", line), "Commit không hợp lệ")
            commit = line
            continue
        change, path = line.split("\t", 1)
        _, _, _, blob, action = change.split()
        if action != "D":
            added.setdefault(path, commit)
            seen.setdefault((path, blob), commit)
    return added, seen


def read_tree(head):
    tree = {}
    for item in git("ls-tree", "--full-tree", "-rz", head).split(b"\0"):
        if item:
            meta, path = item.decode().split("\t", 1)
            mode, kind, blob = meta.split()
            require(kind == "blob" and path not in tree, path)
            tree[path] = blob
    return tree


def verify_releases():
    tags = rows("tags.jsonl")
    revisions = {x["tag"]: x["commit"] for x in tags}
    require(len(tags) == len(revisions) == 378, "Thiếu thẻ")
    refs = git("for-each-ref", "--format=%(refname:strip=2) %(objectname) %(*objectname)", "refs/tags")
    current = {line.split()[0]: line.split()[-1] for line in refs.decode().splitlines()}
    require(all(current.get(k) == v for k, v in revisions.items()), "Thẻ cũ bị đổi hoặc chưa tải")
    corrections = rows("corrections.jsonl")
    updated = {r["id"]: r for r in corrections}
    published = {r["release"]["id"]: r for r in tags if r["release"]}
    require(len(corrections) == len(updated) == len(published) == 373 and updated.keys() == published.keys(),
            "Thiếu thông báo đính chính")
    for rid, record in published.items():
        before, after = record["release"], updated[rid]
        require(record["tag"] == after["tag"] and after["status"] == "PASS" and
                after["before"] == before["bodySHA256"] != after["after"] and
                re.fullmatch("[0-9a-f]{64}", after["after"]), record["tag"])
    recorded = {l.split("\t")[0] for l in (HISTORY / "commits.tsv").read_text().splitlines()[1:]}
    reachable = set(git("rev-list", *HEADS.values(), *set(revisions.values())).decode().splitlines())
    require(recorded == reachable and len(recorded) == 1583, "Lịch sử không khớp")


def review():
    verify_releases()
    test_sources = json.loads((HISTORY / "zalo-test-origins.json").read_bytes())
    test_paths = {record["path"]: record for record in test_sources["files"]}
    files = rows("files.jsonl")
    matches = collections.defaultdict(set)
    for tree in json.loads((HISTORY / "trees.json").read_bytes()):
        for match in tree["matches"]:
            matches[match["blob"]].add(tree["repo"])
    require(len(files) == len({(r["branch"], r["path"]) for r in files}) == 4615, "Sai số tệp")
    output = []
    transferred = "extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/JavaAudioCaptureSession.java"
    for branch, head in HEADS.items():
        tree = read_tree(head)
        added, seen = snapshots(head)
        branch_files = [r for r in files if r["branch"] == branch]
        require({r["path"]: r["blob"] for r in branch_files} == tree, "Cây Git không khớp")
        with subprocess.Popen(["git", "cat-file", "--batch"], cwd=HERE, stdin=subprocess.PIPE,
                              stdout=subprocess.PIPE) as reader:
            def read(path):
                oid = tree[path]
                reader.stdin.write((oid + "\n").encode())
                reader.stdin.flush()
                key, kind, size = reader.stdout.readline().split()
                require(key.decode() == oid and kind == b"blob", path)
                data = reader.stdout.read(int(size))
                require(reader.stdout.read(1) == b"\n" and len(data) == int(size), path)
                return data

            manifest = json.loads(read("docs/l10n/language-pack-manifest.json"))
            packs = {p["file"]: p for p in manifest["packs"]}
            require(len(packs) == len(manifest["packs"]) == manifest["packCount"] and
                    set(packs) == {p for p in tree if p.startswith("docs/l10n/packs/")}, branch)
            for item in branch_files:
                path, blob = item["path"], item["blob"]
                data = read(path)
                require(len(data) == item["bytes"], path)
                row = dict(branch=branch, path=path, sha256=digest(data), firstPath=added[path],
                           firstSnapshot=seen[path, blob], classification=item["classification"])
                if path in test_paths:
                    source = test_paths[path]
                    require(added[path] == test_sources["import"], "Sai lần nhập " + path)
                    row.update(classification="UPSTREAM_DERIVED", source=source["upstreamPath"],
                               sourceCommit=test_sources["upstream"], sourceBlob=source["upstreamBlob"],
                               evidence="zalo-test-origins.json")
                if matches[blob]:
                    row["matchingTrees"] = sorted(matches[blob])
                if path == transferred:
                    require(blob == "0569d638a0d5644a79018c08c28390f8f947829d" and
                            added[path] == "2ee42f6a225963e12bf70cfd02785e3a3ca3f425", path)
                    row.update(classification="UPSTREAM_DERIVED", sourceCommit=test_sources["upstream"],
                               sourceBlob="ac5c45ffe777eb02d91a6c4e80c315cb47e09555",
                               source="extensions/extension/src/main/java/app/template/extension/zalo/call/GroupCallRecorder.java",
                               evidence="../05-cross-check.md")
                if path in packs:
                    pack = packs[path]
                    source = "shared-ui/l10n/locales/" + pack["bcp47"] + ".json"
                    expected = json.dumps(json.loads(read(source)), ensure_ascii=False, separators=(",", ":")).encode()
                    require(pack["sha256"] == digest(data) and pack["compressedBytes"] == len(data)
                            and pack["uncompressedBytes"] == len(expected) and gzip.decompress(data) == expected, path)
                    row.update(classification="GENERATED", source=source, generator="scripts/universal_translation_engine.py")
                if path.endswith(("LocketCreativeFxPatches.kt", "LocketCameraPatches.kt")):
                    code = data.decode("utf8")
                    executions = list(re.finditer(r"\bexecute\s*\{", code))
                    flags = re.findall(r"\bexecute\s*\{\s*markLocketFeatureApplied\(\s*LocketFeatureId\.(\w+)\s*\)\s*}", code)
                    row.update(executions=len(executions), registrationOnly=flags)
                    if flags and len(flags) == len(executions):
                        row["executionEvidence"] = "UNIMPLEMENTED"
                if path.endswith((".md", ".java", ".kt", ".kts", ".json", ".py", ".yml", ".txt")):
                    lines = [i for i, line in enumerate(data.decode("utf8", "replace").splitlines(), 1)
                             if re.search(r"clean[\s‐‑–_-]*room|100%\s+independent", line, re.I)]
                    if lines:
                        row["claimReviewLines"] = lines
                output.append(row)
            reader.stdin.close()
            require(reader.wait() == 0, "Lỗi đọc Git")
    return output


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    result = review()
    if args.output:
        with args.output.open("x", encoding="utf8", newline="\n") as stream:
            for row in result:
                stream.write(json.dumps(row, ensure_ascii=False, separators=(",", ":")) + "\n")
    else:
        require(rows("lineage.jsonl") == result, "Sai dữ liệu truy vết")
    print(collections.Counter(r["classification"] for r in result))
    print("claimReview", sum("claimReviewLines" in r for r in result), "match", sum("matchingTrees" in r for r in result))
    for r in result:
        if "registrationOnly" in r:
            print(r["branch"], Path(r["path"]).name, len(r["registrationOnly"]), r["executions"])
