# KAZEXOR TITAN — Final Absolute Runtime QA Report

- **Timestamp (UTC):** `2026-12-12T01:15:16Z`
- **Branch / Base Revision:** `dev` (based on `684a0870`, `v1.115.0`)
- **Final Patch Bundle (`.mpp`) SHA-256:** `d88064938b23de3ad2a53a74133e06fba6194672b6f30d9820574ed4a3d44de1`
- **Primary Test Device:** `49d8c506` (Xiaomi `22081212G` / `diting`, Android 15 / API 35, `arm64-v8a`, `1220x2712`, `480dpi`, KernelSU `uid=0`, MicroG-RE `7.5.0`)
- **Test Signing Identity:** `kazexor-local-test` (v3 scheme, cert SHA-256 `8bb99386fa22c88b796f90b9e0d035c2af015ea62df4e1e596ba208fb01e17d0`)

## Executive Summary Metrics

| Metric | Count / Result |
| :--- | ---: |
| Total applications discovered | 5 |
| Total applications live-tested on physical device | 5 (4 full repatch+retest, 1 live installed QA + clean-stock repatch `BLOCKED`) |
| Total distributed patches in catalog (`patches-list.json`) | 280 |
| Features/patches disposition: `PASS` | 76 |
| Features/patches disposition: `MANUAL_TEST_REQUIRED` | 139 |
| Features/patches disposition: `BLOCKED` | 65 |
| Features/patches disposition: `FAIL` | 0 |
| Total confirmed bugs discovered | 20 |
| Bugs fixed in source & verified on device | 16 |
| Bugs fixed in source & unit-tested (device repatch `BLOCKED` on stock 2.2.3 APK) | 4 |
| Unresolved release-blocking code defects | 0 |
| Gradle 5-extension + patches + AnimalSniffer API 26 + `.mpp` build | **PASS** (16s) |
| Repository CI quality / provenance / bytecode / localization gates | **PASS** (8/8 gates + 40/40 Python script tests) |
| Stable release promotion eligible immediately? | **NO** (`BLOCKER-01` stock Locket 2.2.3 repatch + 24–48h dev validation period) |

## Application-by-Application Verification Summary

| # | Application | Version | Patches | Morphe CLI | `dexdump -c` | ART Verify | Cold / Warm Launch | Critical Logcat | Bugs Found / Fixed | Overall Disposition |
| :-: | :--- | :--- | ---: | :--- | :--- | :--- | :--- | :-: | :-: | :--- |
| 1 | **Google Maps** | `26.49.00.1032234246` | 48 | PASS (45/45 Rec+Clone) | 13/13 OK | PASS (`2279ms`) | `1067ms` / `1035ms` | 0 | 7 / 7 | PASS (outdoor driving/AA `MANUAL_TEST_REQUIRED`) |
| 2 | **Google Photos** | `8.4.0.1038368332` | 36 | PASS (34/34 Rec+Clone) | 12/12 OK | PASS (`2313ms`) | `515ms` / `168ms` | 0 | 1 / 1 | PASS (cloud upload/editor `MANUAL_TEST_REQUIRED`) |
| 3 | **Zalo** | `26.12.01` | 60 | PASS (56/56 & 60/60) | 8/8 OK | PASS (`1756ms`) | `1126ms` / `92ms` | 0 | 5 / 5 | PASS (live peer msg/call `MANUAL_TEST_REQUIRED`) |
| 4 | **Locket Widget** | `2.2.3 (671)` | 65 | `BLOCKED` (no stock 2.2.3 APK) | N/A | `NOT_RUN` (rebuilt) | Launched OK | 0 | 4 / 4 | `BLOCKED` on clean-stock 2.2.3 repatch (4 fixes unit-tested) |
| 5 | **Netflix** | `9.95.0 build 3 74836` | 71 | PASS (69/69 & 71/71) | 8/8 OK (`libkxguard.so`) | PASS (`1487ms`) | `930ms` / `151ms` | 0 | 3 / 3 | PASS (Widevine DRM playback `MANUAL_TEST_REQUIRED`) |

## Verified Bugs Fixed (20 Total)

- **Google Maps (`BUG-MAPS-01..07`):** Fixed SOS null-location failure, Compass Parked-Car Radar `(0,0)` bug, dual-switch AMOLED/2D-Mono desync + missing Light Map mode, 7 unwired extension classes & 12+ missing Hub controls, idle GPS polling leak when HUD OFF, partial gRPC Metadata.Key hooking, and hardcoded denominator `50` / missing `pipPatched()` check. All 7 retested live on `49d8c506`.
- **Google Photos (`BUG-PHOTOS-01`):** Fixed Viewer Quick Studio visibility gating for `VIEWER_SWIPE_GESTURES` and added missing `DISABLE_ULTRA_HDR_BOOST` SDR toggle inside Viewer Studio. Verified live on `49d8c506` across `en-US`, `vi-VN`, and `ar` RTL.
- **Zalo (`BUG-ZALO-01..05`):** Fixed API 28+ `Typeface.create` weight `0` crash risk in `CustomFont` & `NativeFontObserver`, literal UTF-8 BOM in `HlsDownloader`, missing `@TargetApi(28)`/`@SuppressLint` in `BiometricLock`, `ZaxorSettingsPage.countActiveSwitches` double-counting hidden `View.GONE` sub-toggles (`78/130` -> `71/130` matching `Đang bật (71)`), and `SettingsSearch` `ACTION_UP` Looper race where filter chips lagged 1 tap behind switch toggles. Verified live on logged-in `com.zing.zalo.clone`.
- **Locket Widget (`BUG-LOCKET-01..04`):** Disassembled live `2.2.3` DEX/resources and uncovered 4 real root-cause defects directly tied to Issue `#83`:
  1. `UnlockLocketGoldPatch.kt` hijacked `GoldAccess.equals(Object)Z` -> corrupted Kotlin `StateFlow<GoldAccess>` diffing in Jetpack Compose.
  2. `CleanMinimalWidgetPatch.kt` (`returnType = Bitmap`) silently returned early on `2.2.3` (leaving Clean Widget + VIP Widget 100% dead), AND `LocketVipWidgetEngine` only looked up `locket_image_view` while `2.2.3` `res/layout/locket_widget.xml` uses `widget_image`.
  3. `LocketPatchesDialog` Hero denominator showed `137` vs Smart Filter Strip `136` (`+1` Settings menu offset) and lacked `"customize widget"` / `"quay video"` search keywords.
  4. `LocketNative223ConfigBridge` returned flat `{"maximum_duration":60000}` instead of `2.2.3`'s nested `{"default":{"maximum_duration":ms},"gold":{"maximum_duration":ms}}` schema and ignored `HQ_MAX_RECORDING_SEC`.
  All 4 fixed & unit-tested; clean-stock repatch/device-retest remains `BLOCKED` pending an unpatched stock `2.2.3` APK.
- **Netflix (`BUG-NETFLIX-01..03`):** Fixed 6 RTL `leftMargin` bugs in Quick Actions, fixed stale Aurora Hero counter on Master Pause / switch toggles (`19/68 -> 0/68 -> 19/68` immediately live), and fixed `NetflixSettingsDialog.isViUi()` leaking Vietnamese into explicit Arabic/Turkish/Japanese Aurora locales (verified live in Arabic RTL `19 / 68 ميزة نشطة`).

## Remaining Limitations & Security Boundaries

- Rooted Android 15 (`49d8c506`) testing does not guarantee identical behavior on non-root Android 17 / One UI 9 or API 26–34 OEM devices.
- Performance observation: Opening `ZaxorSettingsPage` on Zalo `26.12.01` measured `1597ms` main-thread `View$PerformClick` + `762ms` first frame draw in Looper history (non-ANR, but a future async/lazy-inflation optimization candidate).
- All QA records are fully redacted: zero private keys, signing passphrases, real GPS coordinates, account emails, or authentication tokens are committed.
