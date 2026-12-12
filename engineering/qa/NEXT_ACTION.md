# KAZEXOR TITAN — Next Actions

Updated: 2026-12-12T01:55:00Z

1. **Supply Authorized Stock Locket `2.2.3` APK** into the local APK corpus (outside Git) and run Morphe CLI `--validate` patch + `dexdump -c` + `apksigner verify` + `art_verify_gate.py` + live device retest of:
   - `BUG-LOCKET-01` & `BUG-LOCKET-05` (`UnlockLocketGoldPatch` live-gating `z56.d(Lw66;)Lx66;` with `ENABLED` static field while keeping `equals(Object)Z` untouched; verify Master Pause + Gold toggle ON/OFF live)
   - `BUG-LOCKET-02` & `BUG-LOCKET-06` (`CleanMinimalWidgetPatch` leaf `RemoteViews` hook on `Llwf;.i` before Android 12+ `RemoteViews(Map<SizeF, RemoteViews>)` wrapping + `LocketVipWidgetEngine` `widget_image` rendering on home screen widget with zero `UnsupportedOperationException`)
   - `BUG-LOCKET-03` & `BUG-LOCKET-07` (`LocketPatchesDialog` Hero vs Smart Filter Strip 1:1 parity + live Hero refresh on toggle/Master Pause + `"customize widget"` / `"quay video"` search; `LocketNative223ConfigBridge` `<=10000ms` `tk5.D0` clamp + `"android_feature_gates_override"="false"` + `"feature_gates"` 11-key map)
2. **Push verified `dev` commits** after owner review, verify `.github/workflows/ci.yml` and `.github/workflows/release.yml` dev pre-release artifact & SHA-256.
3. **Post evidence-backed updates** on GitHub Issues `#83`, `#84`, `#85` once the dev pre-release containing these fixes is published, requesting user verification (especially Samsung Galaxy A36 / Android 17 for `#83`).
4. **Complete 24–48h dev validation period** before promoting `dev -> main` via `.github/workflows/open_pull_request.yml`.
