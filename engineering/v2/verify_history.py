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


KB = "92eda87f1806cf27ef9fef53370d9204ace61789"
KB_GENERATOR = "scripts/build_research_kb.py"
ICON_PREFIX = "patches/src/main/resources/zalo/icon/"


def research_outputs(read, tree, added, seen):
    """Kiểm tra đầu ra và dấu vết sinh tệp, không chạy trình tạo hoặc công nhận kết quả thử 1.x."""
    source = read_tree(KB)
    require(source[KB_GENERATOR] == "4004dfc11dd89a6bdc4642d30f6d702d35b76147" and
            source["research/inventory.json"] == tree["research/inventory.json"] ==
            "8e082f15ee389c1049ae0f859bf8616c80f66c93", "Dữ liệu nghiên cứu khác mốc tạo")
    generator = git("show", KB + ":" + KB_GENERATOR).decode()
    require('"gradleUnitTests": "PASS"' in generator, "Kiểm tra lại bằng chứng thử 1.x")
    index = json.loads(read("research/inventory.json"))
    outputs = {}
    for app in index["apps"]:
        folder = app["path"] + "/"
        version = app["activeBaseline"]
        package = app["packageName"]
        sha = app["baseApkSha256"]
        require(folder == "research/apps/" + app["slug"] + "/" and re.fullmatch("[0-9a-f]{64}", sha), folder)

        def record(name):
            path = folder + name
            require(added[path] == seen[path, tree[path]] == KB and tree[path] == source[path], path)
            outputs[path] = dict(classification="GENERATED", generator=KB_GENERATOR, sourceCommit=KB,
                                 source="research/inventory.json")
            return read(path)

        def document(name, *fields):
            text = record(name).decode()
            require(all(str(field) in text for field in fields), folder + name)

        document("README.md", app["appName"], package, sha, version)
        document("architecture/BASELINE_ARCHITECTURE.md", package, version, sha)
        document("changelog.md", index["generatedUtc"][:10], sha[:16], version)
        document("experiments/README.md", app["appName"], "Experimental Research")
        document("features/README.md", app["appName"], version, "patches-list.json")
        document("upstream/README.md", package, "docs/PROVENANCE.md")
        for name in ("architecture/architecture_map.json", "compatibility/active_compatibility.json"):
            data = json.loads(record(name))
            require((data["packageName"], data["versionName"], data["sha256"]) == (package, version, sha), folder)
        history = json.loads(record("compatibility/version_history.json"))
        require(history["packageName"] == package and history["activeBaseline"] == version and
                history["livePatchCount"] == app["patchCount"] and
                history["historicalVersions"] == app["historicalVersions"], folder)
        audit = json.loads(record("fingerprints/host_symbols_audit.json"))
        require(audit["baselineSha256"] == sha and audit["packageName"] == package and
                audit["baselineVersion"] == version and all(audit[key] == data[key] for key in (
                    "matchedReferencedClasses", "totalReferencedClasses", "missingUniqueClasses")), folder)
        baseline = json.loads(record("versions/" + version + "/baseline.json"))
        require(baseline["baseApkSha256"] == sha and baseline["packageName"] == package and
                baseline["capturedUtc"] == index["generatedUtc"], folder)
        for old in app["historicalVersions"]:
            item = json.loads(record("versions/" + old + "/historical_record.json"))
            require(item["versionName"] == old and item["supersededBy"] == version and
                    item["archivedUtc"] == index["generatedUtc"] and item["packageName"] == package, folder)
        status = "testing/verification_status.json"
        report = json.loads(record(status))
        require(report["baseApkSha256"] == sha and report["packageName"] == package and
                report["updatedUtc"] == index["generatedUtc"] and report["gradleUnitTests"] == "PASS" and
                report["realDeviceVerified"] is False, folder)
        outputs[folder + status]["unitTestEvidence"] = "UNVERIFIED"
    require(len(outputs) == 238 and set(outputs) == {k for k in tree if k.startswith("research/apps/")}, "Sai tập KB")
    return outputs


def review():
    from template_origins import ROOT, annotations
    template = annotations()
    from translation_outputs import annotations as translation_annotations
    translations = translation_annotations()
    from import_review import TARGET, supported
    from language_sources import SUMMARY, REGISTRY
    from renamed_sources import REVIEW, evidence
    extra = json.loads(REVIEW.read_bytes())
    renamed = {row["path"]: row for row in extra["files"]}
    require(len(renamed) == len(extra["files"]) == 26, "Sai tập rà soát bổ sung")
    language = json.loads(SUMMARY.read_bytes())
    verify_releases()
    imports = json.loads(TARGET.read_bytes())
    by_path = {entry["path"]: entry for entry in imports["files"]}
    require(len(by_path) == len(imports["files"]) == 196, "Sai số tệp tại lần nhập")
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
            research = research_outputs(read, tree, added, seen)
            packs = {p["file"]: p for p in manifest["packs"]}
            require(len(packs) == len(manifest["packs"]) == manifest["packCount"] and
                    set(packs) == {p for p in tree if p.startswith("docs/l10n/packs/")}, branch)
            for item in branch_files:
                path, blob = item["path"], item["blob"]
                data = read(path)
                require(len(data) == item["bytes"], path)
                row = dict(branch=branch, path=path, sha256=digest(data), firstPath=added[path],
                           firstSnapshot=seen[path, blob], classification=item["classification"])
                if (branch, path) in template:
                    require(added[path] == ROOT and item["classification"] in
                            ("UNVERIFIED", "THIRD_PARTY_DEPENDENCY"), path)
                    row.update(template[branch, path])
                    if item.get("headerRefs"):
                        row["priorCredits"] = item["headerRefs"]
                if path in language["sources"]:
                    ref = language["sources"][path]
                    require(row["sha256"] == ref["sha256"] and blob == ref["sourceBlob"], path)
                    row.update(ref, evidence="language-sources.json")
                if path == REGISTRY:
                    ref = language["registries"][blob]
                    require(ref["sha256"] == digest(data) and ref["matched"] == 7928, path)
                    row.update(classification="LICENSE_CONFLICT", evidence="language-sources.json",
                               generator="scripts/universal_language_discovery.py",
                               licenseReview="LicenseRef-SIL-ISO-639-3")
                if path in test_paths:
                    source = test_paths[path]
                    require(added[path] == test_sources["import"], "Sai lần nhập " + path)
                    row.update(classification="UPSTREAM_DERIVED", source=source["upstreamPath"],
                               sourceCommit=test_sources["upstream"], sourceBlob=source["upstreamBlob"],
                               evidence="zalo-test-origins.json")
                if matches[blob]:
                    row["matchingTrees"] = sorted(matches[blob])
                if path in research:
                    row.update(research[path])
                if path in by_path:
                    entry = by_path[path]
                    require(entry["heads"][branch]["blob"] == blob and added[path] == imports["imported"], path)
                    if supported(entry, branch):
                        require(item["classification"] == "UPSTREAM_DERIVED", path)
                        row.update(source=entry["upstreamPath"], sourceCommit=imports["source"],
                                   sourceBlob=entry["upstreamBlob"], evidence="import-review.json",
                                   priorCredits=item["headerRefs"])
                if path in renamed and branch in renamed[path]["heads"]:
                    candidate = renamed[path]
                    require(not supported(by_path[path], branch) and
                            candidate["heads"][branch]["blob"] == blob and
                            candidate["imported"] == by_path[path]["imported"] and
                            added[path] == extra["importCommit"] == imports["imported"] and
                            extra["sourceCommit"] == imports["source"], path)
                    if evidence(candidate, branch):
                        require(row["classification"] == "UPSTREAM_DERIVED" and "evidence" not in row, path)
                        row.update(source=candidate["source"], sourceCommit=extra["sourceCommit"],
                                   sourceBlob=candidate["sourceBlob"], evidence="renamed-sources.json",
                                   priorCredits=item["headerRefs"])
                if path.startswith(ICON_PREFIX) and path[len(ICON_PREFIX):].split("/")[0] in ("glitch", "nature", "pixel"):
                    require("Nezumi-2711/morphe-patches" in matches[blob] and
                            added[path] == seen[path, blob] == test_sources["import"], path)
                    row.update(classification="VERBATIM_UPSTREAM", source=path, sourceBlob=blob,
                               sourceCommit=test_sources["upstream"], evidence="../07-generated-and-icons.md")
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
                if (branch, path) in translations:
                    require(row["classification"] == "UNVERIFIED" and "evidence" not in row, path)
                    row.update(translations[branch, path])
                    if item.get("headerRefs"):
                        row["priorCredits"] = item["headerRefs"]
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
