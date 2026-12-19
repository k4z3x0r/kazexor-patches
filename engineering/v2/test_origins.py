"""Đối chiếu các tệp kiểm thử Zalo tại thời điểm nhập và trên từng thẻ, không chạy mã 1.x."""
import argparse
import difflib
import hashlib
import json
import subprocess
import zipfile
from collections import Counter
from pathlib import Path
from verify_history import HEADS, HISTORY, HERE, git, require, rows

IMPORT = "efc20d2cc676d002cdfe096ace9eda07d65f0579"
UPSTREAM = "10a2e2032c0407a5118af7db40b1a570fe12828f"
REPO = "Nezumi-2711/morphe-patches"
PREFIX = "extensions/zalo/src/test/java/app/zaxor/extension/zalo/"
SOURCE = "extensions/extension/src/test/java/app/template/extension/zalo/"


def oid(raw):
    return hashlib.sha1(b"blob " + str(len(raw)).encode() + b"\0" + raw).hexdigest()


def generate(archive):
    from compare_sources import significant
    result = {"repository": REPO, "upstream": UPSTREAM, "import": IMPORT, "files": [], "tags": {}}
    with zipfile.ZipFile(archive) as bundle:
        root = "morphe-patches-" + UPSTREAM + "/"
        require(len(bundle.namelist()) == len(set(bundle.namelist())), "Đường dẫn trùng")
        require(sum(i.file_size for i in bundle.infolist()) < 100_000_000, "Dữ liệu vượt giới hạn")
        # Đối chiếu nguồn của phần tách ra trong lịch sử mà không chạy mã cũ.
        base = "extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/"
        group = base + "GroupCallRecorder.java"
        session = base + "JavaAudioCaptureSession.java"
        split = "2ee42f6a225963e12bf70cfd02785e3a3ca3f425"
        def lines(rev, path):
            return significant(git("show", rev + ":" + path))
        raw = bundle.read(root + "extensions/extension/src/main/java/app/template/extension/zalo/call/GroupCallRecorder.java")
        require(oid(raw) == "ac5c45ffe777eb02d91a6c4e80c315cb47e09555", "Sai nguồn trước khi tách")
        transferred = (lines(split + "^", group) - lines(split, group)) & lines(split, session)
        shared = significant(raw) & lines(IMPORT, group) & transferred
        require(len(transferred) == 44 and all(len(shared & lines(head, session)) == 39
                for head in HEADS.values()), "Sai truy vết khi tách tệp")
        for name in ("LICENSE", "NOTICE"):
            result[name] = oid(bundle.read(root + name))
        prefix = "patches/src/main/resources/zalo/icon/"
        icons = {prefix + theme + "/" + part + ".png"
                 for theme in ("glitch", "nature", "pixel")
                 for part in ("background", "foreground", "legacy", "monochrome", "notification")}
        origins = [{"path": p, "importBlob": oid(bundle.read(root + p))} for p in sorted(icons)]
        changed = check_refs({"files": origins}, expected_count=15)
        require(not any(changed.values()), "Cần rà soát lại phạm vi biểu tượng Zalo")
        print("Đối chiếu PNG với nguồn, lần nhập, hai nhánh và 378 thẻ", len(icons))
        for name in sorted(bundle.namelist()):
            if not name.startswith(root + SOURCE) or not name.endswith(".java"):
                continue
            path = PREFIX + name.removeprefix(root + SOURCE)
            if not git("ls-tree", "--full-tree", IMPORT, "--", path):
                continue
            raw = bundle.read(name)
            data = git("show", IMPORT + ":" + path)
            before = raw.decode().replace("app.template.extension.", "app.zaxor.extension.").replace("\r\n", "\n")
            after = data.decode().replace("\r\n", "\n")
            seq = difflib.SequenceMatcher(None, before.splitlines(), after.splitlines(), autojunk=False)
            equal = sum(block.size for block in seq.get_matching_blocks())
            result["files"].append(dict(path=path, upstreamPath=name[len(root):], upstreamBlob=oid(raw),
                                        importBlob=oid(data), namespaceOnly=before == after,
                                        matchedLines=equal, originalLines=len(before.splitlines()),
                                        importLines=len(after.splitlines()), classification="UPSTREAM_DERIVED"))
    return result


def check_refs(result, expected_count=25):
    paths = [item["path"] for item in result["files"]]
    require(len(paths) == len(set(paths)) == expected_count, "Sai số tệp đối chiếu Zalo")
    commits = {r["tag"]: r["commit"] for r in rows("tags.jsonl")}
    commits.update(HEADS)
    commits["import"] = IMPORT
    queries = "".join(f"{commit}:{p}\n" for commit in commits.values() for p in paths)
    answers = subprocess.check_output(["git", "cat-file", "--batch-check=%(objectname)"], cwd=HERE,
                                      input=queries.encode()).decode().splitlines()
    require(len(answers) == len(commits) * len(paths), "Thiếu kết quả Git")
    refs = {}
    for i, tag in enumerate(commits):
        selected = answers[i * len(paths):(i + 1) * len(paths)]
        changed = {str(j): (None if value.endswith(" missing") else value)
                   for j, value in enumerate(selected) if value != result["files"][j]["importBlob"]}
        refs[tag] = changed
    require(not refs.pop("import"), "Sai tệp lúc nhập")
    return refs


def audit():
    result = json.loads((HISTORY / "zalo-test-origins.json").read_bytes())
    require((result["repository"], result["upstream"], result["import"]) == (REPO, UPSTREAM, IMPORT),
            "Sai nguồn đối chiếu")
    require(result["tags"] == check_refs(result), "Sai lịch sử kiểm thử Zalo")
    for item in result["files"]:
        require(item["path"].startswith(PREFIX) and item["upstreamPath"] ==
                SOURCE + item["path"].removeprefix(PREFIX) and item["classification"] == "UPSTREAM_DERIVED",
                "Sai đường dẫn hoặc phân loại")
        require(0 < item["matchedLines"] <= min(item["originalLines"], item["importLines"]), "Sai số dòng")
    require(oid((HISTORY / "nezumi-20261205-NOTICE.txt").read_bytes().replace(b"\r\n", b"\n")) ==
            result["NOTICE"], "Thiếu NOTICE ngày 05/12")
    require(result["LICENSE"] == "f288702d2fa16d3cdf0035b15a9fcbc552cd88e7" and
            result["NOTICE"] == "9dca949d5ac2e8473914363803ceba9b7e672e9b", "Thay đổi thông báo nguồn")
    return result


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--archive", type=Path)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    if args.archive:
        result = generate(args.archive)
        result["tags"] = check_refs(result)
        if args.output:
            with args.output.open("x", encoding="utf8", newline="\n") as stream:
                stream.write(json.dumps(result, indent=2) + "\n")
        else:
            require(audit() == result, "Bằng chứng nguồn không khớp")
    else:
        result = audit()
    print("Kiểm thử", len(result["files"]), "chỉ đổi tên gói", sum(x["namespaceOnly"] for x in result["files"]))
    print("Các tệp thay đổi so với lần nhập", Counter(len(v) for v in result["tags"].values()))
    print("main", len(result["tags"]["main"]), "dev", len(result["tags"]["dev"]))
