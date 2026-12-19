# Engineering Checkpoint — Zalo signature and repackage investigation

- **Date:** 2026-12-19
- **Branch:** `rebuild/v2` at `fe551207b117cae287d352eb66b9eb1c6b67d2cb` before this checkpoint.
- **Scope:** Determine whether a supported Morphe API can remedy Zalo 26.12.02's exit after signing, without speculative DEX modifications or publishing an unstable APK.

## Verified evidence

- The paired API 35 run used the same clean, non-root Pixel 6 AVD: stock split APKs launched and stayed foreground in all 3 samples; an otherwise unmodified set that was only aligned and re-signed exited in all 3 samples with `EXIT_SELF`, status `0`, and `UNKNOWN` subreason. There were no old exit records between variants. The test records contain no raw logs.
- The API 34 run showed stock PASS, re-signed control FAIL in one sample (2/3), and the experimental resource-patched output FAIL stability criteria (3/3 foreground samples plus 16 `EXIT_SELF` records). This is evidence that re-signing/packaging is sufficient to reproduce a failure; it does not identify a specific self-signature check or establish a patchable cause.
- The only two v2 patches remain resource-only edits (`sharing_shortcut.xml`, `locket_widget_info.xml`). They contain no Zalo runtime or signature-verification hook.
- Official Morphe issue [#144](https://github.com/MorpheApp/morphe-patcher/issues/144) and merged [PR #145](https://github.com/MorpheApp/morphe-patcher/pull/145) document an API exposing the input APK's certificate metadata, motivated in part by apps that inspect their own certificate. This capability could inform a specifically evidenced compatibility patch, but its existence does not establish that Zalo uses such a check or that changing a check is justified here.
- Morphe Patcher 2.9 documentation describes `retainOriginalV2Signature()` as raising the minimum supported API to 28. That is not evidence that the output app can retain a valid original APK signature after its contents are modified, and it does not resolve the unknown exit cause.

## Decision and status

- Do not modify DEX, emulate Zalo's signing identity, suppress a guessed exit path, or try further XML/resource transformations. The current evidence does not identify a root cause to fix.
- Keep Zalo 26.12.02 **BLOCKED** for release. No patched app should be described as startup-stable based on current evidence.
- No APK was built, installed, or tested on a personal phone during this investigation. No private account data or raw device logs were collected.

## Evidence for a future safe diagnosis

A future attempt may proceed only from additional authorized evidence that names an observable failing behavior or check and a narrow functional requirement. Preserve the existing stock-versus-control AVD protocol. Any proposed change must first show how it affects that verified failure, then pass Morphe validation, clean API 34/35 stock/control/patch comparisons, and the existing manual feature acceptance criteria. Otherwise retain the release block.

## Validation in this checkpoint

- Gradle `:patches:test :patches:check :patches:buildAndroid`: **PASS** (patch tests were up to date; Android API check ran; bundle build succeeded).
- `python scripts/test_gate.py`: **PASS**, 77 tests.
- `python scripts/provenance_attribution_gate.py --strict`: **PASS**, source inventory, attribution, catalog, compiled tests, and evidence checks; recorded MPP SHA-256 `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`.
- `python scripts/dependency_evidence.py`: **PASS**, 229 components and 398 pinned files.
- `python scripts/provenance_attribution_gate.py --strict --release`: **BLOCKED**. The current built MPP hash differs from the MPP hash in approved test evidence (`ae4e7806a24d7bee01688b311cd717d2c475cf1e8914bd0f2fbb1707ed6db914` vs. `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`). The newly built binary therefore has no matching stock validation record. Do not replace the recorded hash or describe it as release-tested.
- Physical-device acceptance and per-feature interaction checks: **MANUAL_TEST_REQUIRED**. No patched APK was installed on a device.

## Current-candidate follow-up — 2026-12-19

- The hash mismatch above records a separate build output from that investigation worktree, not the current integrated candidate. Re-running `python scripts/provenance_attribution_gate.py --strict --release` from the current `rebuild/v2` candidate validates MPP SHA-256 `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`, matching its recorded stock-validation evidence.
- The current release gate still returns a nonzero result because runtime acceptance is incomplete: Zalo API 34, Zalo API 35 signed control, Zalo launch, Zalo feature and Locket feature are respectively `FAIL`, `FAIL`, `FAIL`, `BLOCKED` and `MANUAL_TEST_REQUIRED`. The hash mismatch is no longer the current candidate's blocker; the runtime findings remain.
- See [checkpoint 18](18-zalo-static-signature-paths.md) for the subsequent static call-path review. It does not resolve those runtime failures.
