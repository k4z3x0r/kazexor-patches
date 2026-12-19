# Engineering Checkpoint — Historical notice preview and v2 candidate review

- Date: 2026-12-19
- Candidate branch: `rebuild/v2`
- Candidate HEAD reviewed: `434682459a668109094c713038be010a921df640`
- PR: [#347](https://github.com/k4z3x0r/kazexor-patches/pull/347), draft to `dev`
- Scope: refresh remote verification, validate the prepared historical-description proposal against the live release inventory, and inspect the two active patch declarations. No release description or asset was changed.

## Current public state

- Paginated GitHub issue inventory was refreshed before this review.
- PR #347 is **OPEN / DRAFT / CLEAN**, with no review or comment returned by the current PR query.
- GitHub Actions for HEAD `434682459a668109094c713038be010a921df640` passed build/provenance/tests/reproducibility, documentation links, release-preparation and historical-record checks, plus CodeQL for Actions, Java/Kotlin and Python. The expected-SHA promotion job was skipped because this PR targets `dev`.
- The repository has 378 Git tags and 373 GitHub Releases; these inventories are distinct.

## Historical description proposal verification

- The local archive `audit/preview-notices-16.zip` has 322 `before/` and 322 `proposed/` descriptions with matching tag sets.
- The proposal set covers the union of 289 SIL data notices and 64 provenance notices, with 31 overlapping releases (289 + 64 - 31 = 322).
- Read-only comparison against the current paginated GitHub Releases API found 373 live releases, zero proposal tags missing from the live inventory, and zero stale `before/` descriptions among the 322 proposed edits.
- Preview SHA-256: `34627cec9f14ab8f439dca891c33da3ad83d8197f81bbe23f8c864a3b7eb4d7a`.
- Existing descriptions, tags and binary assets remain unchanged. The preview has not been applied.

## Candidate patch review

- The active distributable declares two ARM64 resource patches: Zalo 26.12.02 removes one narrowly validated conversation-sharing shortcut declaration; Locket 2.6.0 lowers both widget resize floors from 110 dp to 48 dp while retaining the initial 2×2 grid and normal minimum dimensions.
- Both are static resource modifications, marked experimental and `default = false`. Their strict resource preconditions and unit tests are present in `patches/src/main/kotlin/io/kazexor/Sharing.kt`, `patches/src/main/kotlin/io/kazexor/Widget.kt`, and `patches/src/test/kotlin/io/kazexor/ResourceTest.kt`.
- This source review does not establish runtime behavior on a target device.

## Runtime and device status

- The documented release gate remains **BLOCKED**: Zalo 26.12.02 exits after signing/repackaging on API 34 and 35, including the unchanged re-signed control; the cause is unverified.
- Locket acceptance remains **MANUAL_TEST_REQUIRED**. ADB lists the owner's primary Xiaomi `22081212G` and `emulator-5554`; no dedicated physical test phone is currently connected. The Xiaomi was not modified.
- ADB reports an installed Zalo 26.12.02 package on the API 35 emulator. This checkpoint did not launch, update, uninstall, or inspect its app data.
- Do not merge or publish v2.0.0 until the runtime and device acceptance blockers pass, the PR receives review, and the release gates are rechecked.
