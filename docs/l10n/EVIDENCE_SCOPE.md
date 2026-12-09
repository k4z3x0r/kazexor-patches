# Localization evidence boundaries

The structural gate checks shared catalog key parity, nonempty values, placeholders,
control characters, declared RTL metadata, generator drift, JSON deliverables and pack hashes.
Its PASS does not establish complete application translations, translation accuracy,
linguistic review, installed distribution, language switching, rendering or host isolation.

Run the separate acceptance requirement with:

```sh
python scripts/localization_quality_gate.py --root . --strict --acceptance
```

This command currently returns FAIL with acceptance INCOMPLETE, even when structural
checks pass. Complete per-application string inventories, contextual language review,
exact-artifact offline tests and the application-by-language runtime matrix are missing.
Unknown dimensions are `null` or `NOT_TESTED`; they must not be treated as success.
The existing default structural gate remains available for source-only CI.

The frozen source baseline `6d0eb59a` contains 248 catalogs with 204 shared keys each.
The cached IANA registry recognizes 221 declared language identities. `ber` is a
collection ("Berber languages"), so `ber-Latn` remains available for provenance review
but is excluded from that identity count. Its aliases and actual translation language
need research; no resource was relabeled, deleted or translated by this correction.
Registered identity counts are not counts of fully verified translations.

The legacy bilingual/trilingual selectors used by 46 modules now translate an exact
English string when it matches one unique value in the shared 204-key catalog; ambiguous,
app-specific, dynamic, or otherwise unmatched strings keep their English fallback. Gmail's
feature titles, descriptions, and selector-backed labels use the same path. This improves
common UI strings without making uncatalogued application copy complete. The 204-key
shared denominator still does not cover every extension string, and selector coverage does
not establish linguistic quality, per-application completeness, or runtime locale behavior.

Refresh current evidence without rewriting language packs or the historical translation
memory using:

```sh
python scripts/universal_translation_engine.py --reports-only
python scripts/localization_quality_gate.py --root . --strict
```

The refreshed coverage, quality, completeness and acceptance reports use scoped status
fields; catalog rows and language identity evidence include source SHA-256 digests.
Historical `VERIFIED` fields in other registries or translation memory, and the generated
Java catalog's legacy 222 count, are superseded as acceptance claims by
`localization-acceptance.json`. Runtime count metadata, all application strings and genuine
acceptance remain unfinished work. A full future translation-engine run writes only
STRUCTURALLY_VALID memory entries until actual linguistic evidence exists.
