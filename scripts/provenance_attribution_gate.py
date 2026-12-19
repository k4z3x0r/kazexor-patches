"""Kiểm tra bằng chứng bản thử. Không chứng nhận tác giả bằng tiêu đề tệp."""
import argparse
import collections
from datetime import datetime
import hashlib
import json
import re
import sys
import unicodedata
import xml.etree.ElementTree as ET
import zipfile
from pathlib import Path
import dependency_evidence
import check_docs
import verify_portfolio_apks

ROOT = Path(__file__).resolve().parents[1]
MODIFIED = "Modified by https://github.com/k4z3x0r/kazexor-patches"
ORIGINS = {"UPSTREAM_DERIVED", "VERBATIM_UPSTREAM", "THIRD_PARTY_DEPENDENCY", "UNVERIFIED",
           "GENERATED", "VERIFIED_ORIGINAL"}
TEMPLATE = "14c57f5ed8013ca20bc8e39b0b5fd558a859331e"
INITIAL_TEMPLATE = "2ec9a267f653095ecc41b9058766f904ad86c51e"
INITIAL_FILES = {
    ".editorconfig": "d55845a878a39a411bfad360dd6c5034178c24f7a652a7e6e95883b0139ab8cf",
    ".github/assets/add-to-morphe.svg": "558852f7336c08151ff9c3e1b44c4c3859048e9b8cde386f4c5730d9e3917d7b",
    ".github/assets/blank-app-icon.svg": "bbe6d34722758173c0021242b8665363757c0cce828c5fd4fb1fc9a95b868442",
    ".github/assets/universal-icon.svg": "8c68f48d24c372f5e700b5829aca03f9af13ed79d00d599dbfde9662d8a2bfa5",
    ".github/dependabot.yml": "c7c4b3baec6bdbe3ce33cb67cde3b951670c3c03c48b07453c5a24b3576795e2",
    ".github/workflows/open_pull_request.yml": "e54ad80656f1f2460bec4d94ebe95a5efdc50813d02fa2f1dbb9f9588b64269a",
    ".github/workflows/release.yml": "913e6d7d761e9756201a8fe5e4156303a8887a271ee12278e98ae450918a1a5f",
    ".releaserc": "a8951c905731079ffa456b522fc50a6061f70599de0d4cba3dfa90ac7d303ed0"
}
TEMPLATE_FILES = {
    **INITIAL_FILES,
    "scripts/release-bundle.mjs": INITIAL_FILES[".releaserc"],
    ".github/scripts/generate_patches_readme.py": "9409b578a3ce92e08a466b1f6c21288ca0993a2cb696fc3b1a073889d15231e2",
    "patches/build.gradle.kts": "e8e38a8fa58eafffa7dd8596df2428c7a9ec78bfc544241171c51e349038c878",
    "settings.gradle.kts": "b573bc03fa53d598e45351d6c51972b872b4031a2988d7abb6364d5e46189adc",
    "gradle/libs.versions.toml": "e66917ee11013307f5c160bb524f6fb1538c9861d9b78fb37b0b1ffa3f11bbb5",
    "patches/src/main/kotlin/util/PatchListGenerator.kt":
        "2806f36e7f5d57ab9059655222268cda82fa382e49a6762ca2a706ab8e5aff9b",
}
WRAPPER = {"gradlew", "gradlew.bat", "gradle/wrapper/gradle-wrapper.jar", "gradle/wrapper/gradle-wrapper.properties"}
GENERATED = {"gradle/verification-metadata.xml", "patches-list.json"}
TERMS = {
    "NOTICE": "135c709eda06e2626fcb644e39143109ae5db4389b98d8b305654e8e152907b2",
    "LICENSE": "3972dc9744f6499f0f9b2dbf76696f2ae7ad8af9b23dde66d6af86c9dfb36986",
    "licenses/Apache-2.0.txt": "cfc7749b96f63bd31c3c42b5c471bf756814053e847c10f3eb003417bc523d30",
}
LICENSES = {"GPL-3.0-only", "Apache-2.0"}
REQUIRED_EVIDENCE = {
    *verify_portfolio_apks.FILES,
    dependency_evidence.REPORT, "package.json", "package-lock.json",
    "engineering/zalo-api35-reverse.json", "engineering/portfolio/public-sources.md",
    "engineering/zalo-api35-four-arms.json", "engineering/locket-api35-widget-retest.json",
    "engineering/portfolio/inventory.json", "engineering/portfolio/local-inputs.json",
    "engineering/history-reconciliation.tsv", "engineering/30-tree-audit.tsv",
    "engineering/perf-stock.json", "engineering/perf-patched.json",
    "engineering/apk-comparison.json", "engineering/locket-login-entry.json",
    "engineering/locket-api35-phone-entry.json", "engineering/locket-auth-service.json",
    "engineering/zalo-api35-preserved.json",
    "engineering/zalo-split.json",
    "engineering/zalo-case.json",
    "engineering/zalo-api34.json", "engineering/zalo-api34-timed.json", "engineering/zalo-api34-preserved.json",
    "engineering/zalo-api35-control-retest.json",
    "engineering/zalo-api35-paired-retest.json",
    "engineering/soak-patched.json", "engineering/soak-long.json", "engineering/paired.json",
    "NOTICE", "LICENSE", "THIRD_PARTY_NOTICES.md", "licenses/Apache-2.0.txt",
    "docs/compatibility/stock.json", "engineering/validation.json", "engineering/runtime.json",
    "engineering/widget-control.json", "engineering/probe.txt", "engineering/widget-stock.json", "engineering/widget-patched.json",
}
CODE = {".kt", ".java", ".kts", ".c", ".cc", ".cpp", ".h", ".hpp", ".rs", ".smali", ".py", ".mjs", ".jar", ".so",
        ".js", ".cjs", ".ts", ".tsx", ".jsx", ".sh", ".ps1", ".cmd", ".bat", ".dex", ".aar"}
OMIT = {"build", ".gradle", ".kotlin", ".git", "__pycache__", "node_modules"}


def check(ok, message):
    if not ok:
        raise ValueError(message)


def digest(data):
    return hashlib.sha256(data).hexdigest()


def read(root, path):
    return (root / path).read_text(encoding="utf-8")


def parse(root, path):
    return json.loads(read(root, path))


def check_claims(text, path):
    normalized = unicodedata.normalize("NFKC", text)
    normalized = "".join(c for c in normalized if unicodedata.category(c) != "Cf")
    check(not re.search(r"clean[\s‐‑‒–—−_-]*room|100%\s+(?:independent|original)|"
                        r"KazeXor Name & Branding Restriction", normalized, re.I),
          f"Unsupported claim: {path}")


def verify_bundle_contents(archive):
    expected = {"META-INF/MANIFEST.MF", "META-INF/io.kazexor.v2_patches.kotlin_module",
                "META-INF/kazexor/LICENSE", "META-INF/kazexor/NOTICE",
                "META-INF/morphe/patch-classes", "classes.dex"}
    for entry in archive.infolist():
        if entry.is_dir():
            check(entry.file_size == 0, "Unexpected MPP directory content")
            continue
        name = entry.filename
        if not name.endswith(".class"):
            check(name in expected, f"Unreviewed MPP entry: {name}")
            expected.remove(name)
        check_claims(archive.read(entry).decode("utf8", "replace"), name)
    check(not expected, f"Missing MPP entries: {sorted(expected)}")


def source_hash(path):
    data = path.read_bytes()
    return digest(data if path.suffix == ".jar" else data.replace(b"\r\n", b"\n"))


def verify_widget(root, spec, runtime):
    control_hash = parse(root, "engineering/apk-comparison.json")["locket"]["control"]["signed"]
    inputs = {"stock": sorted(spec["parts"].values()), "control": [control_hash], "patched": [runtime["signed"]]}
    reports = {key: parse(root, f"engineering/widget-{key}.json") for key in inputs}
    stock, control, patched = reports["stock"], reports["control"], reports["patched"]
    check(stock["build"] and len({row["build"] for row in reports.values()}) == 1 and
          all(row["avd"] for row in reports.values()) and len({row["avd"] for row in reports.values()}) == 3,
          "Widget control requires separate AVDs on the same Android build")
    check(control_hash != runtime["signed"] and control_hash not in inputs["stock"], "Widget control APK reused")
    for mode, installed in inputs.items():
        result = reports[mode]
        check(result["mode"] == mode and result["status"] == "PASS" and result["installed"] == installed,
              f"Wrong widget input: {mode}")
        check(result["initial"] == result["restored"] == [452, 588] and
              result["tap"] == spec["name"] + "/.MainActivity", f"Widget restoration or launch failed: {mode}")
    check(stock["horizontal"] == stock["both"] == stock["initial"] and
          control["horizontal"] == control["both"] == control["initial"] and
          patched["horizontal"] == [205, 588] and patched["both"] == [205, 273],
          "Widget resize not demonstrated against stock and merged control")


def verify_samples(root):
    for mode in ("stock", "patched"):
        sample = parse(root, f"engineering/perf-{mode}.json")
        widget = parse(root, f"engineering/widget-{mode}.json")
        check(sample["mode"] == mode and sample["avd"] == f"kazexor-perf-{mode}-35" and
              sample["build"] == widget["build"] and sample["installed"] == widget["installed"],
              "Performance input mismatch")
        check(sample["elapsedSeconds"] >= 81 and sample["foregroundChecks"] == 12 and
              type(sample["crashOrAnrExits"]) is int and sample["crashOrAnrExits"] == 0 and
              all(len(sample[key]) == 3 and all(type(n) is int and n > 0 for n in sample[key])
                  for key in ("coldMs", "pssKiB")) and
              all(type(sample[key]) is int and sample[key] >= 0 for key in ("receivedBytes", "sentBytes")),
              "Incomplete Locket sample")


def verify_split_observation(root, baseline, runtime):
    sample = parse(root, "engineering/zalo-split.json")
    comp = sample["comparison"]
    active = parse(root, "engineering/apk-comparison.json")["zalo"]
    check(sample["testSigner"] == runtime["testCertificateSHA256"] and
          sample["build"] == parse(root, "engineering/widget-stock.json")["build"] and
          sample["waitSeconds"] == [3, 7, 15], "Unexpected split environment")
    check(comp["changed"] == ["res/xml/sharing_shortcut.xml"] and comp["entries"] == 10300 and
          comp["xml"] == active["patched"]["xml"] and
          comp["table"] == "003750674a78b339549331ed9c1c9ce89d8df203f51916f8c7fd5bedbbbddae3" and
          comp["manifest"] == "63f02a6418a6dddf3a72bb5c1ac9505e5081e931f6637076458ce63a7950a4fd",
          "Split resource isolation failed")
    runs = sample["runs"]
    check(set(runs) == {"stock", "base", "control"} and
          runs["stock"]["installed"] == [baseline["parts"][k] for k in sorted(baseline["parts"])] and
          runs["base"]["installed"][1:] == runs["control"]["installed"][1:] and
          len({h for run in runs.values() for h in run["installed"]}) == 7,
          "Split inputs mismatch")
    for mode, run in runs.items():
        check(run["variant"] == mode and run["startOk"] is True and len(run["installed"]) == 3 and
              all(re.fullmatch("[0-9a-f]{64}", h) for h in run["installed"]) and
              len(run["samples"]) == 3, "Incomplete split observation")
        sustained = all(s["foreground"] is True and s["running"] is True for s in run["samples"])
        check(sustained == (mode == "stock") and (not run["exits"] if sustained else
              all(s["foreground"] is False and s["running"] is False for s in run["samples"]) and
              any("(EXIT_SELF)" in line and "status=0" in line for line in run["exits"])),
              "Historical split observation mismatch")


def verify_zalo_case(root, runtime, validation):
    sample = parse(root, "engineering/zalo-case.json")
    check(sample["build"] == parse(root, "engineering/widget-stock.json")["build"] and
          sample["abi"] == "x86_64,arm64-v8a" and sample["waitSeconds"] == [3, 7, 15] and
          sample["testSigner"] == runtime["testCertificateSHA256"] and
          sample["signed"] == runtime["zalo"]["signed"] and
          sample["unsigned"] == validation["apps"]["zalo"]["unsigned"] and
          sample["signingMetadataDelta"] == ["META-INF/MANIFEST.MF", "META-INF/V2-LOCAL.RSA",
                                              "META-INF/V2-LOCAL.SF", "stamp-cert-sha256"],
          "Zalo case-sensitive input mismatch")
    check(sample["rejectedWorkspace"] == {"exitCode": 1, "wroteApk": False,
                                           "message": "Zalo resource names changed."},
          "Missing rejected workspace evidence")
    runs = sample["attempts"]
    check(len(runs) == runtime["zalo"]["attempts"] == 2 and
          all(r["startOk"] is True and len(r["samples"]) == 3 and
              all(type(s["running"]) is bool and type(s["foreground"]) is bool for s in r["samples"])
              for r in runs) and isinstance(sample["exitInfoAfterBoth"], list),
          "Incomplete Zalo startup observation")
    stayed = not sample["exitInfoAfterBoth"] and all(
        s["running"] and s["foreground"] for r in runs for s in r["samples"])
    check(runtime["zalo"]["launch"] == ("PASS" if stayed else "FAIL") and
          (stayed or runtime["zalo"]["feature"] == "BLOCKED"),
          "Zalo launch contradicts observations")
    if not stayed:
        check(sample["exitInfoAfterBoth"] and all("(EXIT_SELF)" in e and e.endswith("status=0")
                                                  for e in sample["exitInfoAfterBoth"]) and
              runtime["zalo"]["exit"] == "EXIT_SELF status=0", "Missing Zalo exit evidence")


def verify_android14(root, runtime, baseline, *, timed=False):
    data = parse(root, "engineering/zalo-api34-timed.json" if timed else "engineering/zalo-api34.json")
    check(data["avds"] == {mode: f"kazexor-zalo-api34-{mode}" for mode in ("stock", "control", "patched")} and
          data["sdk"] == 34 and
          data["build"] == "google/sdk_gphone64_x86_64/emu64xa:14/UE1A.230829.036.A4/12096271:user/release-keys" and
          data["abi"] == ["x86_64", "arm64-v8a"] and data["waitSeconds"] == [3, 7, 15] and
          data["settleSeconds"] == 30,
          "Unexpected Android 14 environment")
    split = parse(root, "engineering/zalo-split.json")["runs"]["control"]
    hashes = {"stock": sorted(baseline["parts"].values()), "control": sorted(split["installed"]),
              "patched": [runtime["zalo"]["signed"]]}
    check(data["runs"].keys() == hashes.keys(), "Missing Android 14 variant")
    observed = {}
    for mode, expected in hashes.items():
        run = data["runs"][mode]
        check(run["installed"] == expected and run["startOk"] is True and
              run["avd"] == data["avds"][mode] and run["variant"] == mode and run["sdk"] == 34 and
              run["build"] == data["build"] and run["abi"] == data["abi"] and
              run["waitSeconds"] == data["waitSeconds"] and run["settleSeconds"] == data["settleSeconds"] and
              run["baselineExitRecords"] == 0 and
              run["component"] in ("com.zing.zalo/.ui.SplashActivity", "com.zing.zalo/com.zing.zalo.ui.SplashActivity"),
              "Wrong Android 14 isolated input")
        check(len(run["samples"]) == 3 and all(
            type(sample[key]) is bool for sample in run["samples"] for key in ("running", "foreground")) and
            [sample["waitAfterStartSeconds"] for sample in run["samples"]] == [3, 7, 15],
            "Incomplete Android 14 samples")
        if timed:
            check(all(type(sample.get("elapsedMs")) is int and
                      1000 * target <= sample["elapsedMs"] < 1000 * (target + 1)
                      for target, sample in zip((3, 7, 15), run["samples"], strict=True)),
                  "Invalid Android 14 sample timing")
        exits = run["exits"]
        check(isinstance(exits, list) and all(type(e["reason"]) is int and type(e["status"]) is int
              and isinstance(e["name"], str) and e["name"] and
              (e["subreasonCode"] is None or type(e["subreasonCode"]) is int) and
              (e["subreasonName"] is None or isinstance(e["subreasonName"], str)) and
              (e["importance"] is None or type(e["importance"]) is int) and
              (e["pssKiB"] is None or type(e["pssKiB"]) is int) and
              (e["rssKiB"] is None or type(e["rssKiB"]) is int) for e in exits),
              "Invalid Android 14 exit data")
        check(isinstance(run["filteredExceptionTypes"], list) and all(
            re.fullmatch(r"[A-Za-z_$][\w$]*(?:\.[A-Za-z_$][\w$]*)*(?:Exception|Error)", value)
            for value in run["filteredExceptionTypes"]), "Unsafe Android 14 crash diagnostics")
        categories = run["filteredRuntimeCategories"]
        allowed_categories = {"fatal_exception", "security_exception", "signature_or_certificate",
                              "integrity_or_tamper", "native_linker", "verification", "system_exit_call",
                              "kill_process_call", "exit_requested", "process_died", "process_killed",
                              "process_exited", "force_stopping"}
        check(isinstance(categories, dict) and set(categories) <= allowed_categories and all(
            type(count) is int and count > 0 for count in categories.values()),
            "Unsafe Android 14 runtime diagnostics")
        stayed = all(s["running"] and s["foreground"] for s in run["samples"])
        if not stayed or runtime["zalo"]["api34"][mode] == "FAIL":
            check(exits and all(e["reason"] == 1 and e["name"] == "EXIT_SELF" and e["status"] == 0
                                for e in exits),
                  "Missing Android 14 exit evidence")
        observed[mode] = "PASS" if stayed and not exits else "FAIL"
        check(run["status"] == observed[mode], "Android 14 run status contradicts exits")
    check(observed == runtime["zalo"]["api34"] and observed["stock"] == "PASS",
          "Android 14 observation contradicts status")
    return observed["patched"]


def verify_android35_control(root, runtime, baseline):
    data = parse(root, "engineering/zalo-api35-control-retest.json")
    hashes = sorted(["0f0b01ca6a19d54eba735e666fe22d1e4c8fdba9d693fe7e410814ded5c1e90c",
                     "b64323d7921e953f145860f1b71e31ce952740aff1130e79a44beb2f6cc242da",
                     "0da81505bc5c62a828d8b1ac4b8cc4b451925cb9e414fae8535d87612b478e8a"])
    check(data["avd"] == "xor-api35-nonroot" and data["api"] == 35 and
          data["abi"] == "x86_64,arm64-v8a" and data["package"] == baseline["name"] and
          data["versionName"] == baseline["versionName"] and data["versionCode"] == baseline["versionCode"] and
          data["testSigner"] == runtime["testCertificateSHA256"] and
          data["settleAfterInstallSeconds"] == 30 and data["baselineExitRecords"] == 0 and
          data["variant"] == "resigned-unmodified-control" and data["launchAccepted"] is True and
          data["installedSha256"] == hashes and data["rawLogsStored"] is False,
          "Wrong Android 15 Zalo control input")
    samples = data["samples"]
    check(len(samples) == 3 and all(type(row.get("running")) is bool and
          type(row.get("foreground")) is bool for row in samples) and
          [row["waitAfterStartSeconds"] for row in samples] == [3, 7, 15],
          "Incomplete Android 15 Zalo samples")
    exits = data["exitRecords"]
    check(isinstance(exits, list) and all(type(row["reasonCode"]) is int and
          isinstance(row["reason"], str) and type(row["status"]) is int and
          (row["subreasonCode"] is None or type(row["subreasonCode"]) is int) and
          (row["subreason"] is None or isinstance(row["subreason"], str)) for row in exits),
          "Invalid Android 15 Zalo exit data")
    observed = "PASS" if all(row["running"] and row["foreground"] for row in samples) and not exits else "FAIL"
    if observed == "FAIL":
        check(exits and all(row["reasonCode"] == 1 and row["reason"] == "EXIT_SELF" and
                            row["status"] == 0 for row in exits),
              "Missing Android 15 Zalo exit evidence")
    check(data["status"] == observed == runtime["zalo"]["api35Control"],
          "Android 15 Zalo observation contradicts status")
    paired = parse(root, "engineering/zalo-api35-paired-retest.json")
    check(paired["avd"] == data["avd"] and paired["api"] == data["api"] and
          paired["abi"] == data["abi"] and paired["package"] == baseline["name"] and
          paired["versionName"] == baseline["versionName"] and
          paired["versionCode"] == baseline["versionCode"] and
          paired["testSigner"] == runtime["testCertificateSHA256"] and
          paired["initialExitRecords"] == 0 and paired["betweenVariantExitRecords"] == 0 and
          paired["rawLogsStored"] is False and len(paired["runs"]) == 2,
          "Invalid paired Android 15 Zalo controls")
    expected_runs = {
        "stock": (sorted(baseline["parts"].values()), "PASS"),
        "resigned-unmodified-control": (hashes, "FAIL"),
    }
    for run, expected_variant in zip(paired["runs"], expected_runs.items(), strict=True):
        variant, (expected_hashes, expected_status) = expected_variant
        check(run["variant"] == variant and run["installedSha256"] == expected_hashes and
              run["status"] == expected_status and len(run["samples"]) == 3 and
              [sample["waitAfterStartSeconds"] for sample in run["samples"]] == [3, 7, 15] and
              all(type(sample["running"]) is bool and type(sample["foreground"]) is bool
                  for sample in run["samples"]),
              "Mismatched paired Android 15 Zalo run")
        stayed = all(sample["running"] and sample["foreground"] for sample in run["samples"])
        exits = run["exitRecords"]
        if expected_status == "PASS":
            check(stayed and exits == [], "Stock Zalo failed paired Android 15 control")
        else:
            check(not stayed and exits and all(row["reasonCode"] == 1 and row["reason"] == "EXIT_SELF" and
                                                row["status"] == 0 for row in exits),
                  "Signed control did not fail paired Android 15 test")
    check(paired["runs"][0]["status"] == runtime["zalo"]["api35Stock"] and
          paired["runs"][1]["status"] == runtime["zalo"]["api35Control"],
          "Paired Android 15 result contradicts runtime status")
    return observed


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
        scope = validation["apps"][app]["scope"]
        check(scope["changed"] == [ref["resource"]] and scope["entries"] + 2 == row["archiveEntries"]
              and re.fullmatch("[0-9a-f]{64}", scope["control"])
              and scope["control"] != validation["apps"][app]["unsigned"]
              and scope["table"] == patched["table"] and scope["xml"] == patched["xml"],
              "Unsigned resource evidence mismatch")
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
    check(soak["processUnchanged"] is True and type(soak["newExitRecords"]) is int and
          soak["newExitRecords"] == 0 and len(observations) == 21 and
          all(30 * i <= s["seconds"] < 30 * (i + 1) and s["pssKiB"] > 0 and
              s["returnedHome"] is (i in (4, 8, 12, 16, 20)) for i, s in enumerate(observations)),
          "Incomplete observation window")
    verify_long_observation(parse(root, "engineering/soak-long.json"), previous)


def verify_long_observation(data, previous):
    check(data["avd"] == "kazexor-long-locket-35" and data["build"] == previous["build"] and
          [data["installed"]] == previous["installed"] and data["loggedIn"] is False,
          "Wrong extended observation inputs")
    check(data["processUnchanged"] is True and type(data["newExitRecords"]) is int and
          data["newExitRecords"] == 0 and
          all(type(data[k]) is int and data[k] >= 0 for k in ("receivedBytes", "sentBytes")),
          "Invalid extended observation counters")
    samples = data["samples"]
    check(len(samples) == 61 and all(
        type(row["seconds"]) in (int, float) and i * 30 <= row["seconds"] < (i + 1) * 30 and
        type(row["pssKiB"]) is int and row["pssKiB"] > 0 and
        row["returnedHome"] is (i > 0 and i % 4 == 0) for i, row in enumerate(samples)),
        "Incomplete extended observation")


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


def verify_origins(root, records, pins):
    check(all(pins.get(path) == sha for path, sha in TERMS.items()), "Protected license baseline changed")
    required = WRAPPER | GENERATED | set(TEMPLATE_FILES) | {"device/AndroidManifest.xml"}
    check(required <= records.keys(), "Unclassified build inputs")
    for path, item in records.items():
        origin = item["origin"]
        if path in TEMPLATE_FILES:
            sha = TEMPLATE_FILES[path]
            kind = "VERBATIM_UPSTREAM" if sha == item["sha256"] else "UPSTREAM_DERIVED"
            source = ".releaserc" if path == "scripts/release-bundle.mjs" else path
            revision = INITIAL_TEMPLATE if source in INITIAL_FILES else TEMPLATE
            url = f"https://github.com/MorpheApp/morphe-patches-template/blob/{revision}/{source}"
            check(origin == kind and item.get("sourceCommit") == revision and
                  item.get("upstreamSha256") == sha and item["research"] == url, f"Template mismatch: {path}")
            if kind == "UPSTREAM_DERIVED":
                prefix = "# " if path.endswith((".py", ".yml")) or path == ".releaserc" else "// "
                notice = prefix + "Source: " + url + "\n" + prefix + MODIFIED + "\n"
                if path == ".releaserc":
                    check(notice in read(root, "docs/UPSTREAM.md"), "Attribution: .releaserc")
                    parse(root, path)
                else:
                    check(read(root, path).startswith(notice), f"Attribution: {path}")
        elif path in WRAPPER:
            check(origin == "THIRD_PARTY_DEPENDENCY" and item["license"] == "Apache-2.0" and
                  item.get("sourceCommit") == "d822105c78cc3ae77fc285e6b88d436bd380d0f0", "Wrapper provenance")
        elif path in GENERATED:
            check(origin == "GENERATED", f"Generator mismatch: {path}")
        else:
            check(origin in {"UNVERIFIED", "VERIFIED_ORIGINAL"}, f"Unsupported origin override: {path}")
            if origin == "VERIFIED_ORIGINAL":
                review = item.get("review", "")
                check(re.fullmatch(r"engineering/reviews/[a-z0-9-]+\.json", review) and review in pins,
                      f"Missing origin review: {path}")
                evidence = parse(root, review)
                commit = evidence.get("commits", {}).get(path)
                check(isinstance(commit, str) and re.fullmatch("[0-9a-f]{40}", commit)
                      and item.get("sourceCommit") == commit, f"Origin commit mismatch: {path}")
                check(evidence["files"].get(path) == item["sha256"] and evidence["reviewer"].strip() and
                      evidence["rationale"].strip() and evidence["decision"] == origin,
                      f"Origin review mismatch: {path}")
        if path not in WRAPPER:
            check(item["license"] == "GPL-3.0-only", f"Unexpected source license: {path}")


def verify_locket_login(root, stock, runtime, validation):
    report = parse(root, "engineering/locket-login-entry.json")
    comparison = parse(root, "engineering/apk-comparison.json")["locket"]
    runs = report["runs"]
    order = ["patched", "control", "lab3", "stock", "lab2", "lab4", "lab5", "lab6", "lab7"]
    check(report["order"] == order and set(runs) == set(order) and
          report["bundle"] == validation["bundle"] and report["api"] == 35 and
          report["build"] == parse(root, "engineering/widget-stock.json")["build"] and
          report["testSigner"] == runtime["testCertificateSHA256"], "Locket login environment")
    seen = set()
    for name in order:
        row = runs[name]
        renamed = name in {"lab2", "lab3", "lab4", "lab5", "lab7"}
        expected = (("io.kaze.LocketLab", "FAIL", "unavailableAfterRetry", "BLOCKED") if renamed
                    else ("com.locket.Locket", "PASS", "emailForm", "MANUAL_TEST_REQUIRED"))
        check(tuple(row[k] for k in ("package", "entry", "screen", "authentication")) == expected,
              f"Locket login outcome: {name}")
        hashes = row["installedSha256"]
        if name == "stock":
            check(hashes == sorted(stock["parts"].values()), "Locket login stock inputs")
        else:
            check(len(hashes) == 1 and all(re.fullmatch("[0-9a-f]{64}", h)
                  for h in (hashes[0], row["manifest"])), f"Locket login evidence: {name}")
            if name in {"patched", "control"}:
                check(hashes == [comparison[name]["signed"]] and
                      row["manifest"] == comparison[name]["manifest"], f"Locket login APK: {name}")
        check(seen.isdisjoint(hashes), "Locket login reused APK")
        seen.update(hashes)
    check(runs["lab3"]["manifest"] == runs["lab4"]["manifest"] and
          len({runs[name]["manifest"] for name in ("patched", "lab2", "lab3", "lab5", "lab6", "lab7")}) == 6,
          "Locket login manifest controls contradict the comparison")


def verify_phone_authentication(root, spec, runtime, validation):
    """Tách lần mở biểu mẫu khỏi lần xác thực trên cùng điện thoại."""
    entry = parse(root, "engineering/locket-api35-phone-entry.json")
    auth = parse(root, "engineering/locket-auth-service.json")
    lab = parse(root, "engineering/locket-login-entry.json")["runs"]["lab2"]
    before, after = entry["before"], entry["after"]
    stock, patched = auth["stock"], auth["patched"]
    check(entry["bundle"] == validation["bundle"] and entry["testCertificateSHA256"] == runtime["testCertificateSHA256"]
          and entry["versionName"] == spec["versionName"] and entry["abi"] == "arm64-v8a"
          and entry["api"] == auth["api"] == 35 and entry["physical"] is auth["physical"] is True
          and entry["rooted"] is auth["rooted"] is True and entry["testedUtc"][:10] == auth["testedUtc"]
          and entry["versionCode"] == auth["versionCode"] == spec["versionCode"],
          "Locket phone environment mismatch")
    check(before["package"] == lab["package"] and [before["sha256"]] == lab["installedSha256"]
          and before["screen"] == lab["screen"] and before["removed"] is True
          and after["package"] == auth["package"] == spec["name"]
          and after["sha256"] == patched["installed"] == runtime["locket"]["signed"]
          and stock["installed"] == sorted(spec["parts"].values()) and stock["signer"] == spec["signer"],
          "Locket phone APK mismatch")
    check(after["startOk"] is True and after["screen"] == "emailForm" and after["phoneOptionVisible"] is True
          and after["authentication"] == "MANUAL_TEST_REQUIRED"
          and stock["emailForm"] is patched["emailForm"] is True, "Locket phone entry mismatch")
    check(stock["authentication"] == "PASS" and stock["confirmedByTester"] is True
          and stock["authStateNotification"] is True and stock["idTokenNotification"] is True
          and type(stock["exitRecordsAtCheck"]) is int and stock["exitRecordsAtCheck"] == 0
          and stock["appAttestationFailureMessages"] == 2, "Locket stock authentication mismatch")
    check(patched["authentication"] == "FAIL" and patched["signInWithPasswordPermissionDeniedMessages"] == 6
          and patched["installationsHttpStatus"] == 403 and patched["installationsReason"] == "ACCESS_DENIED"
          and patched["appCheckPermissionDenied"] is True and patched["invalidPasswordCodeObserved"] is False,
          "Locket service denial mismatch")
    check(runtime["locket"].get("authentication") == patched["authentication"],
          "Locket authentication summary contradicts trial")
    return patched["authentication"]


def verify_reverse_pair(root, spec, runtime):
    """Đối chiếu dữ liệu lịch sử của phép thử đảo thứ tự, không thay thế lượt nghiệm thu mới."""
    pair = parse(root, "engineering/zalo-api35-reverse.json")
    split = parse(root, "engineering/zalo-split.json")
    check(pair["order"] == ["control", "stock"] and set(pair["runs"]) == set(pair["order"])
          and pair["installMode"] == "adb install-multiple --no-incremental"
          and pair["api"] == 35 and pair["debuggable"] is False and pair["settleSeconds"] == 30
          and pair["package"] == spec["name"] and pair["versionCode"] == spec["versionCode"]
          and pair["versionName"] == spec["versionName"] and pair["stockSigner"] == spec["signer"]
          and pair["testSigner"] == runtime["testCertificateSHA256"] and pair["rawLogsStored"] is False
          and pair["packageAbsentAfterTest"] is True and pair["avdDeleted"] is True,
          "Reverse pair environment mismatch")
    for name, run in pair["runs"].items():
        stock = name == "stock"
        check(run["installedSha256"] == sorted(split["runs"][name]["installed"])
              and run["priorExits"] == 0 and run["launchAccepted"] is True
              and [s["afterLaunchSeconds"] for s in run["samples"]] == [3, 7, 15]
              and all(s["foreground"] is stock and s["running"] is stock for s in run["samples"])
              and run["status"] == ("PASS" if stock else "FAIL"), "Reverse pair launch mismatch")
        exits = run["exits"]
        check(exits == [] if stock else len(exits) == 1 and exits[0]["name"] == "EXIT_SELF"
              and exits[0]["reason"] == 1 and exits[0]["status"] == 0, "Reverse pair exit mismatch")
        markers = run["pidScopedMarkers"]
        check(len(markers) == 19 and all(type(v) is int and v >= 0 for v in markers.values())
              and markers["systemExitZero"] == int(not stock) and markers["missingMetadata"] == 6
              and markers["entryNotFound"] == 2 and collections.Counter(run["markerOrder"]) == collections.Counter(markers),
              "Reverse pair diagnostic mismatch")
    check(pair["runs"]["control"]["markerOrder"] == pair["runs"]["stock"]["markerOrder"] + ["systemExitZero"],
          "Reverse pair order mismatch")
    comparison = pair["staticComparison"]
    check(set(comparison) == set(spec["parts"]) and all(
        info["compressionChanges"] == 0 and 0 <= info["offsetChanges"] <= info["equalEntries"] and
        info["metadataAdded"] + info["metadataRemoved"] == split["signingMetadataDelta"]
        for info in comparison.values()) and sum(info["equalEntries"] for info in comparison.values()) == 10972,
        "Reverse pair ZIP mismatch")


def verify_preserved_control(root, spec, runtime):
    evidence = parse(root, "engineering/zalo-api34-preserved.json")
    control = parse(root, "engineering/zalo-api34-timed.json")["runs"]["control"]
    previous = parse(root, "engineering/zalo-api35-reverse.json")["staticComparison"]
    parts, run = evidence["parts"], evidence["run"]
    check(parts.keys() == spec["parts"].keys() and evidence["testSigner"] == runtime["testCertificateSHA256"]
          and sorted(p["defaultSigned"] for p in parts.values()) == control["installed"]
          and sorted(p["preservedSigned"] for p in parts.values()) == run["installed"]
          and len(set(run["installed"])) == len(parts), "Preserved Zalo inputs mismatch")
    for name, part in parts.items():
        check(part["stock"] == spec["parts"][name] and part["entries"] == previous[name]["equalEntries"]
              and part["movedDefault"] == previous[name]["offsetChanges"]
              and type(part["movedPreserved"]) is int and part["movedPreserved"] == 0
              and type(part["preStampBytes"]) is int and part["preStampBytes"] > 0
              and part["stockPrefix"] == part["preservedPrefix"]
              and all(re.fullmatch("[0-9a-f]{64}", part[key]) for key in ("stockPrefix", "preservedSigned")),
              f"Preserved Zalo ZIP mismatch: {name}")
    check(sum(p["preStampBytes"] for p in parts.values()) == 149510433 and
          all(run[k] == control[k] for k in ("avd", "variant", "sdk", "build", "abi", "waitSeconds",
                                           "component", "settleSeconds", "baselineExitRecords"))
          and run["startOk"] is True and len(run["samples"]) == 3
          and all(s["waitAfterStartSeconds"] == t and type(s["elapsedMs"]) is int
                  and 1000*t <= s["elapsedMs"] < 1000*(t+1) and s["running"] is True and s["foreground"] is True
                  for s, t in zip(run["samples"], (3, 7, 15))), "Preserved Zalo trial mismatch")
    check(run["status"] == "FAIL" and len(run["exits"]) == 16
          and all(e["name"] == "EXIT_SELF" and e["reason"] == 1 and e["status"] == 0 for e in run["exits"])
          and run["filteredRuntimeCategories"] == {"system_exit_call": 18}
          and run["filteredExceptionTypes"] == [], "Preserved Zalo exit mismatch")


def verify_preserved_pair(root, spec):
    pair = parse(root, "engineering/zalo-api35-preserved.json")
    preserved = parse(root, "engineering/zalo-api34-preserved.json")["run"]["installed"]
    reverse = parse(root, "engineering/zalo-api35-reverse.json")
    expected = {"preserved": preserved, "stock": sorted(spec["parts"].values())}
    check(pair["order"] == list(expected) and pair["runs"].keys() == expected.keys()
          and pair["installMode"] == reverse["installMode"], "Zalo preserved pair order")
    for mode, hashes in expected.items():
        run = pair["runs"][mode]
        stock = mode == "stock"
        check(run["variant"] == mode and run["installed"] == hashes and run["build"] == reverse["build"]
              and run["sdk"] == 35 and run["avd"] == "kazexor-zalo-api35-pair"
              and run["baselineExitRecords"] == 0 and run["settleSeconds"] == 30 and run["startOk"] is True,
              f"Zalo preserved pair inputs: {mode}")
        check(len(run["samples"]) == 3 and run["waitSeconds"] == [3, 7, 15]
              and all(s["waitAfterStartSeconds"] == t and type(s["elapsedMs"]) is int
                      and 1000*t <= s["elapsedMs"] < 1000*(t+1)
                      and s["foreground"] is stock and s["running"] is stock
                      for s, t in zip(run["samples"], run["waitSeconds"])),
              f"Zalo preserved pair samples: {mode}")
        exits = run["exits"]
        check(run["status"] == ("PASS" if stock else "FAIL") and run["filteredExceptionTypes"] == []
              and run["filteredRuntimeCategories"] == ({} if stock else {"system_exit_call": 1})
              and (exits == [] if stock else len(exits) == 1 and exits[0]["name"] == "EXIT_SELF"
                   and exits[0]["reason"] == 1 and exits[0]["status"] == 0),
              f"Zalo preserved pair exits: {mode}")


def verify_portfolio_notes(root, tasks, specs):
    folder = root / "engineering/portfolio"
    sources = [line.split("|") for line in read(root, "engineering/portfolio/public-sources.md").splitlines()
               if line.startswith("| APP-")]
    check(len(sources) == len(tasks), "Incomplete portfolio sources")
    notes = {path.stem for path in folder.glob("APP-*.md")}
    check(notes == {task["task"] for task in tasks if task["scope"] == "excluded"},
          "Missing or unexpected application review")
    for task, row, spec in zip(tasks, sources, specs, strict=True):
        name, package = task["task"], task["package"]
        check(len(row) == 5 and row[1].strip() == name and row[2].strip() == f"`{package}`"
              and re.fullmatch(r"\[[^\]]+\]\(https://[^\s)]+\)", row[3].strip()),
              f"Incorrect public source: {name}")
        if name in notes:
            note = read(root, f"engineering/portfolio/{name}.md")
            check(note.startswith(f"# {name} ") and re.search(rf"(?<![\w.]){re.escape(package)}(?![\w.])", note)
                  and task["owner"] in note and task["status"] in note
                  and f"]({name}.md)" in spec[4], f"Application review mismatch: {name}")
    for path in folder.glob("*.md"):
        for target in re.findall(r"\]\(([^)\s]+)\)", path.read_text(encoding="utf8")):
            check_docs.check_link(root, path.relative_to(root).as_posix(), target)


def verify_portfolio(root, catalog, release):
    tasks = parse(root, "engineering/portfolio/inventory.json")
    history = [json.loads(line) for line in read(root, "engineering/v2/history/tags.jsonl").splitlines()]
    specs = [line.split("|") for line in read(root, "engineering/portfolio/README.md").splitlines()
             if line.startswith("| APP-")]
    packages = {name for row in history for name in row["catalogPackages"]}
    check(len(packages) == len(tasks) == len(specs) and {t["package"] for t in tasks} == packages,
          "Portfolio coverage mismatch")
    check(all(len({t[key] for t in tasks}) == len(tasks)
              for key in ("owner", "task", "branch", "worktree")) and
          len({s[2].strip() for s in specs}) == len(tasks) and
          all(len(s) == 6 and all(v.strip() for v in s[1:5]) and s[1].split()[0] == t["task"]
              for s, t in zip(specs, tasks)), "Missing or duplicate portfolio assignment")
    selected = {pkg["packageName"] for patch in catalog["patches"] for pkg in patch["compatiblePackages"]}
    check(selected == {t["package"] for t in tasks if t["scope"] == "experimental"},
          "Catalog includes an excluded or missing application")
    for task in tasks:
        name = task["package"]
        hits = [r for r in history if name in r["catalogPackages"]]
        published = sorted((r for r in hits if r["release"]), key=lambda r: r["release"]["published"])
        check(published and (len(hits), len(published), published[0]["tag"], published[-1]["tag"]) ==
              (task["tags"], task["publishedCatalogs"], task["firstPublishedTag"], task["lastPublishedTag"]),
              f"Incorrect historical coverage: {name}")
        if name not in selected:
            check(task["scope"] == "excluded" and task["status"] == "BLOCKED",
                  f"Invalid exclusion: {name}")
        elif release:
            check(task["status"] == "PASS", f"Application review pending: {name}")

    verify_portfolio_notes(root, tasks, specs)
    verify_portfolio_apks.verify(root)


DEVICE_CASES = {
    "locket": {"authentication", "navigation", "camera", "photoSync", "widgetResize",
               "widgetRefresh", "notifications", "stability", "rollback"},
    "zalo": {"stockLaunch", "controlLaunch", "patchedLaunch", "textShare", "imageShare",
             "videoShare", "ordinaryShare", "rollback"},
}


def verify_device_measurements(app, samples):
    """Đối chiếu hai phiên cùng thời lượng, không suy ra hiệu năng chỉ từ nhãn PASS."""
    variants = {"stock", "patched"}
    positive = {"durationMs", "coldStartMs", "pssKiB"}
    counters = {"rxBytes", "txBytes", "batteryStartPct", "batteryEndPct", "crashes", "anrs"}
    check(isinstance(samples, dict) and set(samples) == variants, f"Missing paired measurements: {app}")
    for variant in sorted(variants):
        sample = samples[variant]
        label = f"{app}/{variant}"
        check(isinstance(sample, dict) and set(sample) == positive | counters and
              all(type(value) is int and value >= 0 for value in sample.values()) and
              all(sample[key] > 0 for key in positive), f"Invalid device measurements: {label}")
        check(sample["coldStartMs"] < sample["durationMs"] and
              sample["batteryEndPct"] <= sample["batteryStartPct"] <= 100,
              f"Inconsistent device measurements: {label}")
        check(sample["crashes"] == sample["anrs"] == 0, f"Unstable device trial: {label}")
    check(samples["stock"]["durationMs"] == samples["patched"]["durationMs"],
          f"Unequal observation windows: {app}")


def verify_device_record(root, pins, runtime, validation):
    """Chỉ chấp nhận kết quả trên đúng bộ thử và điện thoại không có quyền root."""
    path = "engineering/device-acceptance.json"
    check(path in pins and (root / path).is_file() and source_hash(root / path) == pins[path],
          "Missing or changed device evidence")
    report = parse(root, path)
    stock = parse(root, "docs/compatibility/stock.json")
    min_api = max(spec["minSdk"] for spec in stock.values())
    fields = ("model", "build", "launcher", "testedUtc")
    check(all(isinstance(report.get(key), str) and report[key].strip() and
              report[key].isprintable() for key in fields), "Missing device metadata")
    stamp = report["testedUtc"]
    check(re.fullmatch(r"\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}Z", stamp), "Invalid device timestamp")
    datetime.fromisoformat(stamp)
    check(report.get("bundle") == validation["bundle"] and
          report.get("testCertificateSHA256") == runtime["testCertificateSHA256"] and
          report.get("physical") is True and report.get("rooted") is False and
          report.get("abi") == "arm64-v8a" and type(report.get("api")) is int and
          report["api"] >= min_api and set(report.get("apps", {})) == set(DEVICE_CASES),
          "Wrong device or candidate")
    comparison = parse(root, "engineering/apk-comparison.json")
    for app, cases in DEVICE_CASES.items():
        row = report["apps"][app]
        check(row.get("stock") == validation["apps"][app]["stock"] and
              row.get("stockParts") == stock[app]["parts"] and
              row.get("control") == comparison[app]["control"]["signed"] and
              row.get("patched") == runtime[app]["signed"], f"Device APK mismatch: {app}")
        check(row.get("checks") == dict.fromkeys(cases, "PASS"), f"Incomplete device checks: {app}")
        verify_device_measurements(app, row.get("measurements"))
        note = f"engineering/reviews/{app}-device.md"
        check(note in pins and (root / note).is_file() and source_hash(root / note) == pins[note],
              f"Missing device observations: {app}")
        text = read(root, note)
        check(all(value in text for value in (row["patched"], *(report[key] for key in fields))),
              f"Device note does not identify trial: {app}")
        observations = re.findall(r"^- ([a-zA-Z]+) — (.+)$", text, re.M)
        check(collections.Counter(case for case, _ in observations) == collections.Counter(sorted(cases))
              and all(detail.strip() and detail.strip() not in {"PASS", "FAIL", "BLOCKED", "NOT_RUN",
                      "UNVERIFIED", "MANUAL_TEST_REQUIRED", "NOT_APPLICABLE"} for _, detail in observations),
              f"Missing per-case device observations: {app}")


def audit(root=ROOT, release=False, verbose=False):
    reg = parse(root, "docs/provenance-registry.json")
    catalog = parse(root, "patches-list.json")
    baseline = parse(root, "docs/compatibility/stock.json")
    validation = parse(root, "engineering/validation.json")
    runtime = parse(root, "engineering/runtime.json")
    version = catalog["version"]
    check(len({p["name"] for p in catalog["patches"]}) == len(catalog["patches"]), "Duplicate patch")
    # Làm việc với định dạng mà trình phát hành thực sự ghi. Không cho phép khóa ẩn hoặc nối dòng.
    properties = [line for line in read(root, "gradle.properties").splitlines()
                  if line.strip() and not line.lstrip().startswith(("#", "!"))]
    versions = [line for line in properties if re.match(r"^\s*version(?:[\s:=]|$)", line)]
    check(version == reg["version"] and re.fullmatch(r"\d+\.\d+\.\d+(?:-dev\.\d+)?", version) and
          all("\\" not in line.partition("=")[0] and not line.endswith("\\") for line in properties) and
          len(versions) == 1 and re.fullmatch(r"version[ \t]*=[ \t]*" + re.escape(version), versions[0]),
          "Version mismatch")
    files = {p.relative_to(root).as_posix() for p in root.rglob("*")
             if p.is_file() and not OMIT.intersection(p.relative_to(root).parts)}
    for path in files:
        check(Path(path).name.casefold() not in {"iso_639_3.txt", "iso-639-3.tab", "global-language-registry.json"},
              f"Restricted legacy language data: {path}")
        file = root / path
        if file.stat().st_size >= 150_000 and file.suffix.lower() in {".txt", ".json", ".tsv", ".tab", ".csv", ""}:
            data = file.read_bytes().replace(b"\r\n", b"\n")
            check(not data.startswith(b"Id\tPart2b\tPart2t\tPart1\tScope\tLanguage_Type\tRef_Name\tComment")
                  and data.count(b'"iso639_3"') < 7900, f"Restricted legacy language data: {path}")
    sources = {p for p in files if (Path(p).suffix.lower() in CODE and not p.startswith(("engineering/v2/", "engineering/archive/"))) or
               p in ("gradlew", "gradlew.bat") or p.startswith("patches/src/main/")}
    records = {item["path"]: item for item in reg["files"]}
    check(len(records) == len(reg["files"]) and sources <= records.keys(), f"Unclassified: {sources - records.keys()}")
    for path, item in records.items():
        check(path in files and not (root / path).is_symlink(), f"Missing or linked file: {path}")
        check(item["license"] in LICENSES and item["origin"] in ORIGINS, f"License/origin: {path}")
        check(all(item.get(key) for key in ("author", "component", "research", "history", "verification",
                                            "tests", "dependencies")),
              f"Incomplete provenance: {path}")
        check(source_hash(root / path) == item["sha256"], f"Review changed source: {path}")
        if item["origin"] == "UPSTREAM_DERIVED" and path != ".releaserc":
            check(item["sourceCommit"] in read(root, path) and MODIFIED in read(root, path), f"Attribution: {path}")
        if item["origin"] == "VERBATIM_UPSTREAM":
            check(item["sha256"] == item["upstreamSha256"], f"Upstream mismatch: {path}")
    check(REQUIRED_EVIDENCE <= reg["pinned"].keys(), "Missing protected evidence")
    verify_origins(root, records, reg["pinned"])
    count, artifacts = dependency_evidence.verify(root)
    if verbose:
        print(f"Gradle: {count} components, {artifacts} pinned files")
    for name, sha in reg["pinned"].items():
        check(source_hash(root / name) == sha, f"Protected notice or evidence changed: {name}")
    for path in files:
        # engineering/v2 and engineering/archive are historical audit archives, not active product sources or documentation.
        if path.startswith(("engineering/v2/", "engineering/archive/")):
            continue
        if Path(path).name not in ("NOTICE", "LICENSE") and not path.endswith(
                (".md", ".kt", ".java", ".kts", ".json", ".yml", ".yaml", ".svg", ".txt", ".xml", ".toml")):
            continue
        doc = read(root, path)
        check_claims(doc, path)
        if path.endswith(".json"):
            check_claims(json.dumps(json.loads(doc), ensure_ascii=False), path)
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
    verify_split_observation(root, baseline["zalo"], runtime)
    verify_reverse_pair(root, baseline["zalo"], runtime)
    verify_zalo_case(root, runtime, validation)
    verify_android14(root, runtime, baseline["zalo"])
    verify_preserved_control(root, baseline["zalo"], runtime)
    verify_preserved_pair(root, baseline["zalo"])
    if verify_android14(root, runtime, baseline["zalo"], timed=True) != "PASS":
        blocked.append("zalo.api34=FAIL")
    if verify_android35_control(root, runtime, baseline["zalo"]) != "PASS":
        blocked.append("zalo.api35_control=FAIL")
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
              ref["tests"] == records[ref["path"]]["tests"][:len(ref["tests"])], f"Patch evidence mismatch: {app}")
        check(result["stock"] == spec["parts"]["base.apk"] and result["dexUnchanged"] > 0 and
              result["resources"] == result["validate"] == "PASS", f"Missing APK validation: {app}")
        check(set(ref["tests"]) <= passed and len(set(ref["tests"])) >= 2, f"Missing test results: {app}")
        code = read(root, ref["path"])
        if app == "zalo":
            guard = 'requireDistinctIds(resourceIds.getOrNull(ResourceType.ID, "ADD"), resourceIds.getOrNull(ResourceType.ID, "add"))'
            check(guard in code and code.index(guard) < code.index("removeConversationTarget(it.documentElement)")
                  and "rejectsFoldedOrMissingResourceNames" in ref["tests"], "Missing Zalo resource guard")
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
        verify_bundle_contents(archive)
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
            packaged_notice = archive.read("META-INF/kazexor/" + name)
            source_notice = (root / name).read_bytes()
            # Git may check text files out with CRLF on Windows even when the
            # committed and packaged notice uses LF. Compare canonical text
            # bytes so the release gate checks content rather than checkout
            # newline conversion.
            check(packaged_notice.replace(b"\r\n", b"\n") ==
                  source_notice.replace(b"\r\n", b"\n"), f"Missing {name}")
    actual = digest(bundle.read_bytes())
    if actual != validation["bundle"] and verbose:
        with zipfile.ZipFile(bundle) as archive:
            for entry in archive.infolist():
                print(entry.filename, entry.date_time, digest(archive.read(entry)))
    check(actual == validation["bundle"], f"Untested binary: {actual} expected {validation['bundle']}")
    if verbose:
        print(f"Validated MPP SHA-256: {actual}")
    verify_locket_login(root, baseline["locket"], runtime, validation)
    authentication = verify_phone_authentication(root, baseline["locket"], runtime, validation)
    if authentication != "PASS":
        blocked.append(f"locket.authentication={authentication}")
        if not release:
            check(runtime["locket"]["feature"] == "BLOCKED", "Locket acceptance contradicts authentication")
    if not release:
        verify_portfolio(root, catalog, release=False)
    else:
        check(not blocked, "Runtime blocked: " + ", ".join(blocked))
        for step in ("battery", "network", "longRunAnr"):
            check(runtime[step] == "PASS", f"Missing runtime measurement: {step}")
        check(runtime["release"] == runtime["device"] == "PASS", "Device acceptance unavailable")
        verify_device_record(root, reg["pinned"], runtime, validation)
        verify_portfolio(root, catalog, release=True)
        check(all(item["origin"] != "UNVERIFIED" for item in records.values()), "Origin review pending")
        check(all(item["verification"] == "PASS" for item in records.values()), "Verification pending")
    check_docs.verify(root, check_docs.markdown_paths(root))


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
