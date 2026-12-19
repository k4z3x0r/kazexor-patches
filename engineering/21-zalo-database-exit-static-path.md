# Checkpoint — Zalo database initialization exit path

- **Date:** 2026-12-19 UTC
- **Artifact analyzed:** the resource-patched split base `inputs/split-zalo/base.apk`, SHA-256 `9775ca215ab1430bd4fc2fe1324517a75f6c888942e1b42dad49bcbc05fdaac5`. It is **not** the stock APK: its only changed payload entry is `res/xml/sharing_shortcut.xml`.
- **DEX equivalence basis:** the exact resource-patched base and paired re-signed, unmodified control (`0f0b01ca6a19d54eba735e666fe22d1e4c8fdba9d693fe7e410814ded5c1e90c`) contain identical bytes for all seven `classes*.dex` entries. The control comparison records zero changed payload entries against the official stock split set. The corresponding stock APK hashes are recorded in [the API 35 reproduction](zalo-api35-clean-repro.json), and the XML-only patch comparison is recorded in [the APK comparison](05-apk-comparison.md).
- **Question:** determine whether the observed `System.exit(0)` has a statically visible path from chat database initialization. This is static analysis only; the APK was not run during this review.

## Findings

- `defpackage.ga7.c()` lazily initializes and caches a `ka7` database helper through `ga7.b()` (Evidence `ev_3b8567875b275c78e8b05935d79c18c9817545709e8b61df07f4797343330a44`).
- `ga7.b()` obtains `CoreUtility.getAppContext()`, constructs the helper, and catches any thrown `Throwable`. On this error path it emits the generic `Create DatabaseChatHelper failed` log, records the exception and storage diagnostics, calls `uv7.g()`, then contains a `throw null` fallback (Evidence `ev_895f66e22bc7cbb49dc4db2bd0855dfda38709bb3ce7f73cb83aa0703226b022`).
- The `ka7(Context, tn4)` constructor first opens the custom `qu4` database wrapper. If that fails, it checks `USE_STOCK_WRAPPER_DB` and attempts the Android SQLite `wzm` fallback; if fallback setup also throws, it rethrows the failure to `ga7.b()` (Evidence `ev_9fb6b29565f2b9845c973c39e64f6a18c99d5350dfe647b0674470c9d3d062d1`).
- In the analyzed resource-patched APK, the incoming-reference inventory for `uv7.g()` contains seven using nodes, including `ga7.b()`; the other observed nodes are `fit.b`, `fit.c`, `gmm.r`, `ia7.r`, `ia7.s`, and `ua7.onCorruption` (Evidence `ev_01a40fcde66fc9ecd048d87520728d24475b425a2c67017436b627a5224b3010`). Because the seven DEX payloads are byte-identical to the unchanged control, this static call-path evidence applies to the shared DEX payload; it does not mean the whole analyzed APK was stock.
- The incoming-reference inventory for `ga7.c()` reports 166 containing nodes, showing the helper is broadly referenced; the returned first page contains 128 records and is not an exhaustive caller listing (Evidence `ev_488630b8e60b86a93972cd5793829f30d6d5a1ba195db4405affa98931180d65`). Static callers do not establish which call, if any, ran during the failed launch.

## Conclusion and limit

Database initialization is a verified static route to `uv7.g()` in DEX bytes shared with the stock payload and is a plausible explanation to check against a future runtime capture. The current evidence does **not** show that this route executed in the API 34/35 launch failure, does not identify an exception from either database backend, and does not connect the path to APK signing. It is not a root-cause finding or a basis for a hook. Zalo remains **BLOCKED** for release.

The next discriminating evidence is a controlled, privacy-safe capture from an isolated AVD that shows whether `ga7.b()` ran and, if so, the exception class and database-wrapper stage. Do not collect account, contact, message, or database contents. Preserve the existing stock-versus-re-signed comparison and keep the personal phone untouched.

## Follow-up runtime check — API 35 control

After wiping the dedicated Pixel 6 AVD again, the exact re-signed unmodified split set was installed and verified by SHA-256. The test waited 30 seconds after installation before launching. At 3, 7, and 15 seconds the process was absent and the app was not foreground. Android recorded one `EXIT_SELF`, status 0, `UNKNOWN` subreason. Filtered logcat contained the `System.exit called, status: 0` line but no `Create DatabaseChatHelper failed`, custom-database error, SQLite exception, or Java fatal exception. The package was uninstalled and the AVD stopped. The machine-readable, raw-log-free record is [zalo-api35-db-diagnostic-retest.json](zalo-api35-db-diagnostic-retest.json).

This narrows the diagnosis only by showing that this clean control run produced no named database error in the filtered logs. It does not prove the database path was not entered or identify the call site. Zalo remains **BLOCKED** for release.
