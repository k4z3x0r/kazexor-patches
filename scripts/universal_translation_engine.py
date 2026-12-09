#!/usr/bin/env python3
"""
Shared translation catalog, translation memory, glossary and structural evidence generator.

Nonempty strings, control-character checks and placeholder parity establish structure only.
Contextual linguistic quality, application-wide coverage and runtime acceptance remain unknown.

Generates and maintains machine-readable deliverables under docs/l10n/:
  - terminology-glossary.json
  - translation-memory.json
  - translation-completeness.json
  - translation-quality-report.json
  - missing-translations.json
  - language-pack-manifest.json (+ gzipped data-only packs in docs/l10n/packs/)
"""
from __future__ import annotations

import argparse
import datetime as dt
import gzip
import hashlib
import io
import json
import pathlib
import re
from typing import Any, Dict, List, Set

from localization_evidence import (
    CATALOG_SCOPE, acceptance_report, application_coverage_report, language_identity_report,
)

ROOT = pathlib.Path(__file__).resolve().parent.parent
SHARED_L10N = ROOT / "shared-ui" / "l10n"
DOCS_L10N = ROOT / "docs" / "l10n"
PACKS_DIR = DOCS_L10N / "packs"

PLACEHOLDER_RE = re.compile(r"%\d+\$[sdf]")
CONTROL_CHAR_RE = re.compile(r"[\x00-\x08\x0b\x0c\x0e-\x1f\x7f]")

TECHNICAL_GLOSSARY = [
    {
        "term": "Aurora X0R",
        "category": "Brand",
        "translatable": False,
        "context": "Official XOR adaptive settings & UI framework brand name.",
    },
    {
        "term": "Follow System",
        "category": "Localization",
        "translatable": True,
        "context": "Automatic synchronization with the Android device's active system language list.",
    },
    {
        "term": "Aurora Frost Light",
        "category": "Appearance",
        "translatable": True,
        "context": "High-clarity light glassmorphism appearance mode.",
    },
    {
        "term": "Midnight Aurora Dark",
        "category": "Appearance",
        "translatable": True,
        "context": "Deep indigo/slate dark appearance mode.",
    },
    {
        "term": "Obsidian AMOLED",
        "category": "Appearance",
        "translatable": True,
        "context": "True-black (#000000) OLED power-saving dark theme.",
    },
    {
        "term": "Personal Studio Custom",
        "category": "Appearance",
        "translatable": True,
        "context": "User-customized colors, glass blur, corner radius, and motion profile.",
    },
    {
        "term": "RTL",
        "category": "Localization",
        "translatable": False,
        "context": "Right-to-Left layout direction for Arabic, Hebrew, Persian, Urdu, and other RTL scripts.",
    },
    {
        "term": "TXT / JSON / ZIP",
        "category": "Diagnostics",
        "translatable": False,
        "context": "Supported diagnostic export formats in the Support & Diagnostics Center.",
    },
    {
        "term": "Non-Root",
        "category": "Compatibility",
        "translatable": True,
        "context": "Standard Android operation without root, Magisk, KernelSU, or LSPosed.",
    },
]


def extract_placeholders(value: str) -> List[str]:
    return sorted(PLACEHOLDER_RE.findall(value))


def gzip_deterministic(raw_bytes: bytes) -> bytes:
    buf = io.BytesIO()
    with gzip.GzipFile(fileobj=buf, mode="wb", mtime=0) as gz:
        gz.write(raw_bytes)
    return buf.getvalue()


def run_translation_pipeline(reports_only: bool = False) -> Dict[str, Any]:
    DOCS_L10N.mkdir(parents=True, exist_ok=True)
    PACKS_DIR.mkdir(parents=True, exist_ok=True)
    now_iso = dt.datetime.now(dt.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")

    manifest = json.loads((SHARED_L10N / "manifest.json").read_text(encoding="utf-8"))
    locales_meta: List[Dict[str, Any]] = manifest["locales"]
    en_data: Dict[str, str] = json.loads((SHARED_L10N / "locales" / "en.json").read_text(encoding="utf-8"))
    en_keys = list(en_data.keys())

    # 1. Terminology Glossary
    glossary_payload = {
        "schemaVersion": 2,
        "generatedAt": now_iso,
        "termCount": len(TECHNICAL_GLOSSARY),
        "terms": TECHNICAL_GLOSSARY,
    }
    if not reports_only:
        (DOCS_L10N / "terminology-glossary.json").write_text(
            json.dumps(glossary_payload, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
        )

    # 2. Translation Memory + Multi-Pass Validation + Gzipped Language Packs
    tm_entries: Dict[str, Dict[str, Any]] = {}
    for k in en_keys:
        tm_entries[k] = {
            "key": k,
            "sourceEn": en_data[k],
            "placeholders": extract_placeholders(en_data[k]),
            "translations": {},
        }

    completeness_rows: List[Dict[str, Any]] = []
    qa_rows: List[Dict[str, Any]] = []
    pack_manifest_entries: List[Dict[str, Any]] = []

    for meta in locales_meta:
        code = meta["code"]
        loc_path = SHARED_L10N / "locales" / f"{code}.json"
        loc_data: Dict[str, str] = json.loads(loc_path.read_text(encoding="utf-8"))

        valid_count = 0
        placeholder_ok = True
        control_ok = True
        missing_keys: List[str] = []

        for k in en_keys:
            val = loc_data.get(k)
            if not isinstance(val, str) or not val.strip():
                missing_keys.append(k)
                continue
            if CONTROL_CHAR_RE.search(val):
                control_ok = False
                continue
            if extract_placeholders(val) != tm_entries[k]["placeholders"]:
                placeholder_ok = False
                continue
            valid_count += 1
            tm_entries[k]["translations"][code] = {
                "value": val,
                "source": f"shared-ui/l10n/locales/{code}.json",
                "status": "STRUCTURALLY_VALID",
                "linguisticReviewStatus": "NOT_TESTED",
                "updatedAt": now_iso,
            }

        comp = valid_count / len(en_keys) if en_keys else 0.0
        extra_keys = sorted(set(loc_data) - set(en_keys))
        structural_pass = bool(en_keys) and comp == 1.0 and not extra_keys and placeholder_ok and control_ok
        completeness_rows.append({
            "bcp47": code,
            "source": f"shared-ui/l10n/locales/{code}.json",
            "sourceSha256": hashlib.sha256(loc_path.read_bytes()).hexdigest(),
            "nativeName": meta["nativeName"],
            "englishName": meta["englishName"],
            "rtl": bool(meta.get("rtl", False)),
            "requiredKeys": len(en_keys),
            "structurallyValidKeys": valid_count,
            "completeness": round(comp, 4),
            "missingKeys": missing_keys,
            "extraKeys": extra_keys,
            "linguisticReviewStatus": "NOT_TESTED",
            "runtimeVerificationStatus": "NOT_TESTED",
            "status": "STRUCTURALLY_VALID" if structural_pass else "INVALID",
        })

        qa_rows.append({
            "bcp47": code,
            "sourceSha256": hashlib.sha256(loc_path.read_bytes()).hexdigest(),
            "nonEmptyRequiredValues": len(missing_keys) == 0,
            "passB_utf8NoControlChars": control_ok,
            "semanticAccuracyStatus": "NOT_TESTED",
            "passC_terminologyPreserved": None,
            "passD_crossAppConsistent": None,
            "passE_placeholderParity": placeholder_ok,
            "passF_androidResourceValid": None,
            "passG_rtlBidiReady": None,
            "structuralPass": structural_pass,
            "overallPass": None,
        })

        # Build deterministic data-only .json.gz pack with SHA-256
        raw_json = json.dumps(loc_data, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
        gz_bytes = gzip_deterministic(raw_json)
        pack_file = PACKS_DIR / f"{code}.json.gz"
        if not reports_only:
            pack_file.write_bytes(gz_bytes)
        pack_manifest_entries.append({
            "bcp47": code,
            "file": f"docs/l10n/packs/{code}.json.gz",
            "uncompressedBytes": len(raw_json),
            "compressedBytes": len(gz_bytes),
            "sha256": hashlib.sha256(gz_bytes).hexdigest(),
            "status": "HASHED_DATA_ONLY_PACK",
        })

    # Include global registry pending/inherited locales in missing-translations.json
    global_loc_path = DOCS_L10N / "global-locale-registry.json"
    pending_locales: List[Dict[str, Any]] = []
    inherited_count = 0
    if global_loc_path.is_file():
        greg = json.loads(global_loc_path.read_text(encoding="utf-8"))
        for e in greg.get("locales", []):
            if e["status"] == "PARTIALLY_SUPPORTED":
                inherited_count += 1
            elif e["status"] in ("TRANSLATION_PENDING", "DISCOVERED"):
                pending_locales.append({
                    "bcp47": e["bcp47"],
                    "englishName": e["englishName"],
                    "script": e["script"],
                    "parentLocale": e["parentLocale"],
                    "status": e["status"],
                })

    if not reports_only:
        (DOCS_L10N / "translation-memory.json").write_text(
            json.dumps({
                "schemaVersion": 3,
                "scope": CATALOG_SCOPE,
                "generatedAt": now_iso,
                "keyCount": len(en_keys),
                "catalogLocales": len(locales_meta),
                "verifiedLocales": None,
                "entries": list(tm_entries.values()),
            }, ensure_ascii=False, indent=2) + "\n",
            encoding="utf-8",
        )

    identities = language_identity_report(ROOT, locales_meta)
    regional_variants = [m["code"] for m in locales_meta if m.get("isRegionalVariant", False)]
    coverage = application_coverage_report(ROOT, identities, len(locales_meta), len(regional_variants), len(en_keys))
    coverage["generatedAt"] = now_iso
    (DOCS_L10N / "application-language-coverage.json").write_text(
        json.dumps(coverage, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )

    (DOCS_L10N / "translation-completeness.json").write_text(
        json.dumps({
            "schemaVersion": 3,
            "scope": CATALOG_SCOPE,
            "generatedAt": now_iso,
            "distinctLanguageIdentities": identities["registeredLanguageIdentityCount"],
            "languageIdentity": identities,
            "regionalVariantsCount": len(regional_variants),
            "catalogLocalesCount": len(completeness_rows),
            "verifiedLocalesCount": None,
            "inheritedRegionalLocalesCount": inherited_count,
            "pendingDiscoveryLocalesCount": len(pending_locales),
            "locales": completeness_rows,
        }, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )

    (DOCS_L10N / "translation-quality-report.json").write_text(
        json.dumps({
            "schemaVersion": 3,
            "scope": CATALOG_SCOPE,
            "generatedAt": now_iso,
            "totalChecked": len(qa_rows),
            "allStructuralChecksPassed": bool(qa_rows) and all(r["structuralPass"] for r in qa_rows),
            "allPassed": None,
            "linguisticReviewStatus": "NOT_TESTED",
            "runtimeVerificationStatus": "NOT_TESTED",
            "locales": qa_rows,
        }, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )

    if not reports_only:
        (DOCS_L10N / "missing-translations.json").write_text(
            json.dumps({
                "schemaVersion": 3,
                "generatedAt": now_iso,
                "sharedCatalogMissingKeys": sum(len(r["missingKeys"]) for r in completeness_rows),
                "applicationSpecificMissingKeys": None,
                "pendingGlobalLocalesCount": len(pending_locales),
                "pendingGlobalLocales": pending_locales,
            }, ensure_ascii=False, indent=2) + "\n",
            encoding="utf-8",
        )

    if not reports_only:
        (DOCS_L10N / "language-pack-manifest.json").write_text(
            json.dumps({
                "schemaVersion": 3,
                "scope": "PACK_INTEGRITY_ONLY",
                "generatedAt": now_iso,
                "packFormat": "json.gz",
                "executableCodeAllowed": False,
                "packCount": len(pack_manifest_entries),
                "packs": pack_manifest_entries,
            }, ensure_ascii=False, indent=2) + "\n",
            encoding="utf-8",
        )

    acceptance = acceptance_report(identities)
    (DOCS_L10N / "localization-acceptance.json").write_text(
        json.dumps(acceptance, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )
    return {
        "structurallyValidLocales": sum(r["structuralPass"] for r in qa_rows),
        "inheritedLocales": inherited_count,
        "pendingLocales": len(pending_locales),
        "packsGenerated": 0 if reports_only else len(pack_manifest_entries),
        "allStructuralChecksPassed": bool(qa_rows) and all(r["structuralPass"] for r in qa_rows),
        "acceptanceStatus": acceptance["status"],
    }


def main() -> int:
    parser = argparse.ArgumentParser(description="Generate scoped structural localization evidence")
    parser.add_argument("--reports-only", action="store_true", help="Refresh coverage/QA/completeness/acceptance without rewriting packs or translation memory")
    args = parser.parse_args()
    res = run_translation_pipeline(reports_only=args.reports_only)
    print(
        f"[translation_engine] STRUCTURAL REPORT — valid_locales={res['structurallyValidLocales']}, "
        f"inherited={res['inheritedLocales']}, pending={res['pendingLocales']}, "
        f"packs={res['packsGenerated']}, structural_pass={res['allStructuralChecksPassed']}, acceptance={res['acceptanceStatus']}"
    )
    return 0 if res["allStructuralChecksPassed"] else 1


if __name__ == "__main__":
    raise SystemExit(main())
