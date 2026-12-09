"""Evidence boundaries for localization reports; no runtime or linguistic claims inferred."""
from __future__ import annotations

import hashlib
import pathlib
from typing import Any, Iterable


STRUCTURAL_SCOPE = "SHARED_CATALOG_STRUCTURE_AND_PACK_INTEGRITY"
CATALOG_SCOPE = "SHARED_CATALOG_STRUCTURE"
ACCEPTANCE_SCOPE = "ALL_APPLICATION_PATCH_SETTINGS"


def language_identity_report(root: pathlib.Path, locales: Iterable[dict[str, Any]]) -> dict[str, Any]:
    """Count registered language identities, excluding collections and unresolved IDs.

    IANA identity is not proof that a translation is in that language. Preserve ambiguous
    catalogs for provenance review rather than guessing another language or deleting them.
    """
    registry = root / "docs/l10n/cache/iana_subtag_registry.txt"
    records: dict[str, dict[str, str]] = {}
    if registry.is_file():
        for block in registry.read_text(encoding="utf-8").split("%%"):
            fields: dict[str, str] = {}
            for line in block.splitlines():
                if not line.startswith(" ") and ": " in line:
                    key, value = line.split(": ", 1)
                    fields.setdefault(key, value)
            if fields.get("Type") == "language" and fields.get("Subtag"):
                records[fields["Subtag"].lower()] = fields

    declared = sorted({str(m.get("distinctLanguage") or m["code"].split("-")[0]).lower()
                       for m in locales})
    counted: set[str] = set()
    excluded: list[dict[str, str]] = []
    for code in declared:
        record = records.get(code)
        if record is None:
            excluded.append({"language": code, "reason": "UNRESOLVED_IANA_LANGUAGE_IDENTITY"})
        elif record.get("Scope") == "collection":
            excluded.append({"language": code, "reason": "IANA_COLLECTION_REQUIRES_LANGUAGE_IDENTIFICATION"})
        elif record.get("Deprecated"):
            # A replacement is an identity hint, not evidence about the catalog's language.
            excluded.append({"language": code, "reason": "DEPRECATED_IDENTITY_REQUIRES_PROVENANCE_REVIEW"})
        else:
            counted.add(code)
    return {
        "source": "docs/l10n/cache/iana_subtag_registry.txt",
        "registryAvailable": registry.is_file(),
        "registrySha256": hashlib.sha256(registry.read_bytes()).hexdigest() if registry.is_file() else None,
        "declaredDistinctLanguageIds": len(declared),
        "registeredLanguageIdentityCount": len(counted),
        "registeredLanguageIds": sorted(counted),
        "excludedIdentities": excluded,
        "translationLanguageIdentityVerified": None,
    }


def application_coverage_report(root: pathlib.Path, identities: dict[str, Any],
                                locale_count: int, variant_count: int, key_count: int) -> dict[str, Any]:
    """Describe shared catalog availability without inventing application acceptance."""
    apps_dir = root / "extensions"
    apps = sorted(p.name for p in apps_dir.iterdir()
                  if p.is_dir() and (p / "build.gradle.kts").is_file() and p.name != "maps-car")
    return {
        "schemaVersion": 3,
        "scope": "SHARED_CATALOG_AVAILABILITY_ONLY",
        "sharedLocalizationEngine": "app.zaxor.aurora.AuroraGlobalStrings",
        "distinctLanguageIdentities": identities["registeredLanguageIdentityCount"],
        "distinctLanguagesVerified": None,
        "regionalVariants": variant_count,
        "sharedCatalogLocales": locale_count,
        "sharedKeysPerLocale": key_count,
        "applicationsCount": len(apps),
        "applications": [{
            "app": app,
            "sharedCatalogLocales": locale_count,
            "sharedKeysPerLocale": key_count,
            "requiredApplicationKeys": None,
            "keyCompleteness": None,
            "offlineBundled": None,
            "patchSettingsOnlyIsolation": None,
            "oneTapViEnQuickSwitch": None,
            "linguisticReviewStatus": "NOT_TESTED",
            "runtimeLocaleMatrixStatus": "NOT_TESTED",
            "status": "NOT_TESTED",
        } for app in apps],
    }


def acceptance_report(identities: dict[str, Any]) -> dict[str, Any]:
    """Fail closed: source/schema checks cannot establish all-application acceptance.

    No producer currently ingests complete per-application, linguistic and device evidence.
    Keep those dimensions unknown until such evidence is supplied and validated.
    """
    return {
        "schemaVersion": 1,
        "scope": ACCEPTANCE_SCOPE,
        "status": "INCOMPLETE",
        "minimumDistinctLanguagesRequired": 200,
        "registeredLanguageIdentityCount": identities["registeredLanguageIdentityCount"],
        "fullyVerifiedDistinctLanguages": None,
        "languageIdentity": identities,
        "requirements": {
            "completeApplicationStringCoverage": "NOT_TESTED",
            "contextualLinguisticReview": "NOT_TESTED",
            "applicationByLanguageRuntimeMatrix": "NOT_TESTED",
            "exactArtifactOfflineDistribution": "NOT_TESTED",
            "hostLanguageIsolation": "NOT_TESTED",
            "oneTapSwitchingAndStatePreservation": "NOT_TESTED",
            "rtlAndFontRendering": "NOT_TESTED",
        },
        "blockers": [
            "Shared catalog key parity does not cover application-specific labels and descriptions.",
            "Structural checks do not establish translation meaning or contextual linguistic review.",
            "Complete application-by-language acceptance evidence has not been ingested and validated.",
        ],
        "legacyReports": "Historical VERIFIED labels and catalog hashes are not acceptance evidence.",
    }
