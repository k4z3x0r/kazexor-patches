# Locket widget patch on Xiaomi 22081212G

Date: 2026-12-20
Device: Xiaomi 22081212G, Android 15, ARM64, ADB `49d8c506`
Environment: rooted test device, `su` returned `uid=0`, SELinux restored to `Enforcing`.

## Artifact

- Patched APK: `../inputs/locket-test.apk`
- SHA-256: `3bbac16af5623f64272cca055a25af1e8a7f6ec2f39045a51894a1bdd2794f12`
- Patch: `Allow a narrower home screen widget`
- Expected change: widget lower bound 110 dp -> 48 dp

## Observations

- Installation: PASS
- Launch of `com.locket.Locket/.MainActivity`: PASS
- Process stability for five seconds: PASS
- Widget receiver `com.locket.Locket/.Widget` with `APPWIDGET_UPDATE`: PASS
- Authentication: NOT_RUN on the patched APK. Previous controlled test recorded Firebase App Check `HTTP 403 ACCESS_DENIED` after credentials submission.
- Camera, synchronization and notification acceptance: NOT_RUN
- This is rooted-device evidence and does not establish non-root compatibility.

## Restoration

The four official split APKs were reinstalled and the application data archive was restored. SELinux is `Enforcing` and the official package is installed. Android app data file contexts had to be corrected after extraction. The restored data did not restore the Android Keystore-backed login session, so the official app currently shows its login screen and requires manual reauthentication. No credential was written to this report.

## Status

The widget patch itself starts and registers its provider on the real Xiaomi. Full Locket acceptance remains `BLOCKED` because authentication on the patched APK fails with App Check denial and camera, sync and notification tests remain incomplete.
