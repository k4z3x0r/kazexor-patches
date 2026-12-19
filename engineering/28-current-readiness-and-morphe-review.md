# Checkpoint 28 — Candidate and runtime readiness

- Date: 2026-12-19 UTC.
- Repository: `k4z3x0r/kazexor-patches`.
- Candidate: `rebuild/v2`, observed HEAD `4d1bd870a93d6c0a7efaa1e6766a5da4706fe5de` before this checkpoint.
- PR: [#347](https://github.com/k4z3x0r/kazexor-patches/pull/347), open, draft, mergeable, no review decision.
- Scope: read-only refresh of PR checks and ADB inventory; static review of candidate patch declarations, tests, catalog, notices and public documentation. No app was installed/launched, and no device data was read.

## Current verification

| Check | Status | Evidence |
|---|---|---|
| PR CI, provenance, release-preparation and documentation jobs | PASS | Current PR check rollup: build/provenance/tests/reproducibility, release preparation, historical records, docs links and CodeQL all SUCCESS. Expected-SHA promotion checks SKIPPED because this is a PR targeting `dev`, not a promotion PR. |
| Patch inventory | PASS | Generated `patches-list.json` advertises 2 experimental patches; both `default=false`. |
| Locket runtime | MANUAL_TEST_REQUIRED | Static transformation lowers only `minResizeWidth/Height` from 110 dp to 48 dp and preserves the initial 2x2 grid. Unit tests exercise XML transformation only. Login, photo sync and real-device launcher behavior are not verified. |
| Zalo runtime | FAIL / BLOCKED | Public docs report the re-signed 26.12.02 candidate exits at startup; this does not establish a patch-specific cause because an unchanged signed control also exited. No source fix is justified. |
| Dedicated test phone | BLOCKED | ADB sees Xiaomi `49d8c506` and `emulator-5554` only. Neither is the user's dedicated phone; neither was modified. |
| Provenance inventory | UNVERIFIED | Candidate audit still reports 2,856 historical file instances UNVERIFIED, 113 preliminary derived instances and 4 SIL table LICENSE_CONFLICT entries. These labels remain pending direct evidence. |
| Historical release assets | PASS for recorded migration | Prior checkpoint records post-verification that release IDs/tags and assets were unchanged by additive description notices. |

## Static code review

- Zalo patch `Sharing.kt` removes one declared share-target only after checking resource IDs, target class, category and MIME types. Its tests verify fail-closed XML transformation and preservation of other declarations; they do not validate resulting Android chooser behavior.
- Locket patch `Widget.kt` changes the two minimum resize dimensions while preserving initial grid metadata. Its tests exercise schema preconditions and the XML result; they do not verify user account, synced photos or device launcher behavior.
- Both patch provenance records remain `UNVERIFIED`; origin remains undetermined. README accurately labels Locket `MANUAL_TEST_REQUIRED` and Zalo `FAIL / BLOCKED`.

## Morphe source review

Reviewed the current official [Morphe license](https://github.com/MorpheApp/morphe-patches/blob/main/LICENSE), [NOTICE](https://github.com/MorpheApp/morphe-patches/blob/main/NOTICE), [contribution guidance](https://github.com/MorpheApp/morphe-patches/blob/main/CONTRIBUTING.md), [template guidance](https://github.com/MorpheApp/morphe-patches-template/blob/main/README.md), and official site. The candidate uses distinct KazeXor branding, identifies compatibility descriptively, retains the upstream Morphe NOTICE, and does not claim endorsement. The current contributor guidance encourages patches for other apps to live in third-party repositories; this does not by itself establish approval, indexing or endorsement.

## Decision and blockers

- Keep PR #347 draft and do not merge or publish v2.0.0.
- No remote branch `main`/`dev`, tag, release asset, signing key, Xiaomi device or existing emulator was modified.
- Resume runtime work when the dedicated test phone is visible in ADB and a verified stock Zalo 26.12.02 APK set/signature is available. Preserve all test outcomes as exact PASS/FAIL/BLOCKED states.


## Live recheck — 2026-12-19 14:27 UTC

- Re-read all GitHub Releases with pagination: **373** releases are present.
- Compared all **322** rows in `history/notice-migration-2026-12-19.jsonl` to current API records by immutable release ID. All tag names and UTF-8 body SHA-256 values match the ledger (`322/322`).
- Compared the affected release's current single MPP asset against `history/assets.jsonl`: name, byte size and GitHub SHA-256 digest match for **322/322** assets.
- Scope limitation: this recheck uses GitHub's API digest and repository inventory; it did not download or independently hash the 322 release files. The prior checkpoint's asset ID/name/size/digest/download-URL fingerprint comparison remains the recorded evidence for those fields.
- No GitHub metadata or release asset was changed during this read-only recheck.

## Issue refresh — 2026-12-19 14:28 UTC

- Paginated issue refresh returned **56 open issues**. Relevant current reports were read with their comments; reporter content is treated as unverified evidence.
- [#348 Locket](https://github.com/k4z3x0r/kazexor-patches/issues/348): reporter says all features fail on Locket `2.6.0 (684)`, Android 16/API 36, bundle `v1.159.0-dev.2`, realme RMX5555, `28/48` applied, `hookHits=29`, and no recorded in-app error. Their reply says all features, but names none and does not state whether the package is cloned. Hook-hit count alone does not prove feature behavior. No patch-specific root cause is established.
- [#329 Locket](https://github.com/k4z3x0r/kazexor-patches/issues/329): the reporter replied that Locket Gold still did not work after the maintainer requested an update. The issue concerns a different feature and patch build from the v2 widget-resize patch; no cause for the v2 candidate is established.
- [#343 Zalo](https://github.com/k4z3x0r/kazexor-patches/issues/343): maintainer says three fixes were merged via PRs #342/#344; two eye-button/contrast symptoms remain open for reporter retest. They are outside the two static XML transformations in v2.
- [#350 Messenger](https://github.com/k4z3x0r/kazexor-patches/issues/350) is outside the current Zalo/Locket scope. Its issue header says `1.159.0`, while embedded diagnostic text says `1.154.0`; this inconsistency is not evidence of a v2 defect.
- No issue comments, closures, or public metadata edits were made. The new report does not justify expanding application scope or making an ungrounded source change.

## Legacy-source cutover diff — 2026-12-19 14:33 UTC

- Compared current candidate to PR base `dev` at `81ef0785e3deccbd193e1d60cc9b2107e59fbc9e` (`origin/dev...HEAD`). The Git diff reports **933 deletions** and **4 additions** under `extensions/`, `shared-ui/`, and `patches/src/`.
- The four added paths are `patches/src/main/kotlin/io/kazexor/Sharing.kt`, `Widget.kt`, Morphe's catalog generator, and `patches/src/test/kotlin/io/kazexor/ResourceTest.kt`.
- The complete diff includes 434 exact-content renames. Their destination extensions are 274 `.md`, 153 `.json`, 5 `.tsv`, and 2 `.yaml`; none is Java, Kotlin, XML, native source, bytecode, or a patch bundle. Thus no tracked implementation source was carried into the history archive as a verbatim rename. This check cannot establish that the new code has no transformed resemblance; provenance stays marked according to its evidence.
- CodeQL Java/Kotlin initially failed on run `50499063232` because Maven Central returned HTTP 429 while resolving `com.google.guava:guava:33.8.0-jre`. Re-ran only the failed CodeQL Java/Kotlin job; it succeeded on the same commit. No source changes were made to bypass the check.

## Full release inventory recheck — 2026-12-19 14:41 UTC

- Extended the read-only GitHub API comparison from the 322 updated releases to all current releases. Current API has **373** releases; `corrections.jsonl` has 373 rows and `assets.jsonl` has 373 rows.
- All **373/373** current release IDs match the tag-to-ID correction inventory.
- All **373/373** current releases have one MPP asset whose name, size and GitHub SHA-256 digest match `history/assets.jsonl`; zero mismatches.
- This compares current API metadata/digests to the captured inventory. It does not redownload or independently recompute the SHA-256 of every release asset.
- Current host ADB inventory now shows only `emulator-5554`; neither the primary Xiaomi nor dedicated Locket phone is connected. No device operations were attempted.
