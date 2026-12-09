#!/usr/bin/env python3
"""Self-tests for Shared Android Device Coordinator (Section 28)."""
from __future__ import annotations

import os
import json
import socket
import subprocess
import tempfile
import threading
import unittest
from pathlib import Path
from unittest.mock import patch

from device_coordinator import CoordinatorStateError, DeviceCoordinator


class DeviceCoordinatorTest(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.state_dir = Path(self.tmp.name)
        self.coord = DeviceCoordinator("TEST_SERIAL_49D8", state_dir=self.state_dir, adb_path="nonexistent_adb")

    def tearDown(self) -> None:
        self.tmp.cleanup()

    def test_fifo_ordering_and_handover(self) -> None:
        j1 = self.coord.enqueue("zalo", "com.zing.zalo.clone", "sha1", "agent-zalo", pid=os.getpid())
        j2 = self.coord.enqueue("locket", "com.locket.Locket", "sha2", "agent-locket", pid=os.getpid())
        self.assertEqual(j1["position"], 1)
        self.assertEqual(j2["position"], 2)

        # Job 2 MUST NOT jump ahead of Job 1.
        r2_early = self.coord.acquire(j2["job"]["job_id"], "agent-locket", pid=os.getpid())
        self.assertFalse(r2_early["acquired"])
        self.assertIn("not at FIFO head", r2_early["reason"])

        # Job 1 acquires head cleanly.
        r1 = self.coord.acquire(j1["job"]["job_id"], "agent-zalo", pid=os.getpid())
        self.assertTrue(r1["acquired"])
        t1 = r1["token"]
        self.assertTrue(self.coord.validate_token(t1))

        # Job 2 still blocked while Job 1 is active and alive.
        r2_busy = self.coord.acquire(j2["job"]["job_id"], "agent-locket", pid=os.getpid())
        self.assertFalse(r2_busy["acquired"])

        # Job 1 releases; stale token t1 is rejected immediately.
        rel1 = self.coord.release(t1)
        self.assertTrue(rel1["released"])
        self.assertEqual(rel1["next_queued_job_id"], j2["job"]["job_id"])
        self.assertFalse(self.coord.validate_token(t1))
        self.assertEqual(self.coord.adb_exec(t1, ["devices"]), 42)
        self.assertFalse(self.coord.heartbeat(t1)["ok"])

        # Job 2 now acquires cleanly.
        r2 = self.coord.acquire(j2["job"]["job_id"], "agent-locket", pid=os.getpid())
        self.assertTrue(r2["acquired"])
        self.assertTrue(self.coord.release(r2["token"])["released"])

    def test_duplicate_job_prevention_and_token_redaction(self) -> None:
        a = self.coord.enqueue("zalo", "com.zing.zalo.clone", "same_sha", "agent-zalo", pid=os.getpid())
        b = self.coord.enqueue("zalo", "com.zing.zalo.clone", "same_sha", "agent-zalo", pid=os.getpid())
        self.assertEqual(a["status"], "ENQUEUED")
        self.assertEqual(b["status"], "EXISTING_QUEUED")
        self.assertEqual(a["job"]["job_id"], b["job"]["job_id"])
        self.assertEqual(self.coord.status()["queue_length"], 1)

        # Acquire job and verify duplicate enqueue NEVER leaks the raw secret token.
        r1 = self.coord.acquire(a["job"]["job_id"], "agent-zalo", pid=os.getpid())
        self.assertTrue(r1["acquired"])
        raw_token = r1["token"]
        dup_active = self.coord.enqueue("zalo", "com.zing.zalo.clone", "same_sha", "attacker", pid=os.getpid())
        self.assertEqual(dup_active["status"], "EXISTING_ACTIVE")
        self.assertEqual(dup_active["job"]["token"], "<redacted>")
        self.assertNotEqual(dup_active["job"]["token"], raw_token)
        self.assertTrue(self.coord.release(raw_token)["released"])

    def test_reacquire_cannot_hijack_active_token(self) -> None:
        j1 = self.coord.enqueue("zalo", "com.zing.zalo.clone", "s_hijack", "agent-zalo", pid=os.getpid())
        r1 = self.coord.acquire(j1["job"]["job_id"], "agent-zalo", pid=os.getpid())
        self.assertTrue(r1["acquired"])
        raw_token = r1["token"]

        # Knowing public job_id and owner MUST NOT allow stealing or re-issuing the active token.
        hijack = self.coord.acquire(j1["job"]["job_id"], "agent-zalo", pid=os.getpid())
        self.assertFalse(hijack["acquired"])
        self.assertNotIn("token", hijack)
        self.assertEqual(hijack["active"]["token"], "<redacted>")
        self.assertTrue(self.coord.validate_token(raw_token))
        self.assertTrue(self.coord.release(raw_token)["released"])

    def test_simultaneous_acquisition_only_one_owner(self) -> None:
        j1 = self.coord.enqueue("zalo", "com.zing.zalo.clone", "s1", "agent-1", pid=os.getpid())
        j2 = self.coord.enqueue("locket", "com.locket.Locket", "s2", "agent-2", pid=os.getpid())
        results = {}

        def worker(key: str, jid: str, owner: str) -> None:
            results[key] = self.coord.acquire(jid, owner, pid=os.getpid())

        t1 = threading.Thread(target=worker, args=("a", j1["job"]["job_id"], "agent-1"))
        t2 = threading.Thread(target=worker, args=("b", j2["job"]["job_id"], "agent-2"))
        t1.start()
        t2.start()
        t1.join()
        t2.join()

        self.assertTrue(results["a"]["acquired"])
        self.assertFalse(results["b"]["acquired"])
        self.coord.release(results["a"]["token"])

    def test_crash_recovery_only_when_owner_pid_dead(self) -> None:
        j1 = self.coord.enqueue("zalo", "com.zing.zalo.clone", "dead1", "crashed-agent", pid=999999)
        j2 = self.coord.enqueue("zalo", "com.zing.zalo.clone", "next2", "healthy-agent", pid=os.getpid())
        r1 = self.coord.acquire(j1["job"]["job_id"], "crashed-agent", pid=999999)
        self.assertTrue(r1["acquired"])
        old_token = r1["token"]

        r2 = self.coord.acquire(j2["job"]["job_id"], "healthy-agent", pid=os.getpid())
        self.assertTrue(r2["acquired"])
        self.assertFalse(self.coord.validate_token(old_token))
        self.assertTrue(self.coord.release(r2["token"])["released"])

    def test_dead_queued_head_is_evicted_without_deadlock(self) -> None:
        j_dead = self.coord.enqueue("locket", "com.locket.Locket", "d_head", "dead-waiter", pid=999999)
        j_live = self.coord.enqueue("zalo", "com.zing.zalo.clone", "live_next", "healthy-waiter", pid=os.getpid())
        self.assertEqual(j_dead["position"], 1)
        self.assertEqual(j_live["position"], 2)

        # Healthy waiter acquires cleanly once dead head waiter is evicted.
        r = self.coord.acquire(j_live["job"]["job_id"], "healthy-waiter", pid=os.getpid())
        self.assertTrue(r["acquired"])
        self.assertTrue(self.coord.release(r["token"])["released"])
        self.assertGreaterEqual(self.coord.status()["history_count"], 2)

    def test_cancel_queued_job_enforces_owner(self) -> None:
        j1 = self.coord.enqueue("zalo", "com.zing.zalo.clone", "c1", "owner-a", pid=os.getpid())
        bad = self.coord.cancel(j1["job"]["job_id"], "owner-b")
        self.assertFalse(bad["cancelled"])
        ok = self.coord.cancel(j1["job"]["job_id"], "owner-a")
        self.assertTrue(ok["cancelled"])
        self.assertEqual(self.coord.status()["queue_length"], 0)

    def test_distinct_serials_never_collide_on_sanitized_filename(self) -> None:
        c1 = DeviceCoordinator("192.168.1.5:5555", state_dir=self.state_dir, adb_path="nonexistent_adb")
        c2 = DeviceCoordinator("192.168.1.5_5555", state_dir=self.state_dir, adb_path="nonexistent_adb")
        self.assertNotEqual(c1.state_file, c2.state_file)
        j1 = c1.enqueue("zalo", "com.zing.zalo.clone", "s_a", "a", pid=os.getpid())
        r1 = c1.acquire(j1["job"]["job_id"], "a", pid=os.getpid())
        self.assertTrue(r1["acquired"])
        self.assertIsNone(c2.status()["active"])
        self.assertIsNotNone(c1.status()["active"])
        self.assertTrue(c1.release(r1["token"])["released"])

    def test_different_owner_cannot_acquire_queued_job(self) -> None:
        job = self.coord.enqueue("audit", "pkg", "owner-bound", "owner-a", pid=os.getpid())
        rejected = self.coord.acquire(job["job"]["job_id"], "owner-b", pid=os.getpid())
        self.assertFalse(rejected["acquired"])
        self.assertIsNone(self.coord.status()["active"])
        self.assertEqual(self.coord.status()["queue"][0]["owner"], "owner-a")
        accepted = self.coord.acquire(job["job"]["job_id"], "owner-a", pid=os.getpid())
        self.assertTrue(accepted["acquired"])
        self.coord.release(accepted["token"])

    def test_unknown_remote_owner_is_never_recovered_by_timeout(self) -> None:
        first = self.coord.enqueue("audit", "pkg", "remote-active", "remote", pid=os.getpid())
        first_lease = self.coord.acquire(first["job"]["job_id"], "remote", pid=os.getpid())
        state = self.coord._load()
        state["active"]["host"] = "unverifiable-other-host"
        state["active"]["heartbeat_at"] = 0
        self.coord._save(state)
        second = self.coord.enqueue("audit", "pkg", "local-next", "local", pid=os.getpid())
        result = self.coord.acquire(second["job"]["job_id"], "local", pid=os.getpid())
        self.assertFalse(result["acquired"])
        self.assertTrue(self.coord.validate_token(first_lease["token"]))

    def test_remote_queued_head_and_unknown_pid_are_not_assumed_dead(self) -> None:
        for host, pid in (("unverifiable-other-host", 999999), (socket.gethostname(), 0)):
            with self.subTest(host=host, pid=pid):
                coord = DeviceCoordinator("SERIAL_" + host, self.state_dir, "nonexistent_adb")
                first = coord.enqueue("audit", "pkg", "first", "first", pid=os.getpid())
                state = coord._load()
                state["queue"][0].update(host=host, pid=pid, enqueued_at=0)
                coord._save(state)
                second = coord.enqueue("audit", "pkg", "next", "next", pid=os.getpid())
                self.assertFalse(coord.acquire(second["job"]["job_id"], "next", pid=os.getpid())["acquired"])
                self.assertEqual(coord.status()["queue"][0]["job_id"], first["job"]["job_id"])

    def test_corrupt_active_state_is_not_reset_to_an_available_device(self) -> None:
        first = self.coord.enqueue("audit", "pkg", "first", "first", pid=os.getpid())
        lease = self.coord.acquire(first["job"]["job_id"], "first", pid=os.getpid())
        valid_state = self.coord._load()
        malformed = ["{broken-json", "[]", json.dumps({**valid_state, "serial": "OTHER"}),
                     json.dumps({**valid_state, "active": "invalid"}),
                     json.dumps({**valid_state, "active": {}}),
                     json.dumps({**valid_state, "active": {**valid_state["active"], "serial": "OTHER"}}),
                     json.dumps({**valid_state, "queue": ["invalid"]}),
                     json.dumps({**valid_state, "schema_version": 99})]
        for payload in malformed:
            with self.subTest(payload=payload):
                self.coord.state_file.write_text(payload, encoding="utf-8")
                with self.assertRaises(CoordinatorStateError):
                    self.coord.enqueue("audit", "pkg", "second", "second", pid=os.getpid())
                self.assertEqual(self.coord.state_file.read_text(encoding="utf-8"), payload)
        self.coord._save(valid_state)
        self.assertTrue(self.coord.release(lease["token"])["released"])

    def test_unreadable_state_is_preserved(self) -> None:
        self.coord.enqueue("audit", "pkg", "unreadable", "owner", pid=os.getpid())
        original = self.coord.state_file.read_bytes()
        with patch("device_coordinator.Path.read_text", side_effect=PermissionError("sharing violation")):
            with self.assertRaises(CoordinatorStateError):
                self.coord.enqueue("audit", "pkg", "second", "second", pid=os.getpid())
        self.assertEqual(self.coord.state_file.read_bytes(), original)

    def test_device_inspection_failure_cannot_authorize_recovery(self) -> None:
        first = self.coord.enqueue("audit", "pkg", "dead", "first", pid=999999)
        self.coord.acquire(first["job"]["job_id"], "first", pid=999999)
        second = self.coord.enqueue("audit", "pkg", "next", "next", pid=os.getpid())
        with patch("device_coordinator.subprocess.run", side_effect=OSError("device unreachable")):
            result = self.coord.acquire(second["job"]["job_id"], "next", pid=os.getpid(), check_device=True)
        self.assertFalse(result["acquired"])

    def test_requested_device_inspection_checks_subprocess_failure(self) -> None:
        first = self.coord.enqueue("audit", "pkg", "dead", "first", pid=999999)
        self.coord.acquire(first["job"]["job_id"], "first", pid=999999)
        second = self.coord.enqueue("audit", "pkg", "next", "next", pid=os.getpid())
        for failure in (subprocess.CompletedProcess("adb", 1, "", "offline"), OSError("offline")):
            with self.subTest(failure=type(failure).__name__), patch("device_coordinator.shutil.which", return_value="fake-adb"):
                with patch("device_coordinator.subprocess.run") as run:
                    if isinstance(failure, BaseException):
                        run.side_effect = failure
                    else:
                        run.return_value = failure
                    self.assertFalse(self.coord.acquire(second["job"]["job_id"], "next", pid=os.getpid(), check_device=True)["acquired"])

    def test_windows_process_inspection_errors_do_not_prove_owner_exit(self) -> None:
        import device_coordinator
        if device_coordinator.os.name != "nt":
            self.skipTest("Windows process inspection regression")
        for error_code in (5, 6, 87):
            with self.subTest(error_code=error_code), patch("device_coordinator.ctypes.WinDLL") as dll:
                dll.return_value.OpenProcess.return_value = None
                with patch("device_coordinator.ctypes.get_last_error", return_value=error_code):
                    self.assertEqual(device_coordinator._pid_alive(999999), error_code != 87)
        with patch("device_coordinator.ctypes.WinDLL") as dll:
            dll.return_value.OpenProcess.return_value = 123
            dll.return_value.GetExitCodeProcess.return_value = False
            self.assertTrue(device_coordinator._pid_alive(999999))

    def test_release_and_handover_wait_for_inflight_adb_command(self) -> None:
        first = self.coord.enqueue("audit", "pkg", "first", "first", pid=os.getpid())
        lease = self.coord.acquire(first["job"]["job_id"], "first", pid=os.getpid())
        command_entered = threading.Event()
        finish_command = threading.Event()
        release_started = threading.Event()
        release_finished = threading.Event()
        outcomes = {}

        def fake_run(*args, **kwargs):
            command_entered.set()
            if not finish_command.wait(3):
                raise RuntimeError("test command was not released")
            return subprocess.CompletedProcess(args[0], 0)

        def command():
            try:
                outcomes["command"] = self.coord.adb_exec(lease["token"], ["shell", "echo", "audit"])
            except BaseException as exc:
                outcomes["command_error"] = exc

        def release():
            release_started.set()
            try:
                outcomes["release"] = self.coord.release(lease["token"])
            except BaseException as exc:
                outcomes["release_error"] = exc
            finally:
                release_finished.set()

        with patch("device_coordinator.subprocess.run", side_effect=fake_run):
            command_thread = threading.Thread(target=command)
            release_thread = threading.Thread(target=release)
            command_thread.start()
            try:
                self.assertTrue(command_entered.wait(2))
                release_thread.start()
                self.assertTrue(release_started.wait(2))
                self.assertFalse(release_finished.wait(0.1), "lease released while ADB was still executing")
            finally:
                finish_command.set()
                command_thread.join(3)
                if release_thread.ident is not None:
                    release_thread.join(3)
        self.assertFalse(command_thread.is_alive())
        self.assertFalse(release_thread.is_alive())
        self.assertNotIn("command_error", outcomes)
        self.assertNotIn("release_error", outcomes)
        self.assertEqual(outcomes["command"], 0)
        self.assertTrue(outcomes["release"]["released"])

    def test_broker_rejects_transport_override_and_disruptive_commands(self) -> None:
        job = self.coord.enqueue("audit", "pkg", "guard", "owner", pid=os.getpid())
        lease = self.coord.acquire(job["job"]["job_id"], "owner", pid=os.getpid())
        with patch("device_coordinator.subprocess.run") as run:
            for args in (["-s", "OTHER", "shell", "id"], ["-t", "2", "shell", "id"],
                         ["kill-server"], ["root"], ["reboot"], ["logcat", "--clear"], []):
                with self.subTest(args=args):
                    self.assertNotEqual(self.coord.adb_exec(lease["token"], args), 0)
            run.assert_not_called()
        self.coord.release(lease["token"])

    def test_adb_timeout_releases_execution_guard_without_revoking_lease(self) -> None:
        job = self.coord.enqueue("audit", "pkg", "timeout", "owner", pid=os.getpid())
        lease = self.coord.acquire(job["job"]["job_id"], "owner", pid=os.getpid())
        with patch("device_coordinator.subprocess.run", side_effect=subprocess.TimeoutExpired("adb", 0.1)):
            self.assertEqual(self.coord.adb_exec(lease["token"], ["shell", "echo", "audit"], timeout_sec=0.1), 124)
        self.assertTrue(self.coord.validate_token(lease["token"]))
        self.assertTrue(self.coord.release(lease["token"])["released"])

    def test_adb_timeout_must_be_bounded(self) -> None:
        with patch("device_coordinator.subprocess.run") as run:
            for timeout in (0, -1, float("inf"), float("nan")):
                with self.subTest(timeout=timeout):
                    self.assertEqual(self.coord.adb_exec("unused", ["shell", "echo", "audit"], timeout), 2)
            run.assert_not_called()


if __name__ == "__main__":
    unittest.main(verbosity=2)
