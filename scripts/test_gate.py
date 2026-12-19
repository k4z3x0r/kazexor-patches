import json
import shutil
import tempfile
import unittest
import zipfile
from test_zalo_exit import ZaloExitTest
from verify_portfolio_apks import extract_statement, parse_lineage, parse_signers, REPORT, RELATION, PUBLISHERS
from validate_stock import check_scope, verify_locket_identity
from check_docs import resolve
from measure_locket import crash_count, exit_snapshot, network_totals
from compare_apks import compare_tables, resource_names
from observe_zalo_isolated import filtered_crash_diagnostics
from pathlib import Path
from provenance_attribution_gate import ROOT, audit, source_hash, verify_device_record, DEVICE_CASES


class MergeTableTest(unittest.TestCase):
    base = """Binary APK
Package name=example id=01
  type style id=01 entryCount=1
    resource 0x01010001 style/Title
      () (style) size=1
        0x01020001=@0x01030001
  type attr id=02 entryCount=1
    resource 0x01020001 attr/icon
      () (attr)
  type string id=04 entryCount=1
    resource 0x01040001 string/label
      () "first
      second"
"""
    split = """    resource 0x01030001 drawable/image
      (hdpi) (file) res/icon.png
"""
    delivery = """    resource 0x01050001 xml/splits0
      () (file) res/xml/splits0.xml
"""
    merged = base.replace("0x01020001=@0x01030001", "icon(0x01020001)=@drawable/image") + split

    def test_split_references_and_multiline_values(self):
        result = compare_tables([self.base + self.delivery, self.split], self.merged)
        self.assertEqual(result["normalizedStyles"], 1)
        self.assertEqual(result["mergedConfigurations"], 4)
        self.assertEqual(result["stockNames"], 5)

    def test_reject_drift_and_ambiguous_input(self):
        for old, new in (("second", "different"), ("@drawable/image", "@drawable/other"),
                         ("icon(0x01020001)", "icon(0x01020002)"), ("hdpi", "mdpi"),
                         ("res/icon.png", "res/changed.png"), ("string/label", "string/title")):
            with self.subTest(old=old), self.assertRaises(ValueError):
                compare_tables([self.base + self.delivery, self.split], self.merged.replace(old, new))
        for extra in (self.split, self.split.replace("drawable/image", "drawable/other"),
                      self.split.replace("0x01030001", "0x01030002")):
            with self.subTest(extra=extra), self.assertRaises(ValueError):
                compare_tables([self.base + self.delivery, self.split, extra], self.merged)



class LocketExitTest(unittest.TestCase):
    header = "ACTIVITY MANAGER PROCESS EXIT INFO (dumpsys activity exit-info)\n"
    record = ("  ApplicationExitInfo #0:\n"
              "    timestamp=2026-12-19 10:10:00.125 pid=123 realUid=10010\n"
              "    process=com.locket.Locket reason=4 (APP CRASH(EXCEPTION)) subreason=0 (UNKNOWN) status=0\n"
              "    description=private-value reason=6 (ANR)\n")

    def test_numeric_reasons_and_secondary_process(self):
        self.assertEqual(exit_snapshot(self.header), ())
        for code, expected in [(4, 1), (5, 1), (6, 1), (10, 0), (1, 0)]:
            with self.subTest(code=code):
                raw = self.record.replace("reason=4", f"reason={code}").replace("Locket reason", "Locket:worker reason")
                snapshot = exit_snapshot(self.header + raw)
                self.assertEqual(crash_count(snapshot), expected)
                self.assertNotIn("private-value", repr(snapshot))

    def test_replacement_with_same_reason_changes_snapshot(self):
        first = exit_snapshot(self.header + self.record)
        for before, after in [("pid=123", "pid=124"), ("00.125", "00.126")]:
            self.assertNotEqual(first, exit_snapshot(self.header + self.record.replace(before, after)))
        other = self.record.replace("pid=123", "pid=999")
        pair = exit_snapshot(self.header + self.record + other)
        self.assertEqual(pair, exit_snapshot(self.header + other + self.record))
        self.assertEqual(crash_count(pair), 2)

    def test_malformed_or_unrelated_records_fail_closed(self):
        for part in ("pid=123", "timestamp=", "ApplicationExitInfo #0:", "reason=4", "com.locket.Locket"):
            with self.subTest(part=part), self.assertRaises(RuntimeError):
                exit_snapshot(self.header + self.record.replace(part, "invalid"))
        with self.assertRaises(RuntimeError):
            exit_snapshot(self.record)


class SigningLineageTest(unittest.TestCase):
    verification = "".join(f"Verified using {v} scheme (APK Signature Scheme {v}): true\n"
                           for v in ("v3", "v3.1"))
    certs = ["a" * 64, "b" * 64, "c" * 64]
    signers = [["new", certs[-1]], ["old", certs[0]]]

    @staticmethod
    def listing(certs):
        return "".join(f"Signer #{i} in lineage certificate SHA-256 digest: {cert}\n"
                       for i, cert in enumerate(certs, 1))

    def test_intermediate_retained(self):
        listing = self.listing(self.certs).replace("\n", "\r\n")
        self.assertEqual(parse_lineage(self.verification, listing, self.signers), self.certs)

    def test_both_schemes_required(self):
        for line in self.verification.splitlines():
            with self.subTest(line=line), self.assertRaisesRegex(ValueError, "Missing verified"):
                parse_lineage(self.verification.replace(line, line.replace("true", "false")),
                              self.listing(self.certs), self.signers)

    def test_invalid_or_unrelated_chain(self):
        for listing in ("", self.listing(self.certs[::-1]), self.listing(self.certs[1:]),
                        self.listing(self.certs[:1] + self.certs), self.listing(self.certs).replace("#2", "#9"),
                        self.listing(self.certs).replace("Signer #1 in lineage", "Source Stamp Signer")):
            with self.subTest(listing=listing), self.assertRaises(ValueError):
                parse_lineage(self.verification, listing, self.signers)


class PublisherLinkTest(unittest.TestCase):
    def test_exact_package_relation_and_namespace(self):
        cert = ":".join(["AB"] * 32)
        target = dict(namespace="android_app", package_name="example.app", sha256_cert_fingerprints=[cert])
        valid = dict(target=target, relation=[RELATION])
        noise = [dict(valid, target=dict(target, package_name="example.app.beta")),
                 dict(valid, target=dict(target, namespace="web")),
                 dict(valid, relation=[RELATION + "_other"]), dict(valid, relation=RELATION)]
        with self.assertRaisesRegex(ValueError, "Missing publisher"):
            extract_statement(json.dumps(noise).encode(), "example.app")
        result = extract_statement(json.dumps(noise + [valid, valid]).encode(), "example.app")
        self.assertEqual(result["declared"], ["ab" * 32])

    def test_invalid_fingerprints_do_not_count(self):
        for values in ([], ["ab" * 32], ["00:01"], ["GG:" * 31 + "AA"], [False]):
            target = dict(namespace="android_app", package_name="example.app", sha256_cert_fingerprints=values)
            with self.subTest(values=values), self.assertRaisesRegex(ValueError, "Invalid publisher"):
                extract_statement(json.dumps([dict(target=target, relation=[RELATION])]).encode(), "example.app")


class GateTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name) / "v2"
        shutil.copytree(ROOT, self.root, ignore=shutil.ignore_patterns(
            ".git", ".gradle", ".kotlin", "build", "__pycache__", "node_modules"))
        for folder in ("patches/build/libs", "patches/build/test-results/test"):
            shutil.copytree(ROOT / folder, self.root / folder)
        audit(self.root)

    def change(self, name, edit):
        file = self.root / name
        data = json.loads(file.read_bytes())
        edit(data)
        file.write_text(json.dumps(data), encoding="utf8")

    def test_crash_diagnostics_keep_only_exception_types(self):
        categories, types = filtered_crash_diagnostics(
            "E/AndroidRuntime(9): FATAL EXCEPTION: unrelated\n"
            "E AndroidRuntime: Process: com.other.app, PID: 9\n"
            "E AndroidRuntime: java.lang.IllegalStateException: unrelated\n"
            "E/AndroidRuntime(42): FATAL EXCEPTION: main\n"
            "E AndroidRuntime: Process: com.zing.zalo, PID: 42\n"
            "E/AndroidRuntime(42): java.lang.SecurityException: authToken=private-value\n"
            "E/Zalo(42): signature check failed authToken=private-value\n", {42})
        self.assertEqual(categories, {"fatal_exception": 1, "security_exception": 1,
                                      "signature_or_certificate": 1})
        self.assertEqual(types, ["java.lang.SecurityException"])
        self.assertNotIn("private-value", repr((categories, types)))

    def test_legacy_language_table(self):
        (self.root / "docs/iso_639_3.txt").touch()
        with self.assertRaisesRegex(ValueError, "Restricted legacy language data"):
            audit(self.root)

    def test_renamed_language_table(self):
        (self.root / "docs/new.tsv").write_bytes(
            b"Id\tPart2b\tPart2t\tPart1\tScope\tLanguage_Type\tRef_Name\tComment\n" + b"x" * 150000)
        with self.assertRaisesRegex(ValueError, "Restricted legacy language data"):
            audit(self.root)

    def test_json_attribution_is_required(self):
        path = self.root / "docs/UPSTREAM.md"
        path.write_text(path.read_text(encoding="utf8").replace("# Modified by", "# Removed"), encoding="utf8")
        with self.assertRaisesRegex(ValueError, "Attribution: .releaserc"):
            audit(self.root)

    def test_portfolio_wrong_source_even_when_repinned(self):
        name = "engineering/portfolio/public-sources.md"
        path = self.root / name
        path.write_text(path.read_text(encoding="utf8").replace("`com.brave.browser`", "`com.brave.browser_beta`"),
                        encoding="utf8")
        self.change("docs/provenance-registry.json", lambda reg: reg["pinned"].update({name: source_hash(path)}))
        with self.assertRaisesRegex(ValueError, "Incorrect public source: APP-07"):
            audit(self.root)

    def test_portfolio_review_cannot_disappear(self):
        (self.root / "engineering/portfolio/APP-07.md").unlink()
        with self.assertRaisesRegex(ValueError, "Missing or unexpected application review"):
            audit(self.root)

    def test_portfolio_reviews_cannot_be_swapped(self):
        folder = self.root / "engineering/portfolio"
        shutil.copyfile(folder / "APP-07.md", folder / "APP-08.md")
        with self.assertRaisesRegex(ValueError, "Application review mismatch: APP-08"):
            audit(self.root)

    def test_portfolio_rejects_broken_local_evidence(self):
        with (self.root / "engineering/portfolio/APP-08.md").open("a", encoding="utf8") as note:
            note.write("\n[Chứng cứ](missing.json)\n")
        with self.assertRaisesRegex(ValueError, "Broken link"):
            audit(self.root)

    def test_portfolio_missing_task(self):
        self.update_evidence("engineering/portfolio/inventory.json", lambda rows: rows.pop())
        with self.assertRaisesRegex(ValueError, "Portfolio coverage"):
            audit(self.root)

    def test_portfolio_cannot_restore_retired_app(self):
        self.update_evidence("engineering/portfolio/inventory.json", lambda rows: rows[0].update(scope="experimental"))
        with self.assertRaisesRegex(ValueError, "Catalog includes"):
            audit(self.root)

    def test_portfolio_false_release_count(self):
        self.update_evidence("engineering/portfolio/inventory.json", lambda rows: rows[0].update(publishedCatalogs=0))
        with self.assertRaisesRegex(ValueError, "Incorrect historical"):
            audit(self.root)

    def test_source_stamp_is_not_an_apk_signer(self):
        stamp = "Source Stamp Signer certificate SHA-256 digest: " + "a" * 64
        signer = "Signer #1 certificate SHA-256 digest: " + "b" * 64
        self.assertEqual(parse_signers(stamp + "\r\n" + signer + "\r\n"), [["#1", "b" * 64]])
        for text in (stamp, signer + "\n" + signer, signer + "\nSigner #2 certificate SHA-256 digest: bad"):
            with self.assertRaisesRegex(ValueError, "Unrecognized APK signers"):
                parse_signers(text)

    def test_cannot_promote_unlisted_second_certificate(self):
        def promote(rows):
            item = next(r for r in rows if r["task"] == "APP-18")
            item["publisherEvidence"]["matchingDigests"] = item["verifiedSignerDigests"]
            item["publisherBaseline"] = "PASS"
        self.update_evidence("engineering/portfolio/local-inputs.json", promote)
        with self.assertRaisesRegex(ValueError, "Publisher source mismatch"):
            audit(self.root)

    def test_shared_domain_cannot_use_two_different_responses(self):
        self.update_evidence(PUBLISHERS, lambda rows: rows["APP-16"].update(responseSha256="0" * 64))
        with self.assertRaisesRegex(ValueError, "Publisher statement mismatch"):
            audit(self.root)

    def test_publisher_statement_cannot_be_reassigned(self):
        self.update_evidence(PUBLISHERS, lambda rows: rows["APP-15"].update(package="com.facebook.lite"))
        with self.assertRaisesRegex(ValueError, "Publisher statement mismatch"):
            audit(self.root)

    def test_portfolio_cannot_promote_partial_publisher_match(self):
        path = "engineering/portfolio/local-inputs.json"
        self.update_evidence(path, lambda rows:
            next(r for r in rows if r["task"] == "APP-18").update(publisherBaseline="PASS"))
        with self.assertRaisesRegex(ValueError, "Unsupported publisher status"):
            audit(self.root)

    def test_portfolio_rejects_mismatched_split(self):
        self.update_evidence(REPORT, lambda rows: rows[0]["parts"]["split_config.xxhdpi.apk"].update(
            split="config.vi"))
        with self.assertRaisesRegex(ValueError, "Split identity mismatch"):
            audit(self.root)

    def test_missing_split_lineage(self):
        self.update_evidence(REPORT, lambda rows:
                             next(r for r in rows if r["task"] == "APP-19")["lineages"].pop("base.apk"))
        with self.assertRaisesRegex(ValueError, "Missing split signing"):
            audit(self.root)

    def test_divergent_intermediate_certificate(self):
        def change_chain(rows):
            chains = next(r for r in rows if r["task"] == "APP-34")["lineages"]
            chains["base.apk"].pop(1)
        self.update_evidence(REPORT, change_chain)
        with self.assertRaisesRegex(ValueError, "Split signing lineage mismatch"):
            audit(self.root)

    def test_single_signer_cannot_claim_rotation(self):
        self.update_evidence(REPORT, lambda rows: rows[0].update(lineages={}))
        with self.assertRaisesRegex(ValueError, "Unexpected signing lineage"):
            audit(self.root)

    def test_portfolio_rejects_swapped_api_signers(self):
        def swap(rows):
            for part in next(r for r in rows if r["task"] == "APP-15")["parts"].values():
                first, second = part["signers"]
                first[1], second[1] = second[1], first[1]
        self.update_evidence(REPORT, swap)
        with self.assertRaisesRegex(ValueError, "Signer mismatch"):
            audit(self.root)

    def test_portfolio_requires_all_stock_samples(self):
        self.update_evidence("engineering/portfolio/APP-43-stock-api35.json",
                             lambda data: data["samples"].pop())
        with self.assertRaisesRegex(ValueError, "Stock launch samples"):
            audit(self.root)

    def test_reddit_preserves_failed_first_launch(self):
        self.update_evidence("engineering/portfolio/APP-40-stock-api35.json",
                             lambda data: data.update(firstLaunchCommandAccepted=True))
        with self.assertRaisesRegex(ValueError, "Reddit first attempt"):
            audit(self.root)

    def test_duolingo_welcome_is_not_lesson_acceptance(self):
        self.update_evidence("engineering/portfolio/APP-14-stock-api35.json",
                             lambda data: data.update(learningPath="PASS"))
        with self.assertRaisesRegex(ValueError, "Duolingo welcome"):
            audit(self.root)

    def test_stock_launch_rejects_conflicting_observations(self):
        for task, changes, error in (
            (40, {"exitCount": 0, "exitRecords": 4}, "Stock launch exits"),
            (40, {"status": "FAIL"}, "Reddit first attempt"),
            (40, {"absentBefore": False}, "Reddit first attempt"),
            (14, {"visibleKnownLabels": [], "appNodeCount": 0}, "Duolingo welcome"),
            (43, {"source": "bogus"}, "Stock launch identity"),
            (43, {"abi": "wrong"}, "Stock launch identity"),
            (43, {"exitCount": False}, "Stock launch exits"),
        ):
            with self.subTest(task=task, changes=changes):
                path = f"engineering/portfolio/APP-{task}-stock-api35.json"
                self.update_evidence(path, lambda data: data.update(changes))
                with self.assertRaisesRegex(ValueError, error):
                    audit(self.root)
                shutil.copyfile(ROOT / path, self.root / path)
                shutil.copyfile(ROOT / "docs/provenance-registry.json", self.root / "docs/provenance-registry.json")

    def test_unregistered_executables(self):
        for ext in ("js", "ts", "ps1", "sh", "dex", "aar", "cmd", "JS"):
            file = self.root / f"extra.{ext}"
            with self.subTest(ext=ext), self.assertRaisesRegex(ValueError, "Unclassified"):
                file.touch()
                audit(self.root)
            file.unlink()

    def test_device_evidence_bound_to_candidate_and_observations(self):
        def load(path):
            return json.loads((self.root / path).read_bytes())
        runtime = load("engineering/runtime.json")
        validation = load("engineering/validation.json")
        comparison = load("engineering/apk-comparison.json")
        pins = {}
        stock = load("docs/compatibility/stock.json")
        report = dict(bundle=validation["bundle"], physical=True, rooted=False, abi="arm64-v8a",
                      model="Synthetic phone", build="synthetic/build", launcher="test.launcher",
                      testedUtc="2026-12-19T00:00:00Z",
                      api=35, testCertificateSHA256=runtime["testCertificateSHA256"], apps={})
        def verify():
            path = "engineering/device-acceptance.json"
            (self.root / path).write_text(json.dumps(report))
            pins[path] = source_hash(self.root / path)
            verify_device_record(self.root, pins, runtime, validation)
        with self.assertRaisesRegex(ValueError, "Missing or changed"):
            verify_device_record(self.root, pins, runtime, validation)
        for app, cases in DEVICE_CASES.items():
            signed = runtime[app]["signed"]
            report["apps"][app] = dict(stock=validation["apps"][app]["stock"], patched=signed,
                                       stockParts=stock[app]["parts"].copy(),
                                       control=comparison[app]["control"]["signed"],
                                       checks=dict.fromkeys(cases, "PASS"))
            report["apps"][app]["measurements"] = {
                variant: dict(durationMs=3600000, coldStartMs=1500, pssKiB=80000,
                              rxBytes=2048, txBytes=0, batteryStartPct=100, batteryEndPct=98,
                              crashes=0, anrs=0)
                for variant in ("stock", "patched")
            }
            note = f"engineering/reviews/{app}-device.md"
            header = "\n".join(report[key] for key in ("model", "build", "launcher", "testedUtc"))
            details = "".join(f"\n- {case} — Synthetic observation of {case}" for case in sorted(cases))
            (self.root / note).write_text(header + "\n" + signed + details, encoding="utf8")
            pins[note] = source_hash(self.root / note)
        verify()
        for app in DEVICE_CASES:
            row = report["apps"][app]
            samples = row.pop("measurements")
            with self.subTest(app=app), self.assertRaisesRegex(ValueError, "Missing paired"):
                verify()
            row["measurements"] = samples
            for variant in ("stock", "patched"):
                sample = samples.pop(variant)
                with self.subTest(app=app, variant=variant), self.assertRaisesRegex(ValueError, "Missing paired"):
                    verify()
                samples[variant] = sample
                for key in list(sample):
                    value = sample.pop(key)
                    with self.subTest(missing=key), self.assertRaisesRegex(ValueError, "Invalid device"):
                        verify()
                    sample[key] = value
                for key, wrong, error in (
                    ("rxBytes", True, "Invalid"), ("txBytes", -1, "Invalid"),
                    ("pssKiB", 0, "Invalid"), ("coldStartMs", 0.5, "Invalid"),
                    ("durationMs", 1500, "Inconsistent"), ("durationMs", 3599999, "Unequal"),
                    ("batteryStartPct", 101, "Inconsistent"), ("batteryStartPct", 97, "Inconsistent"),
                    ("crashes", 1, "Unstable"), ("anrs", 1, "Unstable"),
                ):
                    previous, sample[key] = sample[key], wrong
                    with self.subTest(app=app, variant=variant, key=key), self.assertRaisesRegex(ValueError, error):
                        verify()
                    sample[key] = previous
        verify()
        note = "engineering/reviews/locket-device.md"
        original = (self.root / note).read_text(encoding="utf8")
        for changed, error in (
            (runtime["locket"]["signed"], "identify trial"),
            (original.replace("test.launcher", "other.launcher"), "identify trial"),
            (original.replace("Synthetic observation of camera", "PASS"), "per-case"),
            (original.replace("- camera —", "- navigation —"), "per-case"),
            (original + "\n- camera — duplicate", "per-case"),
        ):
            (self.root / note).write_text(changed, encoding="utf8")
            pins[note] = source_hash(self.root / note)
            with self.subTest(error=error), self.assertRaisesRegex(ValueError, error):
                verify()
        (self.root / note).write_text(original, encoding="utf8")
        pins[note] = source_hash(self.root / note)
        report["apps"]["locket"]["stockParts"].pop("base.apk")
        with self.assertRaisesRegex(ValueError, "APK mismatch"):
            verify()
        report["apps"]["locket"]["stockParts"] = stock["locket"]["parts"]
        for key, wrong in (("model", ""), ("launcher", None), ("build", " "), ("testedUtc", "invalid")):
            previous, report[key] = report[key], wrong
            with self.subTest(key=key), self.assertRaises(ValueError):
                verify()
            report[key] = previous
        for key, wrong in (("rooted", True), ("physical", False), ("bundle", "0" * 64),
                           ("testCertificateSHA256", "0" * 64), ("api", True), ("api", 31)):
            previous, report[key] = report[key], wrong
            with self.subTest(key=key), self.assertRaisesRegex(ValueError, "Wrong device"):
                verify()
            report[key] = previous
        locket = report["apps"]["locket"]
        for case in ("authentication", "navigation", "camera", "photoSync", "widgetResize",
                     "widgetRefresh", "notifications", "stability", "rollback"):
            del locket["checks"][case]
            with self.subTest(case=case), self.assertRaisesRegex(ValueError, "Incomplete device"):
                verify()
            locket["checks"][case] = "PASS"
        locket["patched"] = locket["control"]
        with self.assertRaisesRegex(ValueError, "APK mismatch"):
            verify()
        locket["patched"] = runtime["locket"]["signed"]
        pins.pop("engineering/reviews/zalo-device.md")
        with self.assertRaisesRegex(ValueError, "Missing device observations"):
            verify()

    def test_unknown_source(self):
        (self.root / "patches/src/main/Surprise.java").write_text("class Surprise {}")
        with self.assertRaisesRegex(ValueError, "Unclassified"):
            audit(self.root)

    def test_notice(self):
        (self.root / "NOTICE").write_text("Removed")
        with self.assertRaisesRegex(ValueError, "Protected"):
            audit(self.root)

    def test_packaged_notices_match_across_checkout_line_endings(self):
        license_file = self.root / "LICENSE"
        license_file.write_bytes(
            license_file.read_bytes().replace(b"\r\n", b"\n").replace(b"\n", b"\r\n"))
        audit(self.root)

    def test_replaced_terms_and_registry_together(self):
        file = self.root / "NOTICE"
        file.write_bytes(file.read_bytes() + b"\nAdditional project restriction\n")
        self.change("docs/provenance-registry.json", lambda reg:
                    reg["pinned"].update(NOTICE=source_hash(file)))
        with self.assertRaisesRegex(ValueError, "Protected license baseline"):
            audit(self.root)

    def test_template_disguised_as_new(self):
        self.change("docs/provenance-registry.json", lambda reg:
                    next(f for f in reg["files"] if f["path"] == "settings.gradle.kts").update(origin="UNVERIFIED"))
        with self.assertRaisesRegex(ValueError, "Template mismatch"):
            audit(self.root)

    def test_patch_mislabeled_as_generated(self):
        self.change("docs/provenance-registry.json", lambda reg:
                    next(f for f in reg["files"] if f["path"].endswith("Widget.kt")).update(origin="GENERATED"))
        with self.assertRaisesRegex(ValueError, "Unsupported origin override"):
            audit(self.root)

    def test_wrong_origin_commit(self):
        self.change("docs/provenance-registry.json", lambda reg:
                    next(f for f in reg["files"] if f["path"] == "scripts/release.mjs").update(sourceCommit="0"*40))
        with self.assertRaisesRegex(ValueError, "Origin commit mismatch"):
            audit(self.root)

    def test_inherited_release_hook(self):
        self.change("docs/provenance-registry.json", lambda reg:
                    next(f for f in reg["files"] if f["path"] == "scripts/release-bundle.mjs").update(
                        research="local"))
        with self.assertRaisesRegex(ValueError, "Template mismatch"):
            audit(self.root)

    def test_reverse_pair_rejects_swapped_install(self):
        self.update_evidence("engineering/zalo-api35-reverse.json", lambda pair:
                             pair["runs"]["control"].update(installedSha256=pair["runs"]["stock"]["installedSha256"]))
        with self.assertRaisesRegex(ValueError, "Reverse pair launch"):
            audit(self.root)

    def test_reverse_pair_rejects_inconsistent_markers(self):
        self.update_evidence("engineering/zalo-api35-reverse.json", lambda pair:
                             pair["runs"]["stock"]["pidScopedMarkers"].update(systemExitZero=1))
        with self.assertRaisesRegex(ValueError, "Reverse pair diagnostic"):
            audit(self.root)

    def test_unreviewed_original(self):
        self.change("docs/provenance-registry.json", lambda reg:
                    next(f for f in reg["files"] if f["path"].endswith("Sharing.kt")).update(origin="VERIFIED_ORIGINAL", review=""))
        with self.assertRaisesRegex(ValueError, "Missing origin review"):
            audit(self.root)

    def test_wrong_wrapper_license(self):
        self.change("docs/provenance-registry.json", lambda reg:
                    next(f for f in reg["files"] if f["path"] == "gradlew").update(license="GPL-3.0-only"))
        with self.assertRaisesRegex(ValueError, "Wrapper provenance"):
            audit(self.root)

    def test_claim_in_unversioned_notice(self):
        (self.root / "docs/NOTICE").write_text("100% original")
        with self.assertRaisesRegex(ValueError, "Unsupported claim"):
            audit(self.root)

    def test_escaped_json_claim(self):
        (self.root / "docs/extra.json").write_text(r'{"note":"cl\u0065an\u200b\u2014room"}')
        with self.assertRaisesRegex(ValueError, "Unsupported claim"):
            audit(self.root)

    def test_packed_extension_without_review(self):
        version = json.loads((self.root / "patches-list.json").read_bytes())["version"]
        with zipfile.ZipFile(self.root / f"patches/build/libs/patches-{version}.mpp", "a") as archive:
            archive.writestr("extensions/unknown.mpe", b"dex\n035\0")
        with self.assertRaisesRegex(ValueError, "Unreviewed MPP entry"):
            audit(self.root)

    def test_claim_in_binary_entry(self):
        version = json.loads((self.root / "patches-list.json").read_bytes())["version"]
        with zipfile.ZipFile(self.root / f"patches/build/libs/patches-{version}.mpp", "a") as archive:
            archive.writestr("unexpected.class", b"\xff\0clean-room\0")
        with self.assertRaisesRegex(ValueError, "Unsupported claim"):
            audit(self.root)

    def test_banner_claim(self):
        banner = self.root / ".github/assets/kazexor-banner-v2.svg"
        banner.write_bytes(banner.read_bytes().replace(b"</svg>", b"<text>100% independent</text></svg>"))
        with self.assertRaisesRegex(ValueError, "Unsupported claim"):
            audit(self.root)

    def test_duplicate(self):
        self.change("patches-list.json", lambda c: c["patches"].append(c["patches"][0]))
        with self.assertRaisesRegex(ValueError, "Duplicate"):
            audit(self.root)

    def test_documented_patch_count(self):
        path = self.root / "README.md"
        path.write_text(path.read_text(encoding="utf8").replace("2 bản vá", "99 bản vá"), encoding="utf8")
        with self.assertRaisesRegex(ValueError, "Catalog documentation"):
            audit(self.root)

    def test_documented_target(self):
        path = self.root / "PATCHES.md"
        path.write_bytes(path.read_bytes().replace(b"26.12.02", b"26.12.99"))
        with self.assertRaisesRegex(ValueError, "Catalog documentation"):
            audit(self.root)

    def test_external_redirect(self):
        pages = {"https://services.gradle.org/file": (301, "https://downloads.gradle.org/file"),
                 "https://downloads.gradle.org/file": (200, None)}
        self.assertEqual(resolve("https://services.gradle.org/file", pages.__getitem__),
                         "https://downloads.gradle.org/file")

    def test_external_not_found(self):
        with self.assertRaisesRegex(ValueError, "HTTP 404"):
            resolve("https://github.com/unknown", lambda url: (404, None))

    def test_external_boundary(self):
        for location in ("http://github.com/", "https://github.com@localhost/", "//127.0.0.1/",
                         "https://github.com.evil.invalid/", "https://github.com:8443/"):
            called = []
            def redirect(url):
                called.append(url)
                return 302, location
            with self.subTest(location=location), self.assertRaisesRegex(ValueError, "Unreviewed"):
                resolve("https://github.com/", redirect)
            self.assertEqual(called, ["https://github.com/"])

    def test_external_cycle(self):
        with self.assertRaisesRegex(ValueError, "Redirect cycle"):
            resolve("https://github.com/page", lambda url: (302, "/page"))

    def test_local_link_destination(self):
        path = self.root / "SUPPORT.md"
        original = path.read_text(encoding="utf8")
        for target in ("PATCHES.md#missing", "#nonexistent", "../outside.md", "missing.md"):
            with self.subTest(target=target), self.assertRaisesRegex(ValueError, "Broken (anchor|link)"):
                path.write_text(original + f"\n[Test]({target})\n", encoding="utf8")
                audit(self.root)

    def test_catalog_source_citation_order(self):
        name = ".github/scripts/generate_patches_readme.py"
        path = self.root / name
        lines = path.read_text(encoding="utf8").splitlines(keepends=True)
        path.write_text("".join([lines[1], lines[0], *lines[2:]]), encoding="utf8")
        self.change("docs/provenance-registry.json", lambda reg:
                    next(f for f in reg["files"] if f["path"] == name).update(sha256=source_hash(path)))
        with self.assertRaisesRegex(ValueError, "Attribution"):
            audit(self.root)

    def test_documented_failure(self):
        path = self.root / "PATCHES.md"
        path.write_text(path.read_text(encoding="utf8").replace("FAIL", "PASS"), encoding="utf8")
        with self.assertRaisesRegex(ValueError, "Catalog documentation"):
            audit(self.root)

    def test_incomplete_catalog_markers(self):
        path = self.root / "README.md"
        for marker in ("<!-- PATCHES_START -->", "<!-- PATCHES_END -->"):
            original = (ROOT / "README.md").read_text(encoding="utf8")
            for altered in (original.replace(marker, ""), original + marker):
                with self.subTest(marker=marker), self.assertRaisesRegex(ValueError, "Catalog documentation"):
                    path.write_text(altered, encoding="utf8")
                    audit(self.root)

    def test_wrong_version(self):
        self.change("patches-list.json", lambda c: c.update(version="9.0.0"))
        with self.assertRaisesRegex(ValueError, "Version mismatch"):
            audit(self.root)

    def test_release_properties_spacing(self):
        file = self.root / "gradle.properties"
        file.write_bytes(file.read_bytes().replace(b"version=", b"version = "))
        audit(self.root)

    def test_duplicate_gradle_version(self):
        file = self.root / "gradle.properties"
        for extra in ("version = 9.0.0", "version:9.0.0", " version 9.0.0"):
            with self.subTest(extra=extra):
                file.write_bytes((ROOT / "gradle.properties").read_bytes() + b"\n" + extra.encode() + b"\n")
                with self.assertRaisesRegex(ValueError, "Version mismatch"):
                    audit(self.root)

    def test_release_version_drift(self):
        file = self.root / "gradle.properties"
        file.write_text("version = 2.0.0\n", encoding="utf8")
        with self.assertRaisesRegex(ValueError, "Version mismatch"):
            audit(self.root)

    def test_no_execution_even_with_updated_hash(self):
        path = "patches/src/main/kotlin/io/kazexor/Widget.kt"
        file = self.root / path
        file.write_text(file.read_text(encoding="utf8").replace("lowerResizeFloor(it.documentElement)", "Unit"),
                        encoding="utf8")
        def update(reg):
            item = next(f for f in reg["files"] if f["path"] == path)
            item["sha256"] = source_hash(file)
        self.change("docs/provenance-registry.json", update)
        with self.assertRaisesRegex(ValueError, "Origin review mismatch"):
            audit(self.root)
        registry = json.loads((self.root / "docs/provenance-registry.json").read_bytes())
        review = next(f for f in registry["files"] if f["path"] == path)["review"]
        self.update_evidence(review, lambda evidence: evidence["files"].update({path: source_hash(file)}))
        with self.assertRaisesRegex(ValueError, "Unconnected"):
            audit(self.root)

    def update_evidence(self, path, edit):
        self.change(path, edit)
        self.change("docs/provenance-registry.json", lambda reg:
                    reg["pinned"].update({path: source_hash(self.root / path)}))

    def test_missing_pin(self):
        self.change("docs/provenance-registry.json", lambda reg: reg["pinned"].pop("NOTICE"))
        with self.assertRaisesRegex(ValueError, "Missing protected"):
            audit(self.root)

    def test_boolean_is_not_a_count_of_crashes(self):
        self.update_evidence("engineering/perf-patched.json", lambda s: s.update(crashOrAnrExits=False))
        with self.assertRaisesRegex(ValueError, "Incomplete Locket"):
            audit(self.root)

    def test_boolean_is_not_a_count_of_exits(self):
        self.update_evidence("engineering/soak-patched.json", lambda s: s.update(newExitRecords=False))
        with self.assertRaisesRegex(ValueError, "Incomplete observation"):
            audit(self.root)

    def test_partial_sample(self):
        self.update_evidence("engineering/perf-patched.json", lambda s: s["coldMs"].pop())
        with self.assertRaisesRegex(ValueError, "Incomplete Locket"):
            audit(self.root)

    def test_counter_scope(self):
        data = ("ident=[] uid=123 set=DEFAULT tag=0x0\n st=0 rb=10 rp=2 tb=20\n"
                "ident=[] uid=123 set=FOREGROUND tag=0x0\n st=1 rb=5 rp=1 tb=6\n"
                "ident=[] uid=123 set=FOREGROUND tag=0x22\n st=1 rb=5 rp=1 tb=6\n"
                "ident=[] uid=1234 set=DEFAULT tag=0x0\n st=1 rb=500 rp=1 tb=90\n")
        self.assertEqual(network_totals(data, "123"), [15, 26])
        with self.assertRaises(RuntimeError):
            network_totals(data, "9")

    def test_stale_issue_template(self):
        path = self.root / ".github/ISSUE_TEMPLATE/v2.yml"
        path.write_bytes(path.read_bytes().replace(b"Allow a narrower", b"Other"))
        with self.assertRaisesRegex(ValueError, "Issue template catalog"):
            audit(self.root)

    def test_reused_repeated_inputs(self):
        self.update_evidence("engineering/paired.json", lambda r:
                             r["inputs"].update(control=r["inputs"]["patched"]))
        with self.assertRaisesRegex(ValueError, "Wrong repeated launch"):
            audit(self.root)

    def test_split_same_base(self):
        self.update_evidence("engineering/zalo-split.json", lambda d:
                             d["runs"]["control"].update(installed=d["runs"]["base"]["installed"]))
        with self.assertRaisesRegex(ValueError, "Split inputs mismatch"):
            audit(self.root)

    def test_split_table_drift(self):
        self.update_evidence("engineering/zalo-split.json", lambda d: d["comparison"].update(table="0" * 64))
        with self.assertRaisesRegex(ValueError, "Split resource isolation"):
            audit(self.root)

    def test_launch_ok_without_foreground(self):
        self.update_evidence("engineering/zalo-split.json", lambda d: d["runs"]["base"].update(exits=[]))
        with self.assertRaisesRegex(ValueError, "Historical split observation"):
            audit(self.root)

    def test_no_second_control(self):
        self.update_evidence("engineering/paired.json", lambda r: r["samples"][2].update(mode="patched"))
        with self.assertRaisesRegex(ValueError, "Incomplete paired"):
            audit(self.root)

    def test_api34_cumulative_wait_is_not_a_launch_timestamp(self):
        self.update_evidence("engineering/zalo-api34-timed.json", lambda d:
                             d["runs"]["stock"]["samples"][1].update(elapsedMs=10000))
        with self.assertRaisesRegex(ValueError, "Invalid Android 14 sample timing"):
            audit(self.root)

    def test_api34_foreground_cannot_hide_exits(self):
        self.update_evidence("engineering/zalo-api34-timed.json", lambda d:
                             d["runs"]["control"].update(status="PASS"))
        with self.assertRaisesRegex(ValueError, "Android 14 run status contradicts exits"):
            audit(self.root)

    def test_preserved_zalo_control_cannot_reuse_default_or_erase_exits(self):
        path = "engineering/zalo-api34-preserved.json"
        for field, edit in (
            ("inputs", lambda d: d["parts"]["base.apk"].update(preservedSigned=d["parts"]["base.apk"]["defaultSigned"])),
            ("ZIP", lambda d: d["parts"]["base.apk"].update(movedPreserved=1)),
            ("ZIP", lambda d: d["parts"]["base.apk"].update(stockPrefix="0" * 64)),
            ("trial", lambda d: d["run"]["samples"][1].update(elapsedMs=10000)),
            ("exit", lambda d: d["run"].update(exits=[])),
        ):
            shutil.copyfile(ROOT / path, self.root / path)
            self.update_evidence(path, edit)
            with self.subTest(field=field), self.assertRaisesRegex(ValueError, f"Preserved Zalo {field}"):
                audit(self.root)

    def test_api34_control_substitution(self):
        self.update_evidence("engineering/zalo-api34.json", lambda d:
                             d["runs"]["control"].update(installed=d["runs"]["stock"]["installed"]))
        with self.assertRaisesRegex(ValueError, "Wrong Android 14 isolated input"):
            audit(self.root)

    def test_api34_shared_avd(self):
        self.update_evidence("engineering/zalo-api34.json", lambda d:
                             d["runs"]["control"].update(avd=d["runs"]["stock"]["avd"]))
        with self.assertRaisesRegex(ValueError, "Wrong Android 14 isolated input"):
            audit(self.root)

    def test_api34_nonempty_baseline_exits(self):
        self.update_evidence("engineering/zalo-api34.json", lambda d:
                             d["runs"]["patched"].update(baselineExitRecords=1))
        with self.assertRaisesRegex(ValueError, "Wrong Android 14 isolated input"):
            audit(self.root)

    def test_api34_deletes_sample(self):
        self.update_evidence("engineering/zalo-api34.json", lambda d: d["runs"]["patched"]["samples"].pop())
        with self.assertRaisesRegex(ValueError, "Incomplete Android 14 samples"):
            audit(self.root)

    def test_api34_erased_exits(self):
        self.update_evidence("engineering/zalo-api34.json", lambda d: d["runs"]["patched"].update(exits=[]))
        with self.assertRaisesRegex(ValueError, "Missing Android 14 exit"):
            audit(self.root)

    def test_api34_falsifies_status(self):
        self.update_evidence("engineering/runtime.json", lambda d: d["zalo"]["api34"].update(stock="FAIL"))
        with self.assertRaisesRegex(ValueError, "Missing Android 14 exit evidence"):
            audit(self.root)

    def test_api35_control_cannot_erase_exit(self):
        self.update_evidence("engineering/zalo-api35-control-retest.json",
                             lambda d: d.update(exitRecords=[]))
        with self.assertRaisesRegex(ValueError, "Missing Android 15 Zalo exit evidence"):
            audit(self.root)

    def test_api35_control_cannot_claim_foreground(self):
        self.update_evidence("engineering/zalo-api35-control-retest.json",
                             lambda d: d.update(samples=[dict(waitAfterStartSeconds=s,
                                                              running=True, foreground=True)
                                                        for s in (3, 7, 15)], exitRecords=[]))
        with self.assertRaisesRegex(ValueError, "Android 15 Zalo observation contradicts status"):
            audit(self.root)

    def test_api35_paired_stock_must_remain_stable(self):
        self.update_evidence("engineering/zalo-api35-paired-retest.json",
                             lambda d: d["runs"][0].update(
                                 samples=[dict(waitAfterStartSeconds=s, running=False, foreground=False)
                                          for s in (3, 7, 15)]))
        with self.assertRaisesRegex(ValueError, "Stock Zalo failed paired Android 15 control"):
            audit(self.root)

    def test_api35_paired_run_order_is_fixed(self):
        self.update_evidence("engineering/zalo-api35-paired-retest.json",
                             lambda d: d["runs"].reverse())
        with self.assertRaisesRegex(ValueError, "Mismatched paired Android 15 Zalo run"):
            audit(self.root)

    def test_long_observation_wrong_binary(self):
        self.update_evidence("engineering/soak-long.json", lambda d: d.update(installed="0" * 64))
        with self.assertRaisesRegex(ValueError, "Wrong extended observation"):
            audit(self.root)

    def test_long_observation_cannot_prove_login(self):
        self.update_evidence("engineering/soak-long.json", lambda d: d.update(loggedIn=True))
        with self.assertRaisesRegex(ValueError, "Wrong extended observation"):
            audit(self.root)

    def test_long_observation_missing_return(self):
        self.update_evidence("engineering/soak-long.json", lambda d: d["samples"][60].update(returnedHome=False))
        with self.assertRaisesRegex(ValueError, "Incomplete extended observation"):
            audit(self.root)

    def test_long_observation_shortened(self):
        self.update_evidence("engineering/soak-long.json", lambda d: d["samples"][-1].update(seconds=1799))
        with self.assertRaisesRegex(ValueError, "Incomplete extended observation"):
            audit(self.root)

    def test_long_observation_reset(self):
        self.update_evidence("engineering/soak-long.json", lambda d: d.update(receivedBytes=-1))
        with self.assertRaisesRegex(ValueError, "Invalid extended observation"):
            audit(self.root)

    def test_long_observation_process_exit(self):
        self.update_evidence("engineering/soak-long.json", lambda d: d.update(newExitRecords=1))
        with self.assertRaisesRegex(ValueError, "Invalid extended observation"):
            audit(self.root)

    def test_shortened_observation(self):
        self.update_evidence("engineering/soak-patched.json", lambda r: r["samples"][-1].update(seconds=599))
        with self.assertRaisesRegex(ValueError, "Incomplete observation"):
            audit(self.root)

    def test_changed_table_before_signing(self):
        control, patched = self.root / "a.zip", self.root / "b.zip"
        for file, content in ((control, "old"), (patched, "new")):
            with zipfile.ZipFile(file, "w") as z:
                z.writestr("resources.arsc", content)
                z.writestr("res/xml/example.xml", content)
        with self.assertRaisesRegex(ValueError, "Unexpected APK changes"):
            check_scope(control, patched, "res/xml/example.xml")

    def test_false_launch_after_case_fix(self):
        self.update_evidence("engineering/runtime.json", lambda row: row["zalo"].update(launch="PASS"))
        with self.assertRaisesRegex(ValueError, "contradicts observations"):
            audit(self.root)

    def test_guard_must_stop_output(self):
        self.update_evidence("engineering/zalo-case.json", lambda row: row["rejectedWorkspace"].update(wroteApk=True))
        with self.assertRaisesRegex(ValueError, "rejected workspace"):
            audit(self.root)

    def test_stale_unsigned_hash(self):
        self.update_evidence("engineering/zalo-case.json", lambda row: row.update(unsigned="0" * 64))
        with self.assertRaisesRegex(ValueError, "case-sensitive input"):
            audit(self.root)

    def test_unlinked_unsigned_xml(self):
        self.update_evidence("engineering/validation.json", lambda row: row["apps"]["locket"]["scope"].update(xml="0" * 64))
        with self.assertRaisesRegex(ValueError, "Unsigned resource"):
            audit(self.root)

    def test_resource_names(self):
        self.assertEqual(resource_names("    resource 0x01 string/title\n      () value"), {"0x01": "string/title"})
        with self.assertRaisesRegex(ValueError, "Duplicate resource"):
            resource_names("resource 0x01 string/a\nresource 0x01 string/b")

    def test_false_resource_claim(self):
        self.update_evidence("engineering/apk-comparison.json", lambda row:
                             row["locket"].update(renamedResources=1))
        with self.assertRaisesRegex(ValueError, "Inconsistent resource"):
            audit(self.root)

    def test_resource_table_only_can_block_release(self):
        def make_table_change(rows):
            row = rows["locket"]
            row["control"]["table"] = "0" * 64
            row["tableUnchanged"] = False
            row["changedEntries"].append("resources.arsc")
        self.update_evidence("engineering/apk-comparison.json", make_table_change)
        def sustained(case):
            case["exitInfoAfterBoth"].clear()
            for run in case["attempts"]:
                for sample in run["samples"]:
                    sample.update(running=True, foreground=True)
        self.update_evidence("engineering/zalo-case.json", sustained)
        self.update_evidence("engineering/runtime.json", lambda runs:
                             [runs[app].update(launch="PASS", feature="PASS") for app in ("zalo", "locket")])
        with self.assertRaisesRegex(ValueError, "locket.resourceTable=FAIL"):
            audit(self.root, release=True)

    def test_unrelated_control(self):
        self.update_evidence("engineering/apk-comparison.json", lambda row:
                             row["zalo"]["control"].update(signed=row["zalo"]["patched"]["signed"]))
        with self.assertRaisesRegex(ValueError, "Mismatched APK controls"):
            audit(self.root)

    def test_missing_license(self):
        self.update_evidence("docs/dependency-evidence.json", lambda d:
                             d["antlr:antlr:2.7.7"]["license"].update(declared=["NOASSERTION"]))
        with self.assertRaisesRegex(ValueError, "Missing license"):
            audit(self.root)

    def test_dependency_substitution(self):
        self.update_evidence("docs/dependency-evidence.json", lambda d:
                             d["antlr:antlr:2.7.7"]["files"].update({"antlr-2.7.7.jar": "0" * 64}))
        with self.assertRaisesRegex(ValueError, "Dependency hash drift"):
            audit(self.root)

    def test_wrong_parent_digest(self):
        self.update_evidence("docs/dependency-evidence.json", lambda d:
                             d["org.antlr:antlr:3.5.2"]["license"]["pomChain"][1].update(sha256="0" * 64))
        with self.assertRaisesRegex(ValueError, "POM digest mismatch"):
            audit(self.root)

    def test_cyclic_parent(self):
        def cycle(d):
            chain = d["org.antlr:antlr:3.5.2"]["license"]["pomChain"]
            chain.append(chain[0])
        self.update_evidence("docs/dependency-evidence.json", cycle)
        with self.assertRaisesRegex(ValueError, "Cyclic POM chain"):
            audit(self.root)

    def test_plugin_terms(self):
        self.update_evidence("docs/dependency-evidence.json", lambda d:
                             d["software.morphe:morphe-patches-gradle-plugin:2.3.1"]["license"].pop("terms"))
        with self.assertRaisesRegex(ValueError, "Plugin terms"):
            audit(self.root)

    def test_reused_stock_snapshot(self):
        self.update_evidence("engineering/widget-patched.json", lambda row: row.update(both=row["initial"]))
        with self.assertRaisesRegex(ValueError, "Widget resize"):
            audit(self.root)

    def test_merged_widget_must_not_shrink(self):
        self.update_evidence("engineering/widget-control.json", lambda row: row.update(horizontal=[205, 588]))
        with self.assertRaisesRegex(ValueError, "Widget resize"):
            audit(self.root)

    def test_merged_widget_cannot_reuse_patched_apk(self):
        patched = json.loads((self.root / "engineering/widget-patched.json").read_bytes())
        self.update_evidence("engineering/widget-control.json", lambda row: row.update(installed=patched["installed"]))
        with self.assertRaisesRegex(ValueError, "Wrong widget input: control"):
            audit(self.root)

    def test_merged_widget_requires_separate_avd(self):
        stock = json.loads((self.root / "engineering/widget-stock.json").read_bytes())
        self.update_evidence("engineering/widget-control.json", lambda row: row.update(avd=stock["avd"]))
        with self.assertRaisesRegex(ValueError, "separate AVDs"):
            audit(self.root)

    def test_unrelated_apk(self):
        self.update_evidence("engineering/widget-stock.json", lambda row: row.update(installed=["0" * 64]))
        with self.assertRaisesRegex(ValueError, "Wrong widget input"):
            audit(self.root)

    def test_bundle_does_not_match_validation(self):
        self.update_evidence("engineering/validation.json", lambda data: data.update(bundle="0" * 64))
        with self.assertRaisesRegex(ValueError, "Untested binary"):
            audit(self.root)

    def test_wrong_test_class(self):
        path = self.root / "patches/build/test-results/test/TEST-io.kazexor.ResourceTest.xml"
        path.write_bytes(path.read_bytes().replace(b"io.kazexor.ResourceTest", b"io.kazexor.OtherTest"))
        with self.assertRaisesRegex(ValueError, "Missing test results"):
            audit(self.root)

    def test_mismatched_reference(self):
        self.change("docs/provenance-registry.json", lambda reg:
                    reg["patches"][0].update(runtime="engineering/absent.json"))
        with self.assertRaisesRegex(ValueError, "Patch evidence mismatch"):
            audit(self.root)

    def test_locket_login_identity(self):
        import hashlib
        original = b"manifest with original package"
        expected = hashlib.sha256(original).hexdigest()
        apk = self.root / "fixture.apk"
        for content in (original, b"renamed package", b"missing callback", None):
            with zipfile.ZipFile(apk, "w") as archive:
                if content is not None:
                    archive.writestr("AndroidManifest.xml", content)
            if content == original:
                verify_locket_identity(apk, expected)
            else:
                with self.assertRaisesRegex(ValueError, "Locket manifest"):
                    verify_locket_identity(apk, expected)

    def test_locket_renamed_pair_requires_distinct_manifests(self):
        self.update_evidence("engineering/locket-login-entry.json", lambda d:
                             d["runs"]["lab7"].update(manifest=d["runs"]["lab6"]["manifest"]))
        with self.assertRaisesRegex(ValueError, "Locket login manifest controls"):
            audit(self.root)

    def test_locket_login_evidence(self):
        for key, value in (("package", "io.kaze.LocketLab"), ("authentication", "PASS"),
                           ("manifest", "0" * 64), ("installedSha256", ["0" * 64])):
            with self.subTest(key=key):
                path = "engineering/locket-login-entry.json"
                shutil.copyfile(ROOT / path, self.root / path)
                self.update_evidence(path, lambda row: row["runs"]["patched"].update({key: value}))
                with self.assertRaisesRegex(ValueError, "Locket login"):
                    audit(self.root)

    def test_phone_denial_cannot_be_relabelled_after_regenerating_catalog(self):
        import subprocess
        import sys
        self.update_evidence("engineering/runtime.json", lambda d:
                             d["locket"].update(authentication="PASS", feature="PASS"))
        subprocess.run([sys.executable, "-I", "-X", "utf8", ".github/scripts/generate_patches_readme.py"],
                       cwd=self.root, check=True, timeout=20)
        for release in (False, True):
            with self.subTest(release=release), self.assertRaisesRegex(ValueError, "authentication summary"):
                audit(self.root, release=release)

    def test_phone_denial_is_an_independent_release_blocker(self):
        self.update_evidence("engineering/runtime.json", lambda d: d["locket"].update(feature="PASS"))
        with self.assertRaisesRegex(ValueError, "Locket acceptance contradicts"):
            audit(self.root)
        with self.assertRaisesRegex(ValueError, "locket.authentication=FAIL"):
            audit(self.root, release=True)

    def test_phone_evidence_cannot_swap_installations_or_outcomes(self):
        auth = "engineering/locket-auth-service.json"
        entry = "engineering/locket-api35-phone-entry.json"
        for path, field, change, error in (
            (entry, "before", {"removed": False}, "phone APK"),
            (entry, "after", {"authentication": "PASS"}, "phone entry"),
            (entry, "after", {"sha256": "a"*64}, "phone APK"),
            (auth, "patched", {"authentication": "PASS"}, "service denial"),
            (auth, "patched", {"installationsHttpStatus": 200}, "service denial"),
            (auth, "patched", {"invalidPasswordCodeObserved": True}, "service denial"),
            (auth, "stock", {"exitRecordsAtCheck": False}, "stock authentication"),
            (auth, "stock", {"installed": []}, "phone APK"),
            (auth, "stock", {"confirmedByTester": False}, "stock authentication"),
        ):
            with self.subTest(field=field, change=change):
                self.update_evidence(path, lambda d: d[field].update(change))
                with self.assertRaisesRegex(ValueError, error):
                    audit(self.root)
                shutil.copyfile(ROOT / path, self.root / path)
                shutil.copyfile(ROOT / "docs/provenance-registry.json", self.root / "docs/provenance-registry.json")

    def test_preserved_pair_requires_matched_stock_and_signed_control(self):
        path = "engineering/zalo-api35-preserved.json"
        for edit, error in (
            (lambda d: d["order"].reverse(), "order"),
            (lambda d: d["runs"]["preserved"].update(installed=d["runs"]["stock"]["installed"]), "inputs"),
            (lambda d: d["runs"]["stock"]["samples"][0].update(elapsedMs=7000), "samples"),
            (lambda d: d["runs"]["preserved"].update(exits=[]), "exits"),
        ):
            shutil.copyfile(ROOT / path, self.root / path)
            self.update_evidence(path, edit)
            with self.subTest(error=error), self.assertRaisesRegex(ValueError, "Zalo preserved pair " + error):
                audit(self.root)

    def test_release_blocked(self):
        self.update_evidence("engineering/runtime.json", lambda row: row["zalo"].update(launch="FAIL"))
        with self.assertRaisesRegex(ValueError, "Runtime blocked"):
            audit(self.root, release=True)


if __name__ == "__main__":
    unittest.main()
