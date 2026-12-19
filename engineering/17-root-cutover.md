# Engineering Checkpoint — Root cutover validation

- Date: 2026-12-19
- Integration branch: `rebuild/v2`
- Base integration revision: `fe551207`; current candidate: `380e11a4`
- Status: pushed to the existing repository's `rebuild/v2`; PR #347 is open as a draft to `dev`. No production release has been published.

## Work completed

- Prepared the v2 source tree at repository root in an isolated worktree. Historical 1.x code and records are preserved under `engineering/archive/legacy-1x/`.
- Kept the two current resource patches and the candidate build, provenance, documentation, release, and CI workflows in review scope.
- Excluded local `node_modules/` from Git and from production provenance source scans. Updated the provenance regression-test fixture so it also excludes dependency installs when making temporary audit copies.
- Added no source changes to the primary `zaxor-patches` checkout; its two existing Photos edits and Zalo diagnostic checkpoint remain untouched.
- No historical GitHub release descriptions or assets were changed. The proposed 322-description SIL/provenance notice migration remains unapplied pending a clear owner instruction.

## Fresh verification

- `npm test`: **PASS**, 8 tests.
- `python scripts/test_gate.py`: **PASS**, 77 tests.
- `gradlew.bat clean :patches:test :patches:check :patches:buildAndroid --no-daemon --no-build-cache --dependency-verification strict`, with `JAVA_TOOL_OPTIONS=-Duser.timezone=UTC`: **PASS**, all 10 tasks executed.
- `python scripts/check_docs.py`: **PASS**, 33 Markdown documents and generated catalog.
- `python scripts/provenance_attribution_gate.py --strict`: **PASS**, 229 dependency components, 398 pinned files; validated MPP SHA-256 `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`.
- PyYAML parsing of `.github/workflows/*.yml`: **PASS**, 6 workflow files.
- `python scripts/check_docs.py --online`: **PASS**, 62 external HTTPS destinations.
- `python scripts/verify_dex.py .../build-tools/36.0.0/dexdump.exe`: **PASS**, 14 classes and mutation/corruption checks.
- `python scripts/test_npm_security_gate.py`: **PASS**, 2 tests; `python scripts/npm_security_gate.py`: **PASS**, no reported vulnerabilities.
- `python engineering/v2/prepare_test.py`: **PASS**, isolated release preparation, exact reproducible MPP bytes, strict provenance and ephemeral Morphe signing verification.
- `python scripts/provenance_attribution_gate.py --strict --release`: **BLOCKED** by recorded runtime evidence: Zalo fails launch on API 34 and API 35 after signing/repackaging (including the unchanged re-signed control); Locket's feature still requires manual acceptance testing. These results are not represented as product-feature passes.
- Physical-device feature acceptance: **MANUAL_TEST_REQUIRED**. A Xiaomi 22081212G and an AVD were visible to ADB. Existing evidence identifies the Xiaomi as the primary phone with personal app data, so it was not modified; no other dedicated test phone was identifiable from the connected devices.

## Release and migration status

- Do not publish v2.0.0 while the release gate reports runtime blockers.
- Zalo's exit cause remains unidentified; no guessed DEX hook or signature bypass was introduced.
- Historical tags and releases remain intact. The preview for 322 historical description corrections remains local and unapplied.
- Draft PR [#347](https://github.com/k4z3x0r/kazexor-patches/pull/347) targets `dev` from `rebuild/v2`. PR #346 from the temporary `codex/` branch was closed as superseded. The candidate was merged normally with `origin/dev` at `44bcdff6`; conflicts were resolved in favor of the v2 catalog/README and intentional removal of 1.x issue forms and Zalo hook sources.
- On candidate head `380e11a4ac51a427488b13d0c2effec64c56e61f`, GitHub PR CI **PASS**: build/provenance/tests/reproducibility, release preparation, history, docs and CodeQL (actions, Java/Kotlin and Python). A separate push-triggered preparation job hit Maven Central HTTP 429 once; rerun passed. PR state: **OPEN, DRAFT, CLEAN**. The expected-head promotion gate was correctly skipped because this PR targets `dev`, not `main`. These checks do not change the runtime release blocker.
- Next work: diagnose Zalo only from new authorized implementation-level evidence; identify the isolated test phone without touching the known primary device; continue review of PR #347. Keep v2.0.0 blocked until runtime acceptance passes.

## Follow-up verification — 2026-12-19

- Rechecked PR #347 after the push-triggered workflow completed. Run `50465213149` concluded **success**; its build/provenance/reproducibility, documentation links, release-preparation, and historical-record jobs passed. PR checks now also show CodeQL for Actions, Java/Kotlin and Python passing, with the separate pull-request build and release-preparation runs passing. The expected-SHA promotion job was skipped because this is a `rebuild/v2` → `dev` review, not a `dev` → `main` promotion.
- PR #347 remains **OPEN / DRAFT / CLEAN**, targeting `dev`; no merge or release publication occurred in this follow-up.
- Rechecked connected ADB devices using the repository's installed Android SDK. Only Xiaomi 22081212G (`49d8c506`) and `emulator-5554` are connected. No separate test phone is identifiable. The Xiaomi remains classified as the owner's primary phone and was not modified; physical-device acceptance remains **REAL_DEVICE_TEST_REQUIRED**.
- The historical SIL/provenance notice proposal still covers 322 release descriptions. It was not applied because the latest reply did not specify whether to make those public metadata changes. Existing descriptions, tags and release assets remain unchanged.
- Official Morphe pages were rechecked on 2026-12-19. Their public contribution guidance says third-party patches for other apps are encouraged in third-party repositories; the published Morphe notice calls for preserving its notice and identifies GPLv3 sections 7(b) and 7(c). The candidate's independent-project wording and preserved Morphe notice remain aligned with that public material; this is not an endorsement or approval by Morphe.
- Release status is unchanged: candidate CI is green, but Zalo's launch failure on API 34/35 and missing isolated-phone/Locket acceptance evidence still block v2.0.0 publication.
- A follow-up static review of the exact Zalo DEX-preserving candidate found only SDK/caller-identity certificate paths, with no verified self-certificate cause; see [checkpoint 18](18-zalo-static-signature-paths.md). This narrows the investigation but does not clear the runtime release block.
- Candidate CI for `rebuild/v2` SHA `e278efe07b628bceec8e4589ba643a63b642e27f` passed build/provenance/tests/reproducibility, release preparation, historical-record, documentation-link and CodeQL checks. PR #347 remains **OPEN / DRAFT / CLEAN**; no branch promotion or release occurred.

## Correction — historical notice migration

The statements above that the 322-description notice proposal remained unapplied describe an earlier checkpoint and are superseded. On 2026-12-19 UTC, the validated notices were added to 322 existing GitHub Release descriptions; the post-update API read confirmed all 373 releases remained, all 322 description hashes matched the expected results, and all 322 asset fingerprints were unchanged. No tags, binaries, or release records were deleted, moved, or replaced. See [checkpoint 20](20-historical-notice-migration-applied.md) and its per-release ledger for the verified scope and evidence.

The current release blockers are unchanged: Zalo 26.12.02 still self-exits after signing/repackaging on API 34/35, with the cause unidentified, and Locket still needs isolated physical-device acceptance. The latest read-only ADB inventory found only the known primary phone and pre-existing emulator; neither was used. PR #347 remains open as a draft to `dev`; no merge, promotion, or v2.0.0 publication occurred.
