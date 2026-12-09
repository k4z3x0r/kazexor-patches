"""Tests for the phase-one native translation review gate."""
from __future__ import annotations

import hashlib
import json
import pathlib
import tempfile
import unittest

import translation_review_gate as gate


class TranslationReviewGateTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = pathlib.Path(self.temp.name)
        self.l10n = self.root / "shared-ui" / "l10n"
        (self.l10n / "locales").mkdir(parents=True)
        (self.root / "docs" / "l10n").mkdir(parents=True)
        self.original_locales = gate.PHASE_ONE_LOCALES
        gate.PHASE_ONE_LOCALES = ("vi", "ja")
        self.addCleanup(setattr, gate, "PHASE_ONE_LOCALES", self.original_locales)
        self.catalogs: dict[str, bytes] = {}
        for code in gate.PHASE_ONE_LOCALES:
            data = f'{{"hello":"{code}"}}\n'.encode("utf-8")
            self.catalogs[code] = data
            (self.l10n / "locales" / f"{code}.json").write_bytes(data)
        self.write_json(self.l10n / "manifest.json", {
            "locales": [{"code": code} for code in gate.PHASE_ONE_LOCALES],
        })
        self.status_path = self.root / "docs" / "l10n" / "translation-review-status.json"
        self.write_status([])

    @staticmethod
    def write_json(path: pathlib.Path, value: object) -> None:
        path.write_text(json.dumps(value, ensure_ascii=False) + "\n", encoding="utf-8")

    def write_status(self, reviews: list[dict[str, str]]) -> None:
        self.write_json(self.status_path, {"schemaVersion": 1, "reviews": reviews})

    def record(self, code: str) -> dict[str, str]:
        return {
            "locale": code,
            "reviewer": "native-reviewer",
            "review_date": "2026-12-10",
            "source_sha256": hashlib.sha256(self.catalogs[code]).hexdigest(),
        }

    def test_empty_status_reports_all_locales_pending(self):
        report = gate.validate_reviews(self.root)
        self.assertEqual("FAIL", report["status"])
        self.assertEqual(["vi", "ja"], report["pending"])

    def test_complete_hash_matched_reviews_pass(self):
        self.write_status([self.record(code) for code in gate.PHASE_ONE_LOCALES])
        report = gate.validate_reviews(self.root)
        self.assertEqual("PASS", report["status"])
        self.assertEqual(2, report["reviewed"])
        self.assertEqual([], report["pending"])

    def test_source_change_invalidates_review_hash(self):
        self.write_status([self.record("vi"), self.record("ja")])
        (self.l10n / "locales" / "vi.json").write_text('{"hello":"đã đổi"}\n', encoding="utf-8")
        report = gate.validate_reviews(self.root)
        self.assertEqual("FAIL", report["status"])
        self.assertIn("Stale review hash for vi; review the current locale file again", report["errors"])

    def test_duplicate_unknown_and_placeholder_records_fail(self):
        first = self.record("vi")
        duplicate = {**first, "reviewer": "Unassigned"}
        unknown = {**self.record("ja"), "locale": "fr"}
        self.write_status([first, duplicate, unknown])
        report = gate.validate_reviews(self.root)
        self.assertEqual("FAIL", report["status"])
        self.assertTrue(any("Duplicate review record" in error for error in report["errors"]))
        self.assertTrue(any("reviewer must identify" in error for error in report["errors"]))
        self.assertTrue(any("locale must be one" in error for error in report["errors"]))

    def test_invalid_review_date_fails(self):
        record = {**self.record("vi"), "review_date": "2026-02-30"}
        self.write_status([record, self.record("ja")])
        report = gate.validate_reviews(self.root)
        self.assertEqual("FAIL", report["status"])
        self.assertTrue(any("ISO 8601 calendar date" in error for error in report["errors"]))


if __name__ == "__main__":
    unittest.main()
