# Engineering Checkpoint — Zalo runtime instrumentation availability

- Date: 2026-12-19 UTC
- Candidate: `rebuild/v2` at `f374137ed4b1c90afe3f255c1360f0a729762f3d`
- Scope: determine whether the installed isolated Android SDK can attach a runtime observer to Zalo's reproduced self-exit. No Zalo APK was installed or launched in this probe.

## Environment evidence

- The dedicated AVD `xor-api35-zalo-clean-repro` was started with `-wipe-data`, headless and without audio. It booted Android 15 / API 35, fingerprint `google/sdk_gphone64_x86_64/emu64xa:15/AE3A.240806.036/12592187:user/release-keys`, ABI `x86_64, arm64-v8a`.
- `ro.debuggable=0`; shell commands run as UID 2000. `adb root` returned `adbd cannot run as root in production builds`.
- The locally installed API 34 and API 35 system images are Google Play images; no userdebug or root-capable system image is installed. Frida's device listing saw this emulator through ADB. No attach was attempted because the app was not installed; with `ro.debuggable=0` and no root access, this setup does not provide a supported injection path for an ordinary non-debuggable app.
- The emulator was wiped before boot, no Zalo APK was installed or launched, and it was shut down after the probe. The ADB inventory then returned to the known primary Xiaomi and existing `emulator-5554`; neither was touched.

## Result and limits

- Runtime callsite capture for the observed `System.exit(0)` is **BLOCKED** in the currently installed emulator environment. This is a diagnostic tooling limit, not evidence that Zalo's exit cause is impossible to identify.
- Existing static callsite review and stock-versus-re-signed API 35 control remain unchanged. No exit hook, signature emulation, or integrity bypass was added.
- Continue only with a dedicated test environment that supports process instrumentation, or new authorized evidence naming a reproducible failing path. If a root-capable emulator is introduced for diagnosis, label its results as diagnostic and do not use them to claim non-root compatibility.

## Release state

- PR #347 remains open as a draft to `dev`; the current CI and CodeQL checks pass.
- v2.0.0 remains **BLOCKED** by Zalo API 34/35 launch failures and pending Locket device/feature acceptance. This probe does not change the release gate.
