# Checkpoint — Zalo API 35 clean AVD reproduction

- **Date:** 2026-12-19 UTC
- **AVD:** `xor-api35-zalo-clean-repro`, emulator serial `emulator-5556`, Google Play Android 15 API 35, user build (`ro.debuggable=0`), x86_64 with ARM64 native translation.
- **Scope:** Recheck the exact stock split set against the re-signed, unchanged control on a newly created AVD. No personal device, account, or existing emulator was used.

## Results

After a 30-second post-install settle, the official stock Zalo 26.12.02 split set remained running and foreground at 3, 7, and 15 seconds. The exit-info query had no Zalo exit record (**PASS**).

On the same clean AVD, the re-signed unmodified control was tested after removing the stock package and waiting 30 seconds. It was absent from the foreground and process list at 3, 7, and 15 seconds. Android recorded `EXIT_SELF`, status 0, subreason `UNKNOWN` (**FAIL**). Its PID-scoped log showed `System.exit called, status: 0`; no Java fatal exception or Zalo stack trace was observed. The `Entry not found` warnings followed missing split `.dm` optimization-metadata probes; their causal role is unknown.

The source-to-artifact comparison confirms the control identity: against official stock, `control.apk` SHA-256 `0f0b01ca6a19d54eba735e666fe22d1e4c8fdba9d693fe7e410814ded5c1e90c` has **zero changed payload entries**. Only signing metadata differs; its test certificate SHA-256 is `5bf0dfb1e337b63a616294f82ffe68d6c6b96e6e5cf05898b4c11b449c03e4c7`. By contrast, `base.apk` SHA-256 `9775ca215ab1430bd4fc2fe1324517a75f6c888942e1b42dad49bcbc05fdaac5` contains the single XML change `res/xml/sharing_shortcut.xml`.

The machine-readable sample and artifact record is [zalo-api35-clean-repro.json](zalo-api35-clean-repro.json). This result independently reproduces the stock-versus-signing difference on a fresh AVD. It does not establish the internal mechanism, and it does not justify a guessed hook or a patch that bypasses app integrity checks. Keep the Zalo release gate blocked pending a supported diagnosis and runtime acceptance.

## Candidate validation

- `engineering/v2/prepare_test.py --index`: **PASS**, prepared and validated MPP SHA-256 `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`; Morphe plugin/Patcher signing test passed.
- `scripts/test_gate.py`: **PASS**, 77 tests.
- `scripts/provenance_attribution_gate.py --strict`: **PASS**.
- `scripts/check_docs.py`: **PASS**, 37 Markdown files and generated catalog.
- This Windows checkout materializes `LICENSE` with CRLF while the verified MPP embeds its LF Git blob. For the byte-comparison checks only, the working copy was temporarily normalized to LF and restored byte-for-byte afterward. No license or release hash was changed.

## Device boundary

- The user’s Xiaomi 22081212G remains untouched.
- The pre-existing emulator `emulator-5554` remains untouched.
- The user's separate physical test phone was not connected to this host during the run.
