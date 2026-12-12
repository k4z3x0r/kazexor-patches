# KAZEXOR TITAN — Next Actions

Updated: 2026-12-12T02:50:00Z

1. **Supply Authorized Stock Locket `2.2.3` APK** into `~/.kazexor/apk-corpus/` (outside Git) and run Morphe CLI `--validate` + `dexdump -c` + `apksigner verify` + `art_verify_gate.py` + live physical-device retest of `BUG-LOCKET-01..07` and `BUG-LOCKET-09` (including `10 s` cap UI parity in `LocketOptionPickerDialog` and `LocketNative223ConfigBridge`).
2. **Verify Published `dev` Pre-Release & Automatic `dev -> main` PR**: Confirm `.github/workflows/ci.yml`, `.github/workflows/release.yml` (`.mpp` asset SHA-256 + attestation), and `.github/workflows/open_pull_request.yml` without merging `dev -> main`.
3. **Follow Up on Community GitHub Issues** with exact published `dev` pre-release links & SHA-256:
   - Close or confirm `#77` (reporter `@ahgm0` already confirmed working on `2026-12-12T01:43:23Z`).
   - Request verification on `#102` (Zalo PopoverView hold-to-scroll fix `f1738830`), `#84`/`#85` (Maps gRPC/120Hz/deep-link fixes `8465736e`, `37cd5618`, `ce66ebb3`), and `#83` (Locket 2.2.3 fixes `68bdbe56`, `b7dee2fc`, `86dba650`).
4. **Complete 24–48h `dev` Validation Period** and resolve BLOCKER-01 before merging the `dev -> main` PR.
