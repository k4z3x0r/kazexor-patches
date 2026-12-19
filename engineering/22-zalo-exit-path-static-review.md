# Zalo 26.12.02 · runtime exit retest and static callsite review

- **Date:** 2026-12-19 UTC
- **Branch:** `rebuild/v2`
- **Purpose:** narrow the observed post-repackage `EXIT_SELF` without altering app DEX or bypassing integrity checks.

## Controlled runtime retest

On a data-wiped Pixel 6 API 35 AVD (`ro.debuggable=0`, shell UID 2000, x86_64 with ARM64 translation), the unchanged re-signed control set was verified against the prior APK hashes and installed. After a 30-second settle, the launcher accepted the start request, but no process or foreground activity remained at 3, 7, or 15 seconds. Android reported `EXIT_SELF`, status 0, subreason `UNKNOWN`. Filtered logcat contained one `System.exit called, status: 0` marker and none of the selected database-helper, app-context-install-failure, SQLite, or Java-fatal markers. Raw logcat was not stored. The package was uninstalled and the dedicated AVD stopped.

Machine-readable evidence: [zalo-api35-exit-path-retest.json](zalo-api35-exit-path-retest.json). **FAIL** is the accurate result for startup stability.

## Static callsite inventory

REA/JADX 0.8.0 inspected `official-zalo.apk` (SHA-256 `b63c6c114e75f89155e961d33a2e49f90fd28d30d3c3a2c9fae2d660c17addc7`). This is the resource-patched output, not stock; the paired evidence establishes that all seven DEX files match the stock/control payloads byte-for-byte.

- The complete direct-reference inventory for `java.lang.System.exit(int)` contains 9 using nodes and 11 call sites: `gtf.a`, `kr6.a`, `kr6.uncaughtException`, `r0j.uncaughtException`, `uv7.g`, `yy00.run`, `yyk.run`, `ujv.run`, and `AppDelegateEventDefault.actionFromNative` (Evidence `ev_d7696220ca2dcf5bc10b4e8ee18948fa6f9e20d59dbe9fab5fe8547ccf15909a`; page `ev_d3c50b7dd3b0234e9279813240c1a08cf1c069a9b7fb6bf273938c1fc1da60a5`).
- `gtf.a(ContextWrapper)` exits when `MainApplication.t` or the core app context is null and displays an install-failure message if it has a context. Static references include `BaseZaloActivity.onCreate` and receiver constructors. This is a candidate path, not a runtime attribution.
- `uv7.g()` intentionally flushes QoS/log state, kills the process, then exits with status 0. Static references include `ga7.b()`, whose database-helper error path calls it. The fresh control run emitted no selected `Create DatabaseChatHelper failed` marker. The database route therefore remains unconfirmed.
- `wtd.s(Context)` reads the installed package signature and converts it to a derived string. Its three static callers include `oxv.v3`, which puts the value in a `certificatedKey` account-validation request, plus login/request-parameter paths (Evidence `ev_09e5d9f8d584efd05f213ed5b4a1946094c0d4fba2816ba8d6cc2f3ecccba5db`, caller inventory `ev_cf1ec0ae99a25a4d4492021a6945981b26b31078ed2f0b3c84bfb98316134a46`). The static path does not establish that this code runs during unauthenticated startup or that the server response causes the exit.

## Conclusion

The clean retest reproduces the exit with an unchanged control, while the static inventory reveals several plausible explicit exit routes and one signature-derived value path used in account-related requests. No evidence links the observed startup exit to one specific caller or confirms a safe patch point. Zalo remains **BLOCKED**; no DEX hook or signature spoofing change is justified. Next evidence would need to identify the actual caller or exception in an isolated run, with only redacted class/method markers retained.
