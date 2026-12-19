# Engineering Checkpoint — Root cutover validation

- Date: 2026-12-19
- Branch: `codex/v2-root-cutover`
- Base integration revision: `fe551207`
- Status: local candidate; no commit, push, pull request, or release publication.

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
- `python scripts/check_docs.py --online`: **PASS**, 61 external HTTPS destinations.
- `python scripts/verify_dex.py .../build-tools/36.0.0/dexdump.exe`: **PASS**, 14 classes and mutation/corruption checks.
- `python scripts/test_npm_security_gate.py`: **PASS**, 2 tests; `python scripts/npm_security_gate.py`: **PASS**, no reported vulnerabilities.
- `python engineering/v2/prepare_test.py`: **PASS**, isolated release preparation, exact reproducible MPP bytes, strict provenance and ephemeral Morphe signing verification.
- `python scripts/provenance_attribution_gate.py --strict --release`: **BLOCKED** by recorded runtime evidence: Zalo fails launch on API 34 and API 35 after signing/repackaging (including the unchanged re-signed control); Locket's feature still requires manual acceptance testing. These results are not represented as product-feature passes.
- Physical-device feature acceptance: **MANUAL_TEST_REQUIRED**. No personal phone was connected during this validation.

## Release and migration status

- Do not publish v2.0.0 while the release gate reports runtime blockers.
- Zalo's exit cause remains unidentified; no guessed DEX hook or signature bypass was introduced.
- Historical tags and releases remain intact. The preview for 322 historical description corrections remains local and unapplied.
- Draft PR [#346](https://github.com/k4z3x0r/kazexor-patches/pull/346) targets `dev`. Its first remote CI run found three integration issues (Unix wrapper mode, missing history in the preparation checkout, and a stale `v2/` archive path) plus an advisory URL redirect. Those fixes passed local checks, including the full release-preparation/signing rehearsal. The branch has now been merged normally with `origin/dev` at `44bcdff6`; conflicts were resolved in favor of the v2 catalog/README and intentional removal of 1.x issue forms and Zalo hook sources. Recheck the new PR merge status and remote CI after pushing the merge commit.
- On PR head `d44a9fce885560ce0965861317ebc7b6bd3541cf`, GitHub reported **PASS** for build/provenance/tests/reproducibility, safe release-preparation exercise, historical provenance, online documentation links, CodeQL actions/Java-Kotlin/Python and CodeQL. PR state was **OPEN, DRAFT, CLEAN**. The expected-head promotion gate was correctly skipped because this PR targets `dev`, not `main`. These CI checks do not change the runtime release blocker.
- Next work: diagnose Zalo only from new authorized implementation-level evidence; identify the isolated test phone without touching the known primary device; resolve PR #346 against the latest `dev`, pass remote CI, and review the complete diff. Keep v2.0.0 blocked until runtime acceptance passes.
