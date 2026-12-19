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
- `python scripts/provenance_attribution_gate.py --strict --release`: **BLOCKED** by recorded runtime evidence: Zalo fails launch on API 34 and API 35 after signing/repackaging (including the unchanged re-signed control); Locket's feature still requires manual acceptance testing. These results are not represented as product-feature passes.
- Physical-device feature acceptance: **MANUAL_TEST_REQUIRED**. No personal phone was connected during this validation.

## Release and migration status

- Do not publish v2.0.0 while the release gate reports runtime blockers.
- Zalo's exit cause remains unidentified; no guessed DEX hook or signature bypass was introduced.
- Historical tags and releases remain intact. The preview for 322 historical description corrections remains local and unapplied.
- Next work: diagnose Zalo only from new authorized implementation-level evidence; run Locket feature acceptance on the user's isolated test phone; complete a full candidate diff/review, verify the remote branch and protection state, then prepare a draft PR targeting `dev`.
