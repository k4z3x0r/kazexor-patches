"""Kiểm tra bằng chứng bản thử. Không chứng nhận tác giả bằng tiêu đề tệp."""
import argparse
import collections
import hashlib
import json
import re
import sys
import xml.etree.ElementTree as ET
import zipfile
from pathlib import Path
import dependency_evidence

ROOT = Path(__file__).resolve().parents[1]
MODIFIED = "Modified by https://github.com/k4z3x0r/kazexor-patches"
ORIGINS = {"UPSTREAM_DERIVED", "VERBATIM_UPSTREAM", "THIRD_PARTY_DEPENDENCY", "UNVERIFIED", "GENERATED"}
LICENSES = {"GPL-3.0-only", "Apache-2.0"}
REQUIRED_EVIDENCE = {
    dependency_evidence.REPORT,
    "engineering/perf-stock.json", "engineering/perf-patched.json",
    "engineering/apk-comparison.json",
    "engineering/soak-patched.json", "engineering/paired.json",
    "NOTICE", "LICENSE", "THIRD_PARTY_NOTICES.md", "licenses/Apache-2.0.txt",
    "docs/compatibility/stock.json", "engineering/validation.json", "engineering/runtime.json",
    "engineering/probe.txt", "engineering/widget-stock.json", "engineering/widget-patched.json",
}
CODE = {".kt", ".java", ".kts", ".c", ".cc", ".cpp", ".h", ".hpp", ".rs", ".smali", ".py", ".jar", ".so"}
OMIT = {"build", ".gradle", ".kotlin", ".git", "__pycache__"}


def check(ok, message):
    if not ok:
        raise ValueError(message)


def digest(data):
    return hashlib.sha256(data).hexdigest()


def read(root, path):
    return (root / path).read_text(encoding="utf-8")


def parse(root, path):
    return json.loads(read(root, path))


def source_hash(path):
    data = path.read_bytes()
    return digest(data if path.suffix == ".jar" else data.replace(b"\r\n", b"\n"))


def verify_widget(root, spec, runtime):
    stock, patched = (parse(root, f"engineering/widget-{mode}.json") for mode in ("stock", "patched"))
    check(stock["build"] and stock["build"] == patched["build"] and stock["avd"] != patched["avd"],
          "Widget control requires separate AVDs on the same Android build")
    for mode, result, installed in (("stock", stock, sorted(spec["parts"].values())),
                                    ("patched", patched, [runtime["signed"]])):
        check(result["mode"] == mode and result["status"] == "PASS" and result["installed"] == installed,
              f"Wrong widget input: {mode}")
        check(result["initial"] == result["restored"] == [452, 588] and
              result["tap"] == spec["name"] + "/.MainActivity", f"Widget restoration or launch failed: {mode}")
    check(stock["horizontal"] == stock["both"] == stock["initial"] and
          patched["horizontal"] == [205, 588] and patched["both"] == [205, 273],
          "Widget resize not demonstrated against stock")


def verify_samples(root):
    for mode in ("stock", "patched"):
        sample = parse(root, f"engineering/perf-{mode}.json")
        widget = parse(root, f"engineering/widget-{mode}.json")
        check(sample["mode"] == mode and sample["avd"] == f"kazexor-perf-{mode}-35" and
              sample["build"] == widget["build"] and sample["installed"] == widget["installed"],
              "Performance input mismatch")
        check(sample["elapsedSeconds"] >= 81 and sample["foregroundChecks"] == 12 and
              sample["crashOrAnrExits"] == 0 and
              all(len(sample[key]) == 3 and all(type(n) is int and n > 0 for n in sample[key])
                  for key in ("coldMs", "pssKiB")) and
              all(type(sample[key]) is int and sample[key] >= 0 for key in ("receivedBytes", "sentBytes")),
              "Incomplete Locket sample")


def verify_comparison(root, runtime, validation, refs):
    comparisons = parse(root, "engineering/apk-comparison.json")
    check(set(comparisons) == set(validation["apps"]), "Incomplete APK comparisons")
    blocked = []
    for ref in refs:
        app = ref["app"]
        row = comparisons[app]
        control, patched = row["control"], row["patched"]
        check(all(re.fullmatch("[0-9a-f]{64}", side[k]) for side in (control, patched)
                  for k in ("manifest", "signed", "table", "xml")), "Malformed comparison hashes")
        check(control["manifest"] == patched["manifest"] and control["xml"] != patched["xml"] and
              control["signed"] != patched["signed"] == runtime[app]["signed"] and
              row["dexUnchanged"] == validation["apps"][app]["dexUnchanged"],
              "Mismatched APK controls")
        table_changed = control["table"] != patched["table"]
        check(row["tableUnchanged"] is (not table_changed) and
              row["changedEntries"] == sorted([ref["resource"]] + (["resources.arsc"] if table_changed else [])) and
              0 <= row["renamedResources"] <= row["resourceIds"] and row["resourceIds"] > 0 and
              (table_changed or row["renamedResources"] == 0), "Inconsistent resource evidence")
        if table_changed:
            blocked.append(f"{app}.resourceTable=FAIL ({row['renamedResources']} renamed)")
    return blocked


def verify_repeated_launches(root):
    previous = parse(root, "engineering/perf-patched.json")
    paired = parse(root, "engineering/paired.json")
    soak = parse(root, "engineering/soak-patched.json")
    apks = parse(root, "engineering/apk-comparison.json")["locket"]
    check(all(paired[key] == previous[key] == soak[key] for key in ("build", "avd")) and
          paired["inputs"] == {k: apks[k]["signed"] for k in ("patched", "control")} and
          soak["installed"] == previous["installed"], "Wrong repeated launch inputs")
    samples = paired["samples"]
    check([r["mode"] for r in samples] == ["patched", "control", "control", "patched", "control", "patched"] and
          all(type(s[k]) is int and s[k] > 0 for s in samples for k in ("warmupMs", "coldMs", "pssKiB")),
          "Incomplete paired launches")
    observations = soak["samples"]
    check(soak["processUnchanged"] is True and soak["newExitRecords"] == 0 and len(observations) == 21 and
          all(30 * i <= s["seconds"] < 30 * (i + 1) and s["pssKiB"] > 0 and
              s["returnedHome"] is (i in (4, 8, 12, 16, 20)) for i, s in enumerate(observations)),
          "Incomplete observation window")


def verified_tests(root):
    passed = collections.Counter()
    for report in (root / "patches/build/test-results/test").glob("TEST-*.xml"):
        suite = ET.parse(report).getroot()
        cases = suite.findall("testcase")
        check(len(cases) == int(suite.get("tests", "-1")) and
              all(suite.get(k) == "0" for k in ("skipped", "errors", "failures")),
              "Incomplete or failing Gradle test suite")
        for case in cases:
            check(not list(case), "Incomplete Gradle test")
            if case.get("classname") == "io.kazexor.ResourceTest":
                passed[case.get("name")] += 1
    return {name for name, count in passed.items() if count == 1}


def audit(root=ROOT, release=False, verbose=False):
    reg = parse(root, "docs/provenance-registry.json")
    catalog = parse(root, "patches-list.json")
    baseline = parse(root, "docs/compatibility/stock.json")
    validation = parse(root, "engineering/validation.json")
    runtime = parse(root, "engineering/runtime.json")
    version = catalog["version"]
    check(len({p["name"] for p in catalog["patches"]}) == len(catalog["patches"]), "Duplicate patch")
    check(version == reg["version"] and f"version={version}" in read(root, "gradle.properties").splitlines(),
          "Version mismatch")
    files = {p.relative_to(root).as_posix() for p in root.rglob("*")
             if p.is_file() and not OMIT.intersection(p.relative_to(root).parts)}
    sources = {p for p in files if Path(p).suffix in CODE or p in ("gradlew", "gradlew.bat") or
               p.startswith("patches/src/main/")}
    records = {item["path"]: item for item in reg["files"]}
    check(len(records) == len(reg["files"]) and sources <= records.keys(), f"Unclassified: {sources - records.keys()}")
    for path, item in records.items():
        check(path in files and not (root / path).is_symlink(), f"Missing or linked file: {path}")
        check(item["license"] in LICENSES and item["origin"] in ORIGINS, f"License/origin: {path}")
        check(all(item.get(key) for key in ("author", "component", "research", "history", "verification", "tests")),
              f"Incomplete provenance: {path}")
        check(source_hash(root / path) == item["sha256"], f"Review changed source: {path}")
        if item["origin"] == "UPSTREAM_DERIVED":
            check(item["sourceCommit"] in read(root, path) and MODIFIED in read(root, path), f"Attribution: {path}")
        if item["origin"] == "VERBATIM_UPSTREAM":
            check(item["sha256"] == item["upstreamSha256"], f"Upstream mismatch: {path}")
    check(REQUIRED_EVIDENCE <= reg["pinned"].keys(), "Missing protected evidence")
    count, artifacts = dependency_evidence.verify(root)
    if verbose:
        print(f"Gradle: {count} components, {artifacts} pinned files")
    for name, sha in reg["pinned"].items():
        check(source_hash(root / name) == sha, f"Protected notice or evidence changed: {name}")
    for path in files:
        if not path.endswith((".md", ".kt", ".java", ".kts", ".json", ".yml")):
            continue
        doc = read(root, path)
        check(not re.search(r"clean[\s‐‑_-]*room|100%\s+independent|KazeXor Name & Branding Restriction", doc, re.I),
              f"Unsupported claim: {path}")
        if path.endswith(".md"):
            for target in re.findall(r"\]\(([^)\s]+)\)", doc):
                if target.startswith(("https://", "#")):
                    continue
                local = ((root / path).parent / target.split("#")[0]).resolve()
                check(local.is_relative_to(root.resolve()) and local.is_file(), f"Broken link: {path} -> {target}")
    patches = {p["name"]: p for p in catalog["patches"]}
    check(len(patches) == len(catalog["patches"]) == len(reg["patches"]) == len(baseline) == 2,
          "Duplicate or missing patch")
    check(set(baseline) == set(validation["apps"]) == {"locket", "zalo"}, "Unexpected applications")
    check({p["name"] for p in reg["patches"]} == set(patches), "Unclassified patch")
    verify_widget(root, baseline["locket"], runtime["locket"])
    verify_samples(root)
    template = read(root, ".github/ISSUE_TEMPLATE/v2.yml")
    choices = re.findall(r"^        - (.+)$", template.partition("      options:\n")[2].partition("    validations:")[0], re.M)
    check(sorted(choices) == sorted(patches), "Issue template catalog drift")
    banner = ET.parse(root / ".github/assets/kazexor-banner-v2.svg")
    check(not any(node.tag.split("}")[-1] in {"script", "image", "foreignObject"} or
                  any(k.lower().startswith("on") or "href" in k for k in node.attrib)
                  for node in banner.iter()), "Active content in banner")
    passed = verified_tests(root)
    check({ref["app"] for ref in reg["patches"]} == set(baseline), "Duplicate application evidence")
    expected_classes = set()
    blocked = verify_comparison(root, runtime, validation, reg["patches"])
    verify_repeated_launches(root)
    for ref in reg["patches"]:
        app = ref["app"]
        spec = baseline[app]
        p = patches[ref["name"]]
        check(p["name"] == spec["patch"] and p["default"] is False and not p["name"].startswith("X0R"),
              f"Incorrect selection: {app}")
        package, = p["compatiblePackages"]
        target, = package["targets"]
        check(package["packageName"] == spec["name"] and package["signatures"] == [spec["signer"]] and
              target["version"] == spec["versionName"] and target["minSdk"] == spec["minSdk"] and
              target["versionCodes"] == {"ARM64_V8A": spec["versionCode"]} and target["isExperimental"],
              f"Compatibility drift: {app}")
        result = validation["apps"][app]
        check(all(re.fullmatch("[0-9a-f]{64}", value) for value in
                  [*spec["parts"].values(), spec["signer"], result["unsigned"], runtime[app]["signed"]]),
              f"Malformed input or output digest: {app}")
        check(ref["path"] in records and records[ref["path"]]["component"] == ref["component"] and
              ref["implementation"] == "engineering/validation.json" and ref["runtime"] == "engineering/runtime.json" and
              ref["tests"] == records[ref["path"]]["tests"][:2], f"Patch evidence mismatch: {app}")
        check(result["stock"] == spec["parts"]["base.apk"] and result["dexUnchanged"] > 0 and
              result["resources"] == result["validate"] == "PASS", f"Missing APK validation: {app}")
        check(set(ref["tests"]) <= passed and len(set(ref["tests"])) >= 2, f"Missing test results: {app}")
        code = read(root, ref["path"])
        check(code.count("= patch(") == 1 and code.count("execute {") == 1 and
              f'document("{ref["resource"]}").use' in code and
              f'{ref["entry"]}(it.documentElement)' in code and ref["mutation"] in code,
              f"Unconnected execution path: {app}")
        check(ref["name"] in read(root, "PATCHES.md"), f"Patch documentation missing: {app}")
        expected_classes.add("io.kazexor." + Path(ref["path"]).stem + "Kt")
        for step in ("install", "launch", "feature"):
            if runtime[app][step] != "PASS":
                blocked.append(f"{app}.{step}={runtime[app][step]}")
    bundle = root / f"patches/build/libs/patches-{version}.mpp"
    with zipfile.ZipFile(bundle) as archive:
        check(archive.testzip() is None and len(archive.namelist()) == len(set(archive.namelist())), "Corrupt MPP")
        check(f"Version: {version}" in archive.read("META-INF/MANIFEST.MF").decode().splitlines(), "MPP version")
        index = archive.read("META-INF/morphe/patch-classes").decode().splitlines()
        check(len(index[2:]) == 2 and set(index[2:]) == expected_classes, "MPP index mismatch")
        classes = {p[:-6].replace("/", ".") for p in archive.namelist() if p.endswith(".class")}
        check(classes == expected_classes | {
            "util.JsonCompatibility", "util.JsonCompatibility$Target", "util.JsonPatch",
            "util.JsonPatch$Option", "util.PatchListGeneratorKt", "util.PatchListGeneratorKt$WhenMappings",
            "util.PatchListGeneratorKt$generatePatchList$$inlined$sortedBy$1"
        } and [n for n in archive.namelist() if n.endswith(".dex")] == ["classes.dex"],
            "Unreviewed executable content in MPP")
        check(archive.read("classes.dex").startswith(b"dex\n"), "Missing Android DEX")
        for name in ("LICENSE", "NOTICE"):
            check(archive.read("META-INF/kazexor/" + name) == (root / name).read_bytes(), f"Missing {name}")
    actual = digest(bundle.read_bytes())
    if actual != validation["bundle"] and verbose:
        with zipfile.ZipFile(bundle) as archive:
            for entry in archive.infolist():
                print(entry.filename, entry.date_time, digest(archive.read(entry)))
    check(actual == validation["bundle"], f"Untested binary: {actual} expected {validation['bundle']}")
    if verbose:
        print(f"Validated MPP SHA-256: {actual}")
    if release:
        check(not blocked, "Runtime blocked: " + ", ".join(blocked))
        for step in ("battery", "network", "longRunAnr"):
            check(runtime[step] == "PASS", f"Missing runtime measurement: {step}")
        check(runtime["release"] == runtime["device"] == "PASS", "Device acceptance unavailable")
        check(all(item["origin"] != "UNVERIFIED" for item in records.values()), "Origin review pending")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--strict", required=True, action="store_true")
    parser.add_argument("--release", action="store_true")
    args = parser.parse_args()
    try:
        audit(release=args.release, verbose=True)
        print("PASS: source inventory, attribution, catalog, compiled tests and evidence checks")
    except (ValueError, KeyError, OSError, zipfile.BadZipFile) as exc:
        sys.exit(f"FAIL: {exc}")
