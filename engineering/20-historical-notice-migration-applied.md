# Engineering Checkpoint — Historical release notice migration

- Date: 2026-12-19 UTC
- Repository: `k4z3x0r/kazexor-patches`
- Scope: apply the validated second-wave historical notices to existing GitHub Release descriptions. No release, tag, source branch, or binary asset was created, deleted, moved, or replaced.

## Changes applied

- Added notice lines to **322 of 373** current GitHub Release descriptions: 33 AUTH-only, 258 SIL-only, and 31 with both notices. The other 51 release descriptions were outside this proposal.
- Before editing, the full release inventory and all 322 live description bodies were compared to the preview. Every tag existed, every base body matched exactly, and a line-level diff verified insertions only; no existing text was removed or replaced.
- Each release was checked again immediately before its update. Only the GitHub Release `body` field was sent to the API.
- The notices record attribution/provenance corrections and the historical presence of ISO 639-3 source data where the per-tag evidence indicated it. They explicitly do not make a finding about the contents of each individual binary release.

## Post-update verification

- Refetched all GitHub Releases after the updates: **373** remained, and all 322 changed descriptions matched their expected SHA-256 values.
- Verified all 322 release IDs and tags still matched the pre-update inventory.
- Compared asset fingerprints (asset IDs, names, sizes, digests and download URLs) before and after: **322/322 unchanged**.
- The exact before/proposed text archive is `engineering/v2/history/notice-migration-2026-12-19-source.zip`, SHA-256 `34627cec9f14ab8f439dca891c33da3ad83d8197f81bbe23f8c864a3b7eb4d7a`.
- `engineering/v2/history/notice-migration-2026-12-19.jsonl` records each tag, GitHub Release ID, before/after description SHA-256 and asset fingerprint. A fresh API read verified all 322 ledger rows against the live descriptions.

## Remaining release blockers

- This historical metadata migration does not clear the v2.0.0 runtime gate. Zalo 26.12.02 still exits after signing/repackaging on API 34/35, including the unchanged re-signed control; the cause remains unknown.
- Locket physical-device acceptance remains **MANUAL_TEST_REQUIRED**; no dedicated test phone is connected. The known primary Xiaomi was not modified.
- PR #347 remains an open draft to `dev`. No merge or v2.0.0 publication occurred as part of this migration.
