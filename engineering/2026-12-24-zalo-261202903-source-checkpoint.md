# Zalo 26.12.02 ARM64 (261202903) — source-only checkpoint

Pinned stock base SHA-256: `2e4b831e4dd9f9e05864298e4c719998a1e4d4c40e0fa8e0e11dd98223223444`.

- Historical catalog: 85 named selections for 26.12.01.
- Source candidate: 21 named selections explicitly declare the experimental
  ARM64 target; the remaining 64 do not declare it. The `dev.71` catalog
  snapshot on which this work is based contains 13 experimental selections.
- `python engineering/zalo-901-preview/catalog.py --check` now cross-checks
  actual Kotlin target declarations against the preview allowlist and walks
  the preview dependency graph. This does not execute Morphe or validate APK
  output. Source-only scope: no build, MPP export, release, or device install.

Both Glass selections are present in the source preview. The search change
preserves native contact-tab controls; no typed contact-result recovery has
been demonstrated. Do not widen compatibility based on metadata or port code
that bypasses signing, cryptographic protections or access controls.

## Video Call Speaker Volume Fix

The two `40010` literals appear as `#00009c4a` in `dexdump`. The stock
static no-argument upgrade routine in `classes6.dex` (`0x1bed4c`) checks
EARPIECE at `0x1bedb2`, invokes the helper with SPEAKER at `0x1bedce` and
converts the integer at `0x1bede6`; the other occurrence belongs to the
in-call button path. The route readers/setter are in `classes3.dex`
(`0x24d73c`, `0x24d7c0`, `0x24d9c4`); connect is in `classes7.dex` at
`0x029d38` and teardown in `classes3.dex` at `0x6c7484`. The Kotlin patch
resolves structure, not those addresses or obfuscated names.

The opt-in workaround retries only when the current handle still matches
the trigger and speaker is still selected. On-device acceptance covers call
replacement/end, switching to earpiece, wired/Bluetooth, voice-only,
video upgrade and stock routing without the patch. Handle matching is a
guard, not proof of native peer lifetime. The separate wristwatch routing
selection is unchanged. Added a pinned-input hook-readback fixture; it was
not executed in this source-only batch.

## Non-Root Fast Push Accelerator & Keep-Alive

Targeted scan across all seven stock DEX files found one match for each
hook. In `classes.dex`, FCM receiver `0x37a894` takes `RemoteMessage`,
reconnect scheduler `0x186680` takes `Context,int` and passes the delay into
`Calendar.add` with field 14 (milliseconds), and the reconnect checker
`0x186528` is on the same socket class with one static singleton field.
`MainApplication.attachBaseContext` begins at `0x16d4dc` with the superclass
call. The manifest declares Zalo's FCM service for `MESSAGING_EVENT`.

Keep the original feature and separate, off-by-default Keep-Alive settings;
the injected service remains non-exported. The source candidate uses the
existing structural fingerprints and no longer depends on the signing
intervention. A pinned-input fixture covers the three inserted calls,
resolved socket bindings and service declaration; it has not run.
Device acceptance still needs repeated FCM, offline/online reconnect,
service start/stop and omitted-patch control cases. No delivery-latency
improvement has been measured. The old `x8s.b` warning already has a
configuration-locale fallback; it does not establish a Fast Push crash.
