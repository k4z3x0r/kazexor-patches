#!/usr/bin/env python3
"""Validate hash-bound human review records for the phase-one Aurora locales."""
from __future__ import annotations

import argparse
import hashlib
import json
import pathlib
import re
import sys
from datetime import date
from typing import Any


PHASE_ONE_LOCALES = (
    "vi", "es", "pt-BR", "fr", "de", "id", "tr", "ja", "ko", "zh-CN", "ar",
)
SHA256_RE = re.compile(r"^[a-fA-F0-9]{64}$")
PLACEHOLDER_RE = re.compile(r"^(?:unassigned|unknown|tbd|todo|n/?a)$", re.IGNORECASE)


def _read_json(path: pathlib.Path, errors: list[str]) -> Any | None:
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except FileNotFoundError:
        errors.append(f"Missing file: {path.as_posix()}")
    except (OSError, UnicodeError, json.JSONDecodeError) as exc:
        errors.append(f"Cannot read valid UTF-8 JSON from {path.as_posix()}: {exc}")
    return None


def validate_reviews(root: pathlib.Path) -> dict[str, Any]:
    """Validate review provenance and exact source hashes; never creates reviews."""
    l10n_root = root / "shared-ui" / "l10n"
    manifest_path = l10n_root / "manifest.json"
    status_path = root / "docs" / "l10n" / "translation-review-status.json"
    errors: list[str] = []

    manifest = _read_json(manifest_path, errors)
    manifest_locales: set[str] = set()
    if isinstance(manifest, dict) and isinstance(manifest.get("locales"), list):
        for entry in manifest["locales"]:
            if isinstance(entry, dict) and isinstance(entry.get("code"), str):
                manifest_locales.add(entry["code"])
    else:
        errors.append("Locale manifest must contain a locales array")

    status = _read_json(status_path, errors)
    records: Any = None
    if isinstance(status, dict):
        if status.get("schemaVersion") != 1:
            errors.append("Review status schemaVersion must be 1")
        records = status.get("reviews")
    else:
        errors.append("Review status must be a JSON object")
    if not isinstance(records, list):
        errors.append("Review status must contain a reviews array")
        records = []

    for code in PHASE_ONE_LOCALES:
        if code not in manifest_locales:
            errors.append(f"Phase-one locale is absent from the Aurora manifest: {code}")

    seen: set[str] = set()
    valid_records: set[str] = set()
    for index, record in enumerate(records):
        prefix = f"reviews[{index}]"
        if not isinstance(record, dict):
            errors.append(f"{prefix} must be an object")
            continue

        code = record.get("locale")
        if not isinstance(code, str) or code not in PHASE_ONE_LOCALES:
            errors.append(f"{prefix}.locale must be one of the phase-one locale codes")
            continue
        if code in seen:
            errors.append(f"Duplicate review record for locale: {code}")
        seen.add(code)

        reviewer = record.get("reviewer")
        reviewer_valid = (isinstance(reviewer, str) and bool(reviewer.strip())
                          and not PLACEHOLDER_RE.fullmatch(reviewer.strip()))
        if not reviewer_valid:
            errors.append(f"{prefix}.reviewer must identify the human reviewer")

        reviewed_at = record.get("review_date")
        try:
            parsed_date = date.fromisoformat(reviewed_at) if isinstance(reviewed_at, str) else None
        except ValueError:
            parsed_date = None
        date_valid = parsed_date is not None and parsed_date.isoformat() == reviewed_at
        if not date_valid:
            errors.append(f"{prefix}.review_date must be an ISO 8601 calendar date (YYYY-MM-DD)")

        expected_hash = record.get("source_sha256")
        if not isinstance(expected_hash, str) or not SHA256_RE.fullmatch(expected_hash):
            errors.append(f"{prefix}.source_sha256 must be a 64-character SHA-256 digest")
            continue

        locale_path = l10n_root / "locales" / f"{code}.json"
        try:
            actual_hash = hashlib.sha256(locale_path.read_bytes()).hexdigest()
        except OSError as exc:
            errors.append(f"Cannot hash locale catalog {code}: {exc}")
            continue
        if actual_hash != expected_hash.lower():
            errors.append(f"Stale review hash for {code}; review the current locale file again")
            continue
        if reviewer_valid and date_valid:
            valid_records.add(code)

    pending = [code for code in PHASE_ONE_LOCALES if code not in valid_records]
    return {
        "schemaVersion": 1,
        "status": "PASS" if not errors and not pending else "FAIL",
        "reviewed": len(valid_records),
        "required": len(PHASE_ONE_LOCALES),
        "pending": pending,
        "errors": errors,
    }


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Validate phase-one human translation reviews against exact locale-file hashes"
    )
    parser.add_argument("--root", default=".", help="Repository root directory")
    parser.add_argument("--json", action="store_true", help="Emit machine-readable JSON")
    args = parser.parse_args()

    report = validate_reviews(pathlib.Path(args.root).resolve())
    if args.json:
        print(json.dumps(report, ensure_ascii=False, indent=2))
    else:
        print(
            f"[translation_review_gate] {report['status']} - "
            f"{report['reviewed']}/{report['required']} phase-one locales have current human reviews"
        )
        for code in report["pending"]:
            print(f"  PENDING: {code}")
        for error in report["errors"]:
            print(f"  ERROR: {error}")
    return 0 if report["status"] == "PASS" else 1


if __name__ == "__main__":
    sys.exit(main())
