# KAZEXOR TITAN — Next Actions

Updated: 2026-12-12T01:15:16Z

1. **Supply Authorized Stock Locket `2.2.3` APK** into the local APK corpus (outside Git) and run Morphe CLI patch + `dexdump -c` + `apksigner verify` + `art_verify_gate.py` + live device retest of:
   - `BUG-LOCKET-01` (`GoldAccess.equals()` no longer hijacked; verify `StateFlow<GoldAccess>` updates cleanly)
   - `BUG-LOCKET-02` (`CleanMinimalWidgetPatch` static `updateAppWidget` redirect + `LocketVipWidgetEngine` `widget_image` rendering on home screen widget)
   - `BUG-LOCKET-03` (`LocketPatchesDialog` Hero vs Smart Filter Strip 1:1 parity + `"customize widget"` / `"quay video"` search)
   - `BUG-LOCKET-04` (`android_camera_video_recording` nested `default`/`gold` schema respecting `HQ_MAX_RECORDING_SEC`)
2. **Push verified `dev` commits** after owner review, verify `.github/workflows/ci.yml` and `.github/workflows/release.yml` dev pre-release artifact & SHA-256.
3. **Post evidence-backed updates** on GitHub Issues `#83`, `#84`, `#85` once the dev pre-release containing these fixes is published, requesting user verification (especially Samsung Galaxy A36 / Android 17 for `#83`).
4. **Complete 24–48h dev validation period** before promoting `dev -> main` via `.github/workflows/open_pull_request.yml`.
