# KAZEXOR TITAN — Final Absolute Runtime QA Report

- **Timestamp (UTC):** `2026-12-12T01:55:00Z`
- **Branch / Base Revision:** `dev` (based on `684a0870`, `v1.115.0`)
- **Final Patch Bundle (`.mpp`) SHA-256:** `78dbe01b68467628b9eaa8c666cc1636395c55c7011792461e6b0fb6f4e22b51`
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
| Total confirmed bugs discovered | 30 |
| Bugs fixed in source & verified on device / unit+CI | 23 (22 physical-device + 1 Photos test-only fix) |
| Bugs fixed in source & unit-tested (device repatch `BLOCKED` on stock 2.2.3 APK) | 7 |
| Unresolved release-blocking code defects | 0 |
| Gradle 5-extension + patches + AnimalSniffer API 26 + `.mpp` build | **PASS** |
| Repository CI quality / provenance / bytecode / localization gates | **PASS** (10/10 gates + 40/40 Python script tests) |
| Stable release promotion eligible immediately? | **NO** (`BLOCKER-01` stock Locket 2.2.3 repatch + 24–48h dev validation period) |

## Application-by-Application Verification Summary

| # | Application | Version | Patches | Morphe CLI (`--validate`) | `dexdump -c` | ART Verify | Cold / Warm Launch | Critical Logcat | Bugs Found / Fixed | Overall Disposition |
| :-: | :--- | :--- | ---: | :--- | :--- | :--- | :--- | :-: | :-: | :--- |
| 1 | **Google Maps** | `26.49.00.1032234246` | 48 | PASS (45/45, `validationErrors=0`) | 13/13 OK | PASS (`1930ms`) | `755ms` / `429ms` | 0 | 11 / 11 | PASS (outdoor driving/AA `MANUAL_TEST_REQUIRED`) |
| 2 | **Google Photos** | `8.4.0.1038368332` | 36 | PASS (32/32 on 8.3.0 & 34/34 on 8.4.0, 0 errors) | 11/11 & 12/12 OK | PASS (`2313ms`) | `515ms` / `168ms` | 0 | 2 / 2 | PASS (cloud upload/editor `MANUAL_TEST_REQUIRED`) |
| 3 | **Zalo** | `26.12.01` | 60 | PASS (56/56 `.titanqa` & `.clone`, 0 errors) | 8/8 OK | PASS (`1829ms` / `1836ms`) | `977ms` / `92ms` | 0 | 6 / 6 | PASS (live peer msg/call `MANUAL_TEST_REQUIRED`) |
| 4 | **Locket Widget** | `2.2.3 (671)` | 65 | `BLOCKED` (no stock 2.2.3 APK) | N/A | `NOT_RUN` (rebuilt) | Launched OK | 0 | 7 / 7 | `BLOCKED` on clean-stock 2.2.3 repatch (7 fixes unit-tested) |
| 5 | **Netflix** | `9.95.0 build 3 74836` | 71 | PASS (69/69, 0 errors) | 8/8 OK (`libkxguard.so`) | PASS (`1537ms`) | `930ms` / `151ms` | 0 | 4 / 4 | PASS (Widevine DRM playback `MANUAL_TEST_REQUIRED`) |

## Verified Bugs Fixed (30 Total)

- **Google Maps (`BUG-MAPS-01..11`):** Fixed SOS null-location, Compass Parked-Car `(0,0)`, dual-switch AMOLED/2D-Mono desync + missing Light Map mode, unwired extension classes & missing Hub controls, idle GPS polling leak, multi-type gRPC/Cronet header-key hooking (`Lbquk;` verified 6 active `normalizeGenericHeaderString` hooks via `dexdump -d` for Issue `#84`), restored default `"standard"` `AD_ID`/`ADSERVICES` permission stripping (`0` remaining via `aapt2`), fixed compounding DPI mutation across rotations via immutable process baseline + Morphe `--validate` `minSdk = 32` (`validationErrors=0`), fixed live Aurora Hero counter refresh (`13/58 -> 14/58 -> 13/58`, Master Pause `0/58`), dynamic Support counts, `*Patched()` gating in Screen Comfort & Font/DPI dialogs, and added `ORIENT_SENSOR_LANDSCAPE` to Orientation Lock UI. All 11 verified on `49d8c506` + unit tests.
- **Google Photos (`BUG-PHOTOS-01..02`):** Fixed Viewer Quick Studio visibility gating for `VIEWER_SWIPE_GESTURES` and added `DISABLE_ULTRA_HDR_BOOST` SDR toggle inside Viewer Studio (verified live across `en-US`, `vi-VN`, `ar` RTL); removed stray assertion inside `putIfdEntryLE()` and added solo `DISABLE_ULTRA_HDR_BOOST` Quick Studio test in `PhotosExtensionLogicTest`.
- **Zalo (`BUG-ZALO-01..06`):** Fixed API 28+ `Typeface.create` weight `0` crash risk, literal UTF-8 BOM in `HlsDownloader`, missing `@TargetApi(28)`/`@SuppressLint` in `BiometricLock`, `ZaxorSettingsPage.countActiveSwitches` double-counting `View.GONE` sub-toggles, `SettingsSearch` `ACTION_UP` Looper race, AND added `SettingsSearch.isNaturallyVisible()` + live `heroHost` refresh + dynamic Support counts (`SettingsSearchVisibilityCountTest` PASS; verified live on logged-in `com.zing.zalo.clone`: toggling during `'amoled'` search + clearing search immediately updated Hero `71/130 -> 72/130 -> 71/130` matching `Đang bật (72)/(71)`).
- **Locket Widget (`BUG-LOCKET-01..07`):** Disassembled live `2.2.3` DEX/resources (`Lz56;`, `Llwf;`, `Ltk5;`, `res/layout/locket_widget.xml`) and fixed 7 root-cause defects tied to Issue `#83`:
  1. Excluded `GoldAccess.equals(Object)Z` (`BUG-LOCKET-01`) AND moved Gold unlock hook onto `z56.d(Lw66;)Lx66;` (`localRegisterCount == 1`) with `guardObjectReturnStaticOrEmptyList(UNLOCK_LOCKET_GOLD, ENABLED)` so Master Pause & OFF toggle work live instead of unconditional 0-local `returnEarly(true)` (`BUG-LOCKET-05`).
  2. Added `widgetLeafRenderFingerprint` on `Llwf;.i` calling `LocketCleanWidget.applyLeafRemoteViews(RemoteViews)` before Android 12+ `RemoteViews(Map<SizeF, RemoteViews>)` wrapping (preventing `UnsupportedOperationException` on API 31–37) plus `"widget_image"` ID fallback (`BUG-LOCKET-02` & `BUG-LOCKET-06`).
  3. Fixed Hero denominator off-by-one (`137` vs `136`), added live `heroHost` refresh on toggle/Master Pause, and added `"customize widget"` / `"quay video"` search keywords (`BUG-LOCKET-03` & `BUG-LOCKET-07`).
  4. Fixed `LocketNative223ConfigBridge`: nested `default`/`gold` schema clamped to `<= 10000ms` (matching `tk5.D0`'s `< 10001L` validation), `"android_feature_gates_override"` set to `"false"` (preventing `tk5.X` from disabling `LONGER_VIDEO`), and populated `"feature_gates"` with all 11 `Lw66` keys enabled when `UNLOCK_LOCKET_GOLD` is active (`BUG-LOCKET-04` & `BUG-LOCKET-07`).
  All 7 fixed & unit-tested; clean-stock repatch/device-retest remains `BLOCKED` pending an unpatched stock `2.2.3` APK.
- **Netflix (`BUG-NETFLIX-01..04`):** Fixed 6 RTL `leftMargin` bugs in Quick Actions, fixed stale Aurora Hero counter on Master Pause / switch toggles (`19/68 -> 0/68 -> 19/68`), fixed `NetflixSettingsDialog.isViUi()` Vietnamese locale leak (verified live in Arabic RTL), and split search `TextWatcher` / filter chips to `rebuildListOnlyRef[0]` so typing in search does not tear down and rebuild the Aurora Hero dashboard on every keystroke (`BUG-NETFLIX-04`, verified live on `49d8c506`).

## Remaining Limitations & Security Boundaries

- Rooted Android 15 (`49d8c506`) testing does not guarantee identical behavior on non-root Android 17 / One UI 9 or API 26–34 OEM devices.
- On Locket `2.2.3`, `res/layout/locket_widget.xml` uses a single `ImageView (id/widget_image)` rendered onto a `Canvas` bitmap inside `Llwf;.i`; `LocketVipWidgetEngine` renders via `widget_image`, while `LocketCleanWidget`'s RN sub-view visibility toggles (`locket_caption_view`, etc.) are safe no-ops on `2.2.3`.
- Performance observation: Opening `ZaxorSettingsPage` on Zalo `26.12.01` measured `1597ms` main-thread `View$PerformClick` + `762ms` first frame draw in Looper history (non-ANR, future lazy-inflation candidate).
- All QA records are fully redacted: zero private keys, signing passphrases, real GPS coordinates, account emails, or authentication tokens are committed.
