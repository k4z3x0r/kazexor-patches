"""Xác minh cây mẫu ban đầu và các dòng còn giữ ở hai nhánh được lưu."""
import argparse
import json
import re
from pathlib import Path

from verify_history import HEADS, HISTORY, digest, git, read_tree, require, rows

TEMPLATE = "MorpheApp/morphe-patches-template"
SOURCE = "2ec9a267f653095ecc41b9058766f904ad86c51e"
ROOT = "2426574f8aa2cfee277dcc0afa6a5ff82ef64045"
TREE = "8c74d5577efa705273e35a043c27c2cd51eb3b24"
RECORD = HISTORY / "template-origins.json"
WRAPPER = {"gradlew", "gradlew.bat", "gradle/wrapper/gradle-wrapper.jar",
           "gradle/wrapper/gradle-wrapper.properties"}
DERIVED = {".github/dependabot.yml", ".github/scripts/generate_patches_readme.py",
           ".github/workflows/open_pull_request.yml", ".github/workflows/release.yml",
           ".gitignore", ".releaserc", "NOTICE", "gradle.properties",
           "gradle/libs.versions.toml", "patches/build.gradle.kts", "settings.gradle.kts"}


def inherited(head, path):
    raw = git("-C", "../..", "blame", "--root", "--line-porcelain", head, "--", path)
    initial = git("show", ROOT + ":" + path).split(b"\n")
    current = git("show", head + ":" + path).split(b"\n")
    pairs = []
    for line in raw.split(b"\n"):
        if line.startswith(ROOT.encode() + b" "):
            require(re.fullmatch(rb"[0-9a-f]{40} \d+ \d+( \d+)?", line), path)
            a, b = map(int, line.split()[1:3])
            require(initial[a-1] == current[b-1], path)
            if len(initial[a-1].strip()) >= 24:
                pairs.append([a, b])
    require(len(pairs) >= 3, path)
    return pairs


def generated(head, tree, path):
    def load(name):
        return json.loads(git("show", head + ":" + name))

    if path == "package-lock.json":
        lock, package = load(path), load("package.json")
        root = lock["packages"][""]
        require(lock["lockfileVersion"] == 3 and len(lock["packages"]) == 195 and
                all(root[key] == package[key] for key in ("devDependencies", "engines")) and
                all("node_modules/" + key in lock["packages"] for key in root["devDependencies"]), path)
        return dict(classification="GENERATED", generator="npm", source="package.json",
                    sourceBlob=tree["package.json"])
    if path == "patches-bundle.json":
        manifest = load(path)
        tag = "v" + manifest["version"]
        item, = [r for r in rows("tags.jsonl") if r["tag"] == tag]
        asset, = [r for r in item["release"]["assets"] if r["name"].endswith(".mpp")]
        commit = "edf1cfd549dc16ba209ba60e3d339ffe5399b456"
        generator = "scripts/release-bundle.mjs"
        require(tag == "v1.159.0-dev.2" and tree[path] == read_tree(commit)[path] and
                manifest["download_url"] == asset["browser_download_url"] and
                git("show", head + ":CHANGELOG.md").decode().startswith(manifest["description"]) and
                manifest["description"].startswith("## [1.159.0-dev.2]") and
                b"writeFileSync(join(cwd, 'patches-bundle.json')" in git("show", commit + ":" + generator),
                path)
        return dict(classification="GENERATED", generator=generator, sourceCommit=commit, tag=tag,
                    catalogAtTag=item["catalogCount"], catalogAtHead=len(load("patches-list.json")["patches"]))
    return {}


def review_template(upstream=None):
    require(git("rev-parse", ROOT + "^{tree}").decode().strip() == TREE, "Cây gốc sai")
    source = read_tree(ROOT)
    require(len(source) == 42 and set(source) >= WRAPPER | DERIVED, "Thiếu tệp mẫu")
    if upstream is not None:
        data = json.loads(upstream.read_bytes())
        files = [x for x in data["tree"] if x["type"] == "blob"]
        require(data["truncated"] is False and data["sha"] == SOURCE and len(files) == 42 and
                {x["path"]: x["sha"] for x in files} == source, "Sai nguồn mẫu")
        expected = {line.split("\t")[1]: line.split()[0] for line in
                    git("ls-tree", "--full-tree", "-r", ROOT).decode().splitlines()}
        require({x["path"]: x["mode"] for x in files} == expected, "Sai thuộc tính tệp")
    require(digest(git("show", ROOT + ":gradle/wrapper/gradle-wrapper.jar")) ==
            "621008afc4f5d59357fcf06ffa644dd5aade5e091bdc363742710445f73cdaf8", "Sai JAR Gradle")
    files = {path: dict(blob=blob, heads={}) for path, blob in source.items()}
    for branch, head in HEADS.items():
        require(git("rev-list", "--max-parents=0", head).decode().splitlines() == [ROOT], head)
        tree = read_tree(head)
        require(len(source.keys() - tree.keys()) == 8, branch)
        for path, entry in files.items():
            blob = tree.get(path)
            record = entry["heads"][branch] = dict(blob=blob)
            if blob is None:
                continue
            if blob == entry["blob"]:
                record["classification"] = "THIRD_PARTY_DEPENDENCY" if path in WRAPPER else "VERBATIM_UPSTREAM"
            elif path in DERIVED:
                record.update(classification="UPSTREAM_DERIVED", lines=inherited(head, path))
            else:
                record.update(generated(head, tree, path))
    return dict(repository=TEMPLATE, source=SOURCE, root=ROOT, tree=TREE, files=files)


def annotations():
    report = review_template()
    require(report == json.loads(RECORD.read_bytes()), "Sai nguồn mẫu lịch sử")
    updates = {}
    for path, entry in report["files"].items():
        for branch, record in entry["heads"].items():
            if "classification" not in record:
                continue
            fields = {k: v for k, v in record.items() if k not in ("blob", "lines")}
            if "generator" not in fields:
                fields.update(source=path, sourceCommit=SOURCE, sourceBlob=entry["blob"], repository=TEMPLATE)
            updates[branch, path] = dict(**fields, evidence=RECORD.name)
    return updates


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--tree", type=Path, required=True)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    computed = review_template(args.tree)
    if args.output:
        with args.output.open("x", encoding="utf8", newline="\n") as out:
            out.write(json.dumps(computed, ensure_ascii=False, separators=(",", ":")) + "\n")
    else:
        require(computed == json.loads(RECORD.read_bytes()), "Chỉ mục không khớp")
    print(TREE, len(computed["files"]))
