# KAZEXOR TITAN — Verified Blockers & Limitations

Updated: 2026-12-12T01:15:16Z

## Active Release-Verification Blockers

1. **BLOCKER-01 — Missing Unpatched Stock Locket `2.2.3` (versionCode 671) APK in Local Corpus**
   - **Impact:** Prevents running Morphe CLI clean-stock repatch, `dexdump -c`, `apksigner`, `art_verify_gate.py`, and physical-device retest of our 4 verified Locket `2.2.3` code fixes (`BUG-LOCKET-01..04`).
   - **Observed State:** Local corpus `locket.apks` contains legacy React Native `1.247.3`; the installed `com.locket.Locket` (`2.2.3`, `671`) on device `49d8c506` is already patched (`v1.108.0`, signature `6c976819`, different from local test key `b15669c9`).
   - **Resolution Required:** Place an authorized unmodified stock Locket `2.2.3` APK into the local corpus outside Git, patch with `patches-1.115.0.mpp` (SHA-256 `d88064938b23de3ad2a53a74133e06fba6194672b6f30d9820574ed4a3d44de1`), sign, and retest `BUG-LOCKET-01..04` on device.

2. **BLOCKER-02 — Environment Coverage (Android 17 / One UI 9 & Non-Root Stock Devices)**
   - **Impact:** Physical testing ran exclusively on a single rooted Xiaomi `22081212G` (Android 15 / API 35, `arm64-v8a`). Issue `#83` was reported on a non-root Samsung Galaxy A36 (One UI 9 / Android 17 / API 37).
   - **Resolution Required:** Validate on a non-root Android 15–17 device and collect reporter confirmation on Issue `#83` after publishing the `dev` pre-release.

3. **BLOCKER-03 — Manual-Only Field/Network/DRM Scenarios (Not Automated)**
   - **Google Maps:** Real outdoor driving/tunnel dead reckoning, Android Auto head-unit projection.
   - **Google Photos:** Live Google Cloud upload quota & Magic Editor server-side operations.
   - **Zalo:** Real peer messaging, VoIP call recording, and real banking VietQR transfers (intentionally avoided per Section 16).
   - **Netflix:** Active Widevine DRM video playback (Auto-Skip, A-B Loop, 5-Band EQ DSP audio session, External SRT overlay during playback).

4. **BLOCKER-04 — Morphe 24–48 Hour Dev Validation Period**
   - Stable promotion (`dev -> main`) MUST wait until changes are pushed to `dev`, GitHub Actions + dev pre-release are verified, BLOCKER-01 is resolved, and the 24–48h dev validation period elapses.
