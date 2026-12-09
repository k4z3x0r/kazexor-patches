# Shared Physical & Non-Root Device Coordination Protocol (`DEVICE_COORDINATION.md`)

> **Designated entry point for new cooperating sessions:** [`scripts/device_coordinator.py`](../scripts/device_coordinator.py), tested by [`scripts/test_device_coordinator.py`](../scripts/test_device_coordinator.py).
> **Actual default state directory:** `%USERPROFILE%\.gemini\shared-device-coordinator\` (`Path.home() / ".gemini" / "shared-device-coordinator"`). Every participant must use the same directory. `--state-dir` selects a separate state store and does not merge queues.
>
> **Migration status:** Other coordinator implementations remain in the repository and use different state stores and mutex names. They do not form one proven global authority. Follow the legacy-coordinator precautions below before device testing.

---

## 1. Authorized Verification Devices

| Device Label | ADB Serial | Model / Platform | Android API | Root Status | Protection Policy |
|---|---|---|---|---|---|
| **Genuine Non-Root Emulator** | `127.0.0.1:16544` | `ASUS_AI2205_A` (MuMuPlayer, `x86_64,arm64-v8a`) | **Android 12L (API 32)** | **100% Unrooted (`SU=NO_SU`)** | Full 11-app non-root install, ART `compile -m verify`, cold launch, Hub deep-link, SELinux `untrusted_app`, PSS/gfxinfo, and Logcat audit |
| **Physical ARM64 Device** | `49d8c506` | Xiaomi 12T Pro (`22081212G`, `arm64-v8a`, 120Hz) | **Android 15 (API 35)** | Rooted (`/system/bin/su` present, **NEVER** used by production code) | Strict **personal app preservation**: NEVER uninstall or clear data on user's pre-installed stock apps (`com.zing.zalo`, `com.spotify.music`, `com.tinder`, `com.facebook.orca`). Test non-pre-installed targets or isolated side-by-side clones only |

---

## 2. Mandatory FIFO Acquisition & Release Protocol

Every automation script or agent MUST acquire an exclusive FIFO lease and execute device-affecting ADB commands through `adb-exec` (`install`, `uninstall`, `pm`, `am start`, `am force-stop`, `monkey`, `input`, `cmd package compile`). Do not clear shared Logcat buffers or restart the shared ADB server.

```powershell
# 1. Inspect current lock & queue state (read-only)
python scripts/device_coordinator.py --serial 127.0.0.1:16544 status

# 2. Enqueue a job into the host-wide FIFO queue (returns job.job_id)
python scripts/device_coordinator.py --serial 127.0.0.1:16544 enqueue --project <proj> --package <pkg> --sha256 <sha> --owner <agent-id> --pid $PID

# 3. Attempt to acquire ownership when at the FIFO head.
# Exit code 2 means still queued/busy: keep the same job ID and retry later.
python scripts/device_coordinator.py --serial 127.0.0.1:16544 acquire --job-id <JOB_ID> --owner <agent-id> --pid $PID --check-device

# 4. Execute commands through the broker, with a finite command timeout.
python scripts/device_coordinator.py --serial 127.0.0.1:16544 adb-exec --token <TOKEN> --timeout 60 -- shell echo coordinated-test

# Refresh the heartbeat during source work between device commands.
python scripts/device_coordinator.py --serial 127.0.0.1:16544 heartbeat --token <TOKEN>

# 5. Always release inside a try/finally block
python scripts/device_coordinator.py --serial 127.0.0.1:16544 release --token <TOKEN> --final-status COMPLETED
```

### Crash Safety & Fairness Guarantees
- **FIFO queueing:** Sessions using this entry point and state store acquire in FIFO order. The enqueued owner must match the acquiring owner.
- **Recovery:** Only a positive PID on the current host whose exit can be verified may be reclaimed. Expired heartbeats, remote hosts, unknown PIDs and Windows process-inspection failures do not establish owner death. When `--check-device` is requested, missing ADB, an unreachable device or a running UI Automator/instrumentation process prevents recovery.
- **Execution guard:** The per-serial OS mutex covers token validation and the entire bounded ADB subprocess. Release and handover wait until that subprocess returns. Another operation can time out waiting for the mutex; retry the same operation without replacing the active job.
- **Failure handling:** Invalid or unreadable existing state fails closed and remains untouched. Investigate it without deleting ownership records. A command timeout returns `124` and retains the lease; it does not prove that a device-side operation finished. Inspect and resolve the outstanding operation before releasing ownership.
- **Transport protection:** The broker rejects leading ADB global flags, disruptive server/transport commands and Logcat clearing. Its ownership token cannot authorize a second serial through another `-s` or `-t` argument.
- **Scope:** These guarantees apply to cooperating callers of this broker. A direct ADB invocation or a different coordinator implementation can bypass them.

### Legacy coordinator precautions

The following entry points have independent state formats and lock namespaces:

| Entry point | Default state location |
|---|---|
| `scripts/device_coordinator.py` | `~/.gemini/shared-device-coordinator/device_<serial>_<hash>.json` |
| `tools/device-coordinator/device_coordinator.py` | `%LOCALAPPDATA%/kazexor-device-coordinator/` (or `KAZEXOR_DEVICE_COORD_DIR`) |
| `tools/device-coordinator/zaxor_device_coordinator.py` | `~/.zaxor-device-coordinator/state.json` (or `ZAXOR_DEVICE_COORDINATOR_DIR`) |
| `tools/locket-device-coordinator/locket_device_coordinator.py` | `%LOCALAPPDATA%/zaxor-device-coordinator/` on Windows (or `ZAXOR_DEVICE_COORDINATOR_DIR`) |

Inspect the actual configured stores and live owner processes before operating a shared device. A clean queue in only one store is insufficient. Locket's read-only peer detection does not provide atomic ownership across the other coordinators, and its known peer filenames do not cover every current store.

Migrate cooperating sessions to the designated entry point only after existing owners finish, release their leases and stop using legacy entry points. Preserve active leases and queue position; do not rewrite live state to another schema or remove another session's locks. If an old session remains active, continue source-only work until coordination is established.

The legacy `zaxor_device_coordinator.py` additionally derives its Windows mutex suffix from Python's process-randomized `hash()`. Treat it as unsuitable for new concurrent sessions until it is replaced or independently repaired. This batch does not claim that legacy users have migrated or that host-wide unification is complete.

### Regression evidence (2026-12-09)

`python -m unittest discover -s scripts -p test_device_coordinator.py -v` verifies FIFO handover, duplicates, stale tokens, remote-owner and unknown-PID preservation, queued-owner checks, fail-closed state parsing, failed device inspection, Windows process-inspection errors, execution/release serialization, argument validation and timeout handling. All test state uses temporary directories; ADB execution is mocked. These tests do not establish real-device functional acceptance or atomic cooperation with legacy coordinators.
