# Engineering Checkpoint — Zalo certificate API call-path review

- **Date:** 2026-12-19 UTC
- **Artifact reviewed:** `audit/framework-study/official-zalo.apk`, SHA-256 `b63c6c114e75f89155e961d33a2e49f90fd28d30d3c3a2c9fae2d660c17addc7`.
- **Artifact scope:** Morphe's one-resource-patch output. The recorded comparison says all seven DEX files are unchanged from the authorized stock input; the observations below therefore cover those DEX bytes, not the APK's post-signing runtime behavior.
- **Purpose:** Test whether directly visible Android certificate APIs identify a narrow cause for Zalo's `EXIT_SELF` after re-signing. No APK was executed during this static review.

## Observations

- JADX parsed 48,058 classes from the exact artifact. The complete direct-invoke inventory found 76 callers of `PackageManager.getPackageInfo(String, int)` and two callers of its `PackageInfoFlags` overload. Most references are wrappers or SDK code; their presence alone does not show a certificate comparison.
- The single direct caller of `SigningInfo.getSigningCertificateHistory()` is `defpackage.e16.m`, an API-forwarding wrapper. Its signing-history result flows to `defpackage.f8c.c`, Google's certificate-verification code. Its caller `defpackage.yk20.A1` uses that verifier in a Google Measurement Binder caller-identity check; the observed path checks the Binder caller UID against Google-signature rules, not Zalo's own package certificate.
- The two direct callers of `SigningInfo.getApkContentsSigners()` are also scoped to other packages: `AuthorizationAppView.Q6(String)` serializes the certificate for the package passed as its argument, and `StartupHelperProvider.query(...)` checks a different calling UID against its configured allowlist. The provider skips that caller-verification branch when `Binder.getCallingUid() == Process.myUid()`.
- No direct DEX invoke to `PackageManager.hasSigningCertificate` or `getPackageArchiveInfo` was found by the provider. This is a bounded negative result: it does not exclude reflection, JNI, native checks, indirect calls, or other signing-related code paths.

## Native-loading path

- The complete root-DEX JNI declaration inventory covered seven DEX entries, 54,536 classes and 259,189 methods; it recorded 40 native libraries. Per-library relocation/table coverage is partial, so this does not prove all runtime registrations or calls.
- Direct references show `com.zing.zalocore.connection.socket.LoaderUtils.a()` attempts to load `curl`, `leveldb-jni` and `znetwork`, then calls `nativeSetNativePath`. The extracted `lib/arm64-v8a/libznetwork.so` from the reviewed APK hashes to `b671210b5b039dd2666fe308f9034ddf31dfc43571feb6e4c8c888b813b7eb50`, matching the APK's recorded library entry.
- `llvm-strings` and `llvm-readelf` found networking/protocol symbols such as peer-verification controls, checksums and `zproto_trust_verify_*`. These observations do not demonstrate a check of the APK's signing identity or explain the launch exit.
- Basic `llvm-objdump` disassembly found `nativeSetNativePath` at `0x2104c4`, a short branch to `initNativeLib`; the latter is a 1,216-byte function in the same library. The visible setup flow consumes JNI strings, assembles strings and writes Android log messages. `JNI_OnLoad` at `0x2104cc` obtains the JNI environment and calls registration routines for the socket, E2EE, download, HTTP and WebSocket native APIs. This is symbol- and instruction-level evidence, not a complete decompilation or control-flow reconstruction.
- Detailed provider-backed native analysis remains **NOT_RUN**: REA reports no configured ELF analysis provider on this host. The library was not executed. No new JNI or native patch was introduced.

## Conclusion and release status

- This review did not identify an app-self-certificate check that explains the observed exit. The Google/Android paths found above are not a verified Zalo launch-failure root cause.
- Keep the Zalo release gate **BLOCKED**. Do not add a guessed signature hook or claim the cause is fixed. The stock-versus-re-signed AVD failure remains reproducible, but its mechanism remains unknown.
- This static work does not replace API 34/35 stock/control/patch runtime comparisons or isolated physical-device and per-feature acceptance.

## Evidence references

- JADX package analysis: `ev_a5af2879457fd31923b7f8bf0d80d527ee3d9c4898e7551ef914528679d1037`.
- `PackageManager.getPackageInfo` direct-reference records: `ev_cb77ce2e328fdb6f32a3ba72389bf01fc6249182f2c181a8613b98e16e4c3d36`, `ev_c5588c0d9688c6544e6e3535fa3023f820e8f4f080704f77ecc55f10766c11e6`.
- Signing-info references: `ev_d22f43f2988edda3b0c1b223687e6f016fded3b0db27ff06d8aa941310044cdd`, `ev_7a546b8f2133587cdc329f5ad68fd1bb1ab122e959de73be6e57612603d77bd5`.
- Google verifier method body and caller: `ev_c66c4b3d96edc60bb29390dc70f9a0563c19d494e3ab659c89775db6bbadb052`, `ev_f9d254ae8cd4eee8b25bdaa3a537e21aa113ddacbe1689d733bc3c1345fdc69b`.
- JNI inventory parent: `ev_c0e9a1476f666c0545dbee74450fbebd28269192afdd3f958ac0f1e5c607f199`.

These retained REA identifiers are analysis-session references, not substitutes for the exact artifact hash, source DEX comparison, or the observations recorded above.

## Current-candidate validation

- `python scripts/check_docs.py`: **PASS**, 34 Markdown files and generated catalog.
- `git diff --check`: **PASS**.
- `python scripts/provenance_attribution_gate.py --strict --release`: **BLOCKED** by the recorded runtime results above. It validates the candidate MPP SHA-256 `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`; it does not clear API 34/35 or manual feature acceptance.
