"""Regressions for language identity and the boundary between structure and acceptance."""
from __future__ import annotations

import contextlib
import io
import json
import pathlib
import tempfile
import unittest
from unittest import mock

import localization_quality_gate as gate
import universal_translation_engine as engine
from localization_evidence import acceptance_report, language_identity_report


class LocalizationEvidenceTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = pathlib.Path(self.tmp.name)
        self.docs = self.root / "docs/l10n"
        self.catalogs = self.root / "shared-ui/l10n"
        (self.docs / "cache").mkdir(parents=True)
        (self.catalogs / "locales").mkdir(parents=True)
        (self.root / "extensions/example").mkdir(parents=True)
        (self.root / "extensions/example/build.gradle.kts").write_text("", encoding="utf-8")
        (self.docs / "cache/iana_subtag_registry.txt").write_text(
            "Type: language\nSubtag: en\nDescription: English\n%%\n"
            "Type: language\nSubtag: vi\nDescription: Vietnamese\n%%\n"
            "Type: language\nSubtag: ber\nDescription: Berber languages\nScope: collection\n%%\n"
            "Type: language\nSubtag: old\nDeprecated: 2000-01-01\nPreferred-Value: en\n",
            encoding="utf-8",
        )
        self.metadata = [
            {"code": "en", "distinctLanguage": "en", "nativeName": "English", "englishName": "English"},
            {"code": "vi", "distinctLanguage": "vi", "nativeName": "Tiếng Việt", "englishName": "Vietnamese"},
        ]
        self.write_json(self.catalogs / "manifest.json", {"locales": self.metadata})
        self.write_json(self.catalogs / "locales/en.json", {"hello": "Hello %1$s"})
        self.write_json(self.catalogs / "locales/vi.json", {"hello": "Xin chào %1$s"})

    @staticmethod
    def write_json(path, data):
        path.write_text(json.dumps(data, ensure_ascii=False), encoding="utf-8")

    def run_pipeline(self, reports_only=True):
        with mock.patch.multiple(engine, ROOT=self.root, SHARED_L10N=self.catalogs,
                                 DOCS_L10N=self.docs, PACKS_DIR=self.docs / "packs"):
            return engine.run_translation_pipeline(reports_only=reports_only)

    def read(self, name):
        return json.loads((self.docs / name).read_text(encoding="utf-8"))

    def test_collection_unknown_and_deprecated_ids_cannot_inflate_distinct_count(self):
        report = language_identity_report(self.root, self.metadata + [
            {"code": "en-GB", "distinctLanguage": "en"},
            {"code": "ber-Latn", "distinctLanguage": "ber"},
            {"code": "xxx", "distinctLanguage": "xxx"},
            {"code": "old", "distinctLanguage": "old"},
        ])
        self.assertEqual(2, report["registeredLanguageIdentityCount"])
        self.assertEqual(["en", "vi"], report["registeredLanguageIds"])
        self.assertEqual({"ber", "xxx", "old"}, {r["language"] for r in report["excludedIdentities"]})
        self.assertIsNone(report["translationLanguageIdentityVerified"])

    def test_missing_registry_does_not_trust_manifest(self):
        (self.docs / "cache/iana_subtag_registry.txt").unlink()
        report = language_identity_report(self.root, self.metadata)
        self.assertFalse(report["registryAvailable"])
        self.assertEqual(0, report["registeredLanguageIdentityCount"])

    def test_valid_shared_catalog_is_not_application_or_linguistic_verification(self):
        result = self.run_pipeline()
        self.assertTrue(result["allStructuralChecksPassed"])
        self.assertEqual("INCOMPLETE", result["acceptanceStatus"])
        quality = self.read("translation-quality-report.json")
        self.assertTrue(quality["allStructuralChecksPassed"])
        self.assertIsNone(quality["allPassed"])
        for row in quality["locales"]:
            self.assertIsNone(row["passC_terminologyPreserved"])
            self.assertIsNone(row["passD_crossAppConsistent"])
            self.assertIsNone(row["passF_androidResourceValid"])
            self.assertIsNone(row["passG_rtlBidiReady"])
            self.assertIsNone(row["overallPass"])
        app = self.read("application-language-coverage.json")["applications"][0]
        self.assertEqual("example", app["app"])
        for key in ("keyCompleteness", "offlineBundled", "patchSettingsOnlyIsolation", "oneTapViEnQuickSwitch"):
            self.assertIsNone(app[key])
        self.assertEqual("NOT_TESTED", app["status"])
        self.assertIsNone(self.read("translation-completeness.json")["verifiedLocalesCount"])

    def test_report_refresh_preserves_pack_and_memory_bytes(self):
        (self.docs / "packs").mkdir()
        pack = self.docs / "packs/vi.json.gz"
        memory = self.docs / "translation-memory.json"
        pack.write_bytes(b"preserved-pack")
        memory.write_bytes(b"preserved-historical-memory")
        result = self.run_pipeline()
        self.assertEqual(0, result["packsGenerated"])
        self.assertEqual(b"preserved-pack", pack.read_bytes())
        self.assertEqual(b"preserved-historical-memory", memory.read_bytes())

    def test_placeholder_control_and_extra_key_failures_are_structural_failures(self):
        cases = ({"hello": "Xin chào"}, {"hello": "Xin\x00chào %1$s"},
                 {"hello": "Xin chào %1$s", "extra": "Bổ sung"})
        for data in cases:
            with self.subTest(data=data):
                self.write_json(self.catalogs / "locales/vi.json", data)
                self.assertFalse(self.run_pipeline()["allStructuralChecksPassed"])
                row = self.read("translation-completeness.json")["locales"][1]
                self.assertEqual("INVALID", row["status"])

    def test_full_memory_generation_cannot_promote_translations_to_verified(self):
        self.run_pipeline(reports_only=False)
        memory = self.read("translation-memory.json")
        self.assertIsNone(memory["verifiedLocales"])
        translated = memory["entries"][0]["translations"]["vi"]
        self.assertEqual("STRUCTURALLY_VALID", translated["status"])
        self.assertEqual("NOT_TESTED", translated["linguisticReviewStatus"])
        self.assertEqual("shared-ui/l10n/locales/vi.json", translated["source"])

    def test_empty_manifest_cannot_pass_by_vacuous_truth(self):
        self.write_json(self.catalogs / "manifest.json", {"locales": []})
        result = self.run_pipeline()
        self.assertFalse(result["allStructuralChecksPassed"])
        self.assertFalse(self.read("translation-quality-report.json")["allStructuralChecksPassed"])

    def test_acceptance_cli_fails_even_when_structural_gate_passes(self):
        aurora = {"errors": [], "warnings": [], "locales": 248, "keys": 204,
                  "distinct_languages": 221, "regional_variants": 26, "rtl_locales": [],
                  "language_identity": language_identity_report(self.root, self.metadata)}
        with mock.patch.object(gate, "validate_aurora_catalog", return_value=aurora), \
                mock.patch.object(gate, "validate_threads_tsv", return_value={"errors": [], "warnings": [], "files": 11}), \
                mock.patch.object(gate, "validate_universal_deliverables", return_value={"errors": [], "warnings": [], "deliverables_checked": 14, "packs_verified": 248}):
            for acceptance in (False, True):
                argv = ["gate", "--root", str(self.root), "--strict", "--json"]
                if acceptance:
                    argv.append("--acceptance")
                output = io.StringIO()
                with mock.patch("sys.argv", argv), contextlib.redirect_stdout(output):
                    result = gate.main()
                report = json.loads(output.getvalue())
                self.assertEqual(1 if acceptance else 0, result)
                self.assertEqual("FAIL" if acceptance else "PASS", report["status"])
                self.assertEqual("PASS", report["structuralStatus"])
                self.assertEqual("INCOMPLETE", report["acceptance"]["status"])

    def test_acceptance_does_not_infer_200_verified_languages_from_221_ids(self):
        identity = language_identity_report(self.root, self.metadata)
        identity["registeredLanguageIdentityCount"] = 221
        report = acceptance_report(identity)
        self.assertEqual(200, report["minimumDistinctLanguagesRequired"])
        self.assertIsNone(report["fullyVerifiedDistinctLanguages"])
        self.assertEqual("INCOMPLETE", report["status"])


if __name__ == "__main__":
    unittest.main()
