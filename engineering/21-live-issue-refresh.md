# Engineering Checkpoint — Live issue and candidate refresh

- Date: 2026-12-19 UTC
- Candidate: `rebuild/v2` at `d9898c9d6fc9a3a0084a1a6ec53a4f0a4a98f27a`
- PR: [#347](https://github.com/k4z3x0r/kazexor-patches/pull/347), draft to `dev`
- Scope: read the current issue reports, relevant comments, merged Zalo fixes, PR checks and connected-device inventory. No application source or user data was changed or inspected.

## Issue refresh

- **#343 (Zalo 26.12.02): OPEN.** PR #342 (merged 2026-12-18) and #344 (merged 2026-12-19) address three reported symptoms according to the maintainer's comment: message translation/mark controls, long-press conversation menu, and search monogram. The two eye controls and dark icon contrast remain under verification; the reporter was asked to retest on `dev`. The issue is not closed, and the v2 candidate does not contain the removed legacy chat hooks.
- **#348 (Locket 2.6.0, Android 16/API 36): OPEN.** The report records 28/48 applied patches and `hookHits=29`, with no Aurora Diagnostics error. It has no reproduction steps, names of failing features, or comments. Root cause and applicability to v2 are unverified; the report concerns the legacy `1.159.0-dev.2` bundle, whereas v2 changes only the widget resource.
- **#329 (Locket 2.6.0, Android 13/API 33): OPEN.** The reporter said the failure persisted after the maintainer's request to update and retry. The follow-up still lacks diagnostic errors or feature-specific reproduction details. It remains unresolved and is not evidence that the v2 widget resize resource fixes other Locket features.
- **#349 (Cloudflare 1.1.1.1, Android 17/API 37): OPEN.** The current report has no reproduction steps or error excerpt and is outside the selected Zalo/Locket rebuild scope. Retain it in the community queue; do not infer impact on this candidate.

The repository's current open issue inventory was refreshed with pagination (`gh issue list --state open --limit 1000`). No issue was closed or replied to.

## Candidate and remote checks

- PR #347 remains **OPEN / DRAFT / CLEAN**, with no reviews or comments. Its current checks pass: build/provenance/tests/reproducibility, documentation links, release preparation, historical records, and CodeQL (Actions, Java/Kotlin, Python). The expected-SHA promotion job is skipped because the PR targets `dev`.
- The 322 historical release-description notices were already applied in the separate, verified metadata migration recorded in [checkpoint 20](20-historical-notice-migration-applied.md). That operation changed description text only; the 373 release records remained and all 322 asset fingerprints were verified unchanged. This checkpoint makes no additional public metadata changes.

## Device and release gates

- ADB lists only the primary Xiaomi `22081212G` and `emulator-5554`; neither is the promised dedicated physical test phone. Neither was used for this refresh. The Android SDK platform-tools path resolves, so this is an actual device-inventory result rather than a missing-ADB result.
- Locket's documented Pixel Launcher emulator comparison is useful resource-level evidence, but account-backed image upload, image crop, widget refresh after sign-in and dedicated physical-device acceptance remain **MANUAL_TEST_REQUIRED / REAL_DEVICE_TEST_REQUIRED**.
- Zalo 26.12.02 still exits after signing/repackaging, including an unchanged re-signed control on API 35. Static `System.exit(0)` findings and filtered logs do not establish the cause. Do not add speculative hooks or clear the release gate.
- Do not merge or publish v2.0.0 until review, both app-specific runtime gates, required device acceptance, and the release checks pass.

## Next action

Reproduce #348 only with the reporter's exact patch selection and a lawful stock APK/build when supplied; otherwise leave its cause **BLOCKED**. Complete isolated Locket sign-in/widget acceptance only after the dedicated test phone appears. Continue Zalo investigation only when new evidence identifies a reproducible callsite or packaging difference. Keep PR #347 as draft until review and runtime gates are satisfied.
