#!/usr/bin/env python3
"""Regression tests for private, idempotent, evidence-gated support intake."""
from contextlib import closing
from datetime import datetime, timezone
import hashlib
import json
import os
from pathlib import Path
from unittest.mock import patch
import tempfile
import unittest

import support_registry as support


class SupportRegistryTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.path = Path(self.temp.name) / "private.sqlite3"
        self.registry = support.SupportRegistry(self.path)
        self.addCleanup(self.registry.close)

    def report(self, source_id="message-1", **values):
        return {"source_id": source_id, "thread_id": "thread-1", "title": "Camera freezes",
                "body": "private report, reporter@example.test, token=secret", **values}

    def add_report(self, channel="gmail", **values):
        self.registry.ingest(channel, [self.report(**values)])
        return self.registry.db.execute("SELECT report_id FROM reports WHERE channel=? ORDER BY created_at DESC", (channel,)).fetchone()[0]

    def test_unchanged_sync_is_idempotent_and_survives_reopen(self):
        self.assertEqual(self.registry.ingest("gmail", [self.report()])["new"], 1)
        with closing(support.SupportRegistry(self.path)) as second:
            self.assertEqual(second.ingest("gmail", [self.report()])["unchanged"], 1)
        self.assertEqual(self.registry.db.execute("SELECT COUNT(*) FROM revisions").fetchone()[0], 1)

    def test_follow_up_updates_keep_previous_evidence_and_reopen_review(self):
        report_id = self.add_report()
        self.registry.transition(report_id, "TRIAGED", {"reason": "reviewed original"})
        self.registry.ingest("gmail", [self.report(body="same thread, new failure details")])
        row = self.registry.get(report_id)
        self.assertEqual(row["status"], "TRIAGED")
        self.assertEqual(row["needs_review"], 1)
        self.assertEqual(self.registry.db.execute("SELECT COUNT(*) FROM revisions").fetchone()[0], 2)

    def test_source_identity_is_channel_scoped(self):
        self.registry.ingest("gmail", [self.report()])
        self.registry.ingest("github", [self.report()])
        self.assertEqual(self.registry.public_summary()["report_count"], 2)

    def test_partial_page_cannot_advance_completed_cursor(self):
        self.registry.ingest("gmail", [self.report()], cursor={"query": "full", "scan_started_at": "2026-12-09T12:00:00Z"}, complete=True)
        self.registry.ingest("gmail", [self.report("message-2")], cursor={"page": "partial"})
        cursor = self.registry.db.execute("SELECT cursor FROM sync_state WHERE channel='gmail'").fetchone()[0]
        self.assertEqual(json.loads(cursor), {"query": "full", "scan_started_at": "2026-12-09T12:00:00Z"})

    def test_invalid_batch_rolls_back_reports_and_cursor_together(self):
        with self.assertRaises(ValueError):
            self.registry.ingest("gmail", [self.report(), {"source_id": "bad"}], cursor={"scan_started_at": "2026-12-09T12:00:00Z"}, complete=True)
        self.assertEqual(self.registry.public_summary()["report_count"], 0)
        self.assertEqual(self.registry.db.execute("SELECT COUNT(*) FROM sync_state").fetchone()[0], 0)

    def test_public_export_never_includes_report_text_addresses_ids_or_headers(self):
        report_id = self.add_report(headers={"from": "reporter@example.test"})
        self.registry.queue_response(report_id, "Private response address and diagnostics")
        summary = json.dumps(self.registry.public_summary())
        for private in ("reporter", "token", "secret", "message-1", "thread-1", report_id, "Private response"):
            self.assertNotIn(private, summary)

    def test_private_storage_rejects_git_checkouts_including_worktrees_and_symlinks(self):
        for name, directory in (("repo", True), ("worktree", False)):
            root = Path(self.temp.name) / name
            root.mkdir()
            if directory:
                (root / ".git").mkdir()
            else:
                (root / ".git").write_text("gitdir: ../repo/.git/worktrees/one")
            with self.assertRaises(ValueError):
                support.SupportRegistry(root / "subdir" / "private.db")
            snapshot = root / "snapshot.json"
            snapshot.write_text("{}")
            with self.assertRaises(ValueError):
                support.read_snapshot(snapshot)

    def test_input_size_is_bounded(self):
        path = Path(self.temp.name) / "huge.json"
        path.write_bytes(b" " * (support.MAX_SNAPSHOT_BYTES + 1))
        with self.assertRaises(ValueError):
            support.read_snapshot(path)

    def test_private_store_directory_and_database_are_owner_only_on_posix(self):
        if os.name == "nt":
            self.skipTest("POSIX permission bits do not describe Windows ACLs")
        import stat
        self.assertEqual(stat.S_IMODE(self.path.parent.stat().st_mode), 0o700)
        self.assertEqual(stat.S_IMODE(self.path.stat().st_mode), 0o600)

    def test_windows_acl_uses_owner_and_system_sids_without_inheritance(self):
        from types import SimpleNamespace
        directory = Path(self.temp.name) / "private-support"
        directory.mkdir(exist_ok=True)
        calls = []

        def fake_run(args, **kwargs):
            calls.append(args)
            return SimpleNamespace(stdout='"HOST\\user","S-1-5-21-1-2-3-1000"\n')

        with patch.object(support.os, "name", "nt"), patch.object(support.subprocess, "run", side_effect=fake_run):
            support.secure_private_directory(directory)
        self.assertEqual(calls[1][1:], [
            str(directory), "/inheritance:r", "/grant:r",
            "*S-1-5-21-1-2-3-1000:(OI)(CI)F", "*S-1-5-18:(OI)(CI)F",
        ])

    def test_runtime_log_hashing_is_bounded_and_streamed(self):
        path = Path(self.temp.name) / "tiny.log"
        path.write_bytes(b"abc")
        self.assertEqual(support.file_digest(path), hashlib.sha256(b"abc").hexdigest())
        with self.assertRaises(ValueError):
            support.file_digest(path, limit=2)

    def test_login_failures_are_p1_in_english_and_vietnamese_but_requests_stay_p3(self):
        english = support.report_metadata("Spotify login failure", "Unable to sign in or register")
        vietnamese = support.report_metadata("[Bug] Không thể đăng nhập", "Đăng nhập hoặc đăng ký đều không khả dụng")
        request = support.report_metadata("feat: add account login shortcut", "Allow easier sign in")
        self.assertEqual(english["severity"], "P1")
        self.assertEqual(vietnamese["severity"], "P1")
        self.assertEqual(request["severity"], "P3")

    def test_generic_exceptions_and_shared_words_do_not_merge_reports(self):
        for source_id, body in (("1", "Camera freezes"), ("2", "Camera freezes")):
            metadata = support.report_metadata("camera", body)
            self.add_report(source_id=source_id, app_package="com.locket.Locket", **{k: v for k, v in metadata.items() if k != "app_package"})
        self.assertEqual(self.registry.duplicate_candidates(), [])

    def test_cross_channel_stack_match_is_candidate_not_resolved_or_merged(self):
        values = {"app_package": "com.zing.zalo", "apk_version": "26.12.01", "crash_fingerprints": ["matching-stack"]}
        self.add_report(channel="gmail", **values)
        self.add_report(channel="github", **values)
        candidates = self.registry.duplicate_candidates()
        self.assertEqual(candidates[0]["relation"], "PROBABLE_DUPLICATE")
        self.assertEqual(self.registry.public_summary()["by_status"], {"NEW": 2})

    def test_missing_or_different_package_cannot_be_duplicate(self):
        self.add_report(channel="gmail", crash_fingerprints=["same"])
        self.add_report(channel="github", app_package="com.other", crash_fingerprints=["same"])
        self.assertEqual(self.registry.duplicate_candidates(), [])

    def test_different_apk_versions_only_mark_related(self):
        self.add_report(channel="gmail", app_package="com.app", apk_version="1", crash_fingerprints=["same"])
        self.add_report(channel="github", app_package="com.app", apk_version="2", crash_fingerprints=["same"])
        self.assertEqual(self.registry.duplicate_candidates()[0]["relation"], "RELATED")

    def test_skip_from_new_to_resolved_and_fake_verified_are_rejected(self):
        report_id = self.add_report()
        with self.assertRaises(ValueError):
            self.registry.transition(report_id, "RESOLVED", {"reason": "build passed"})
        for state in ("TRIAGED", "REPRODUCING", "REPRODUCED", "ROOT_CAUSE_IDENTIFIED", "FIXING", "BUILDING", "QUEUED_FOR_DEVICE", "TESTING"):
            self.registry.transition(report_id, state, {"reason": "controlled fixture"})
        with self.assertRaises(ValueError):
            self.registry.transition(report_id, "VERIFIED", {"reason": "only build passed"})
        self.assertEqual(self.registry.get(report_id)["status"], "TESTING")

    def test_idempotent_status_transition_does_not_repeat_audit_event(self):
        report_id = self.add_report()
        self.registry.transition(report_id, "TRIAGED", {"reason": "review"})
        self.registry.transition(report_id, "TRIAGED", {"reason": "retry"})
        self.assertEqual(self.registry.db.execute("SELECT COUNT(*) FROM transitions").fetchone()[0], 1)

    def test_draft_queue_is_idempotent_and_records_real_provider_id(self):
        report_id = self.add_report()
        first = self.registry.queue_response(report_id, "Need reproduction steps")
        second = self.registry.queue_response(report_id, "Need reproduction steps")
        self.assertEqual(first, second)
        claim = self.registry.claim_response(first)
        self.registry.record_draft(first, "provider-draft-1", claim)
        self.registry.record_draft(first, "provider-draft-1", claim)
        self.assertEqual(self.registry.public_summary()["responses"], {"DRAFTED": 1})
        with self.assertRaises(ValueError):
            self.registry.record_draft(first, "duplicate-draft-2", claim)

    def test_new_reply_invalidates_pending_draft(self):
        report_id = self.add_report()
        key = self.registry.queue_response(report_id, "old answer")
        claim = self.registry.claim_response(key)
        self.registry.ingest("gmail", [self.report(body="new relevant details")])
        self.assertFalse(self.registry.record_draft(key, "stale-draft", claim))

    def test_deleted_stale_draft_can_be_reconciled_before_new_claim(self):
        first_report = self.add_report()
        old_key = self.registry.queue_response(first_report, "old reply")
        old_claim = self.registry.claim_response(old_key)
        self.registry.record_draft(old_key, "provider-draft-old", old_claim)
        self.registry.ingest("gmail", [self.report("new-message", body="follow-up")])
        followup = self.registry.queue_response(first_report, "current reply")
        with self.assertRaises(ValueError):
            self.registry.claim_response(followup)
        evidence = {
            "action": "delete_and_confirm_absent", "draft_id": "provider-draft-old",
            "thread_id": "thread-1", "checked_at": datetime.now(timezone.utc).isoformat(),
            "provider_result": "draft_absent_after_delete",
        }
        self.registry.reconcile_deleted_draft(old_key, evidence)
        self.assertEqual(self.registry.db.execute("SELECT status FROM responses WHERE response_key=?", (old_key,)).fetchone()[0], "RECONCILED")
        self.registry.claim_response(followup)

    def test_unknown_draft_creation_without_provider_id_cannot_be_reconciled_as_absent(self):
        report_id = self.add_report()
        key = self.registry.queue_response(report_id, "possibly created")
        claim = self.registry.claim_response(key)
        self.add_report(source_id="reply-after-unknown", body="follow-up")
        followup = self.registry.queue_response(report_id, "current response")
        with self.assertRaises(ValueError):
            self.registry.reconcile_deleted_draft(key, {
                "action": "delete_and_confirm_absent", "draft_id": None,
                "thread_id": "thread-1", "checked_at": datetime.now(timezone.utc).isoformat(),
                "provider_result": "draft_absent_after_delete",
            })
        with self.assertRaises(ValueError):
            self.registry.claim_response(followup)
        evidence = {
            "action": "create_terminal_no_draft", "provider_operation_id": "terminal-operation-1",
            "operation_status": "FAILED", "thread_id": "thread-1",
            "checked_at": datetime.now(timezone.utc).isoformat(), "provider_result": "terminal_no_draft",
        }
        self.registry.reconcile_terminal_no_draft(key, claim, evidence)
        self.registry.claim_response(followup)

    def test_github_comment_count_is_not_full_comment_evidence(self):
        with self.assertRaises(ValueError):
            support.github_reports([{"number": 32, "comments": 5}])
        reports = support.github_reports([{"number": 32, "body": "camera", "comments": [{"body": "new bug"}]}])
        self.assertEqual(reports[0]["comments"][0]["body"], "new bug")

    def test_gmail_mailbox_and_application_metadata(self):
        with self.assertRaises(ValueError):
            support.gmail_reports({"mailbox": "wrong@example.test", "messages": []}, "support@example.test")
        body = "- **App:** Maps X0R (`app.zaxor.android.apps.maps`)\n- **App Version:** `1.2 (3)`\n- **Patch Bundle:** `v1.82.1`\n"
        report = support.gmail_reports({"mailbox": "support@example.test", "messages": [{"id": "m", "thread_id": "t", "headers": {"subject": "report"}, "body": body}]}, "support@example.test")[0]
        self.assertEqual(report["app_package"], "app.zaxor.android.apps.maps")
        self.assertEqual(report["apk_version"], "1.2 (3)")
        self.assertEqual(report["bundle_version"], "v1.82.1")

    def test_real_gmail_reply_with_new_id_invalidates_earlier_draft_claim(self):
        report_id = self.add_report()
        response = self.registry.queue_response(report_id, "older reply")
        claim = self.registry.claim_response(response)
        self.registry.ingest("gmail", [self.report("new-message-in-same-thread", body="New details")])
        self.assertFalse(self.registry.record_draft(response, "provider-draft", claim))
        self.assertEqual(self.registry.get(report_id)["needs_review"], 1)

    def test_changed_thread_cannot_create_second_draft_while_first_outcome_is_unknown(self):
        report_id = self.add_report()
        old = self.registry.queue_response(report_id, "old draft")
        claim = self.registry.claim_response(old)
        new_report = self.add_report(source_id="new-reply", body="follow-up")
        fresh = self.registry.queue_response(new_report, "updated draft")
        with self.assertRaises(ValueError):
            self.registry.claim_response(fresh)
        self.assertFalse(self.registry.record_draft(old, "late-provider-draft", claim))
        self.assertEqual(self.registry.db.execute("SELECT provider_id FROM responses WHERE response_key=?", (old,)).fetchone()[0], "late-provider-draft")
        with self.assertRaises(ValueError):
            self.registry.claim_response(fresh)

    def test_same_thread_can_only_have_one_draft_creation_claim(self):
        first = self.add_report()
        second = self.add_report(source_id="reply-2")
        key = self.registry.queue_response(first, "response to this thread")
        self.assertEqual(key, self.registry.queue_response(second, "response to this thread"))
        claim = self.registry.claim_response(key)
        with closing(support.SupportRegistry(self.path)) as other:
            with self.assertRaises(ValueError):
                other.claim_response(key)
        with self.assertRaises(ValueError):
            self.registry.record_draft(key, "foreign-draft", "wrong-claim")
        self.registry.record_draft(key, "provider-draft", claim)

    def test_retriage_clears_review_after_same_status_or_verified_status(self):
        report_id = self.add_report()
        self.registry.transition(report_id, "TRIAGED", {"reason": "first review"})
        self.registry.ingest("gmail", [self.report(body="updated")])
        self.registry.transition(report_id, "TRIAGED", {"reason": "reviewed update"})
        self.assertEqual(self.registry.get(report_id)["needs_review"], 0)
        # Fixture models an old verified record, not genuine runtime verification.
        self.registry.db.execute("UPDATE reports SET status='VERIFIED',needs_review=1 WHERE report_id=?", (report_id,))
        self.registry.db.commit()
        self.registry.transition(report_id, "TRIAGED", {"reason": "new evidence invalidated acceptance"})
        self.assertEqual(self.registry.get(report_id)["status"], "TRIAGED")

    def test_review_acknowledgment_clears_thread_flag_without_changing_blocked_status(self):
        report_id = self.add_report(channel="github", source_id="48", updated_at="2026-12-09T20:00:00Z")
        self.registry.transition(report_id, "TRIAGED", {"reason": "confirmed missing import flow"})
        self.registry.transition(report_id, "FIXING", {
            "reason": "implementation authorized by this feature report",
            "work_type": "feature_request", "source_commit": "a" * 40,
            "work_item_url": "https://github.com/k4z3x0r/kazexor-patches/pull/35",
        })
        self.registry.transition(report_id, "BUILDING", {"reason": "source compiled; runtime pending"})
        self.registry.transition(report_id, "BLOCKED", {"reason": "device runtime acceptance is queued"})
        self.registry.ingest("github", [self.report(
            source_id="48", updated_at="2026-12-09T21:00:00Z", body="reporter confirmed the missing UI flow")])
        row = self.registry.get(report_id)
        evidence = {
            "reason": "Read the complete updated issue thread; build state remains blocked pending runtime acceptance.",
            "content_hash": row["content_hash"],
            "thread_revision": self.registry.thread_revision(row),
        }

        result = self.registry.review_thread(report_id, evidence)

        self.assertEqual(result, {"status": "BLOCKED", "needs_review": False, "reviewed_reports": 1})
        self.assertEqual(self.registry.get(report_id)["status"], "BLOCKED")
        self.assertEqual(self.registry.get(report_id)["needs_review"], 0)
        self.assertEqual(self.registry.db.execute(
            "SELECT COUNT(*) FROM review_events WHERE report_id=?", (report_id,)).fetchone()[0], 1)

    def test_review_acknowledgment_rejects_stale_source_revision(self):
        report_id = self.add_report(channel="github", source_id="48")
        row = self.registry.get(report_id)
        stale = {"reason": "reviewed old issue state", "content_hash": row["content_hash"],
                 "thread_revision": self.registry.thread_revision(row)}
        self.registry.ingest("github", [self.report(source_id="48", body="new reporter details")])

        with self.assertRaisesRegex(ValueError, "current report and complete thread revision"):
            self.registry.review_thread(report_id, stale)

        self.assertEqual(self.registry.get(report_id)["needs_review"], 1)

    def test_review_acknowledgment_covers_every_report_in_a_thread(self):
        self.registry.ingest("gmail", [self.report(source_id="message-1")])
        self.registry.ingest("gmail", [self.report(source_id="message-2", body="follow-up")])
        first = self.registry.db.execute(
            "SELECT * FROM reports WHERE channel=? AND source_id=?", ("gmail", "message-1")).fetchone()
        evidence = {
            "reason": "Read the full current Gmail thread including its follow-up.",
            "content_hash": first["content_hash"],
            "thread_revision": self.registry.thread_revision(first),
        }

        result = self.registry.review_thread(first["report_id"], evidence)

        self.assertEqual(result["reviewed_reports"], 2)
        self.assertEqual(self.registry.db.execute(
            "SELECT COUNT(*) FROM reports WHERE channel=? AND thread_id=? AND needs_review=1",
            ("gmail", "thread-1")).fetchone()[0], 0)
        self.assertEqual(self.registry.db.execute(
            "SELECT COUNT(*) FROM review_events WHERE thread_revision=?", (evidence["thread_revision"],)).fetchone()[0], 2)

    def test_source_confirmed_feature_request_can_enter_fixing_with_evidence(self):
        report_id = self.add_report(channel="github", source_id="48", title="Discord appearance imports")
        self.registry.transition(report_id, "TRIAGED", {"reason": "reviewed feature request"})
        with self.assertRaisesRegex(ValueError, "feature-request evidence"):
            self.registry.transition(report_id, "FIXING", {"reason": "starting implementation"})
        evidence = {
            "reason": "Missing import UI was confirmed against the released source.",
            "work_type": "feature_request",
            "source_commit": "a" * 40,
            "work_item_url": "https://github.com/k4z3x0r/kazexor-patches/pull/35",
        }
        self.registry.transition(report_id, "FIXING", evidence)
        self.assertEqual(self.registry.get(report_id)["status"], "FIXING")

    def test_later_failure_invalidates_exact_runtime_acceptance(self):
        report_id = self.add_report()
        for state in ("TRIAGED", "REPRODUCING", "REPRODUCED", "ROOT_CAUSE_IDENTIFIED", "FIXING", "BUILDING", "QUEUED_FOR_DEVICE", "TESTING"):
            self.registry.transition(report_id, state, {"reason": "synthetic acceptance fixture"})
        log_path = Path(self.temp.name) / "runtime.log"
        log_path.write_bytes(b"observed workflow passed")
        source_commit = "a" * 40
        apk_sha256 = "b" * 64
        bundle_sha256 = "c" * 64
        test_command = "synthetic runtime workflow"
        environment = "isolated unit test fixture"
        observed_result = "all fixture steps passed"
        evidence = {
            "reason": "fixture only", "source_commit": source_commit,
            "apk_sha256": apk_sha256, "bundle_sha256": bundle_sha256,
            "test_command": test_command, "test_result_path": str(Path(self.temp.name) / "result.json"),
            "environment": environment, "observed_result": observed_result,
        }
        result = {
            "status": "PASS", "verification_scope": "runtime_workflow", "report_id": report_id,
            "content_hash": self.registry.get(report_id)["content_hash"],
            "thread_revision": self.registry.thread_revision(self.registry.get(report_id)),
            "source_commit": source_commit, "apk_sha256": apk_sha256,
            "bundle_sha256": bundle_sha256, "test_command": test_command,
            "environment": environment, "observed_result": observed_result,
            "steps": [{"name": "workflow", "result": "PASS"}],
            "log_evidence": [{"path": str(log_path), "sha256": hashlib.sha256(log_path.read_bytes()).hexdigest()}],
        }
        Path(evidence["test_result_path"]).write_text(json.dumps(result), encoding="utf-8")
        self.registry.transition(report_id, "VERIFIED", evidence)
        self.registry.current_acceptance(self.registry.get(report_id))
        self.registry.transition(report_id, "FAILED", {"reason": "later regression observed"})
        with self.assertRaises(ValueError):
            self.registry.current_acceptance(self.registry.get(report_id))
        with self.assertRaises(ValueError):
            self.registry.transition(report_id, "RELEASE_PENDING", {"reason": "stale acceptance"})

    def test_older_snapshot_cannot_overwrite_newer_payload_or_cursor(self):
        self.registry.ingest("github", [self.report(updated_at="2026-12-09T12:00:00Z")], cursor={"scan_started_at": "2026-12-09T12:00:00Z"}, complete=True)
        result = self.registry.ingest("github", [self.report(body="older content", updated_at="2026-12-08T12:00:00Z")], cursor={"scan_started_at": "2026-12-08T12:00:00Z"}, complete=True)
        self.assertEqual(result["stale"], 1)
        self.assertNotIn("older content", self.registry.db.execute("SELECT payload FROM reports").fetchone()[0])
        self.assertIn("2026-12-09", self.registry.db.execute("SELECT cursor FROM sync_state").fetchone()[0])

    def test_complete_scan_requires_authoritative_start_time(self):
        for cursor in (None, {}, {"scan_started_at": "not-a-timestamp"}, {"scan_started_at": "2026-12-09T12:00:00"}):
            with self.assertRaises(ValueError):
                self.registry.ingest("gmail", [self.report()], cursor=cursor, complete=True)

    def test_missing_comments_cannot_establish_complete_issue_intake(self):
        with self.assertRaises(ValueError):
            support.github_reports([{"number": 42, "title": "unread comments"}])

    def test_blocked_response_path_cannot_skip_runtime_and_release_acceptance(self):
        report_id = self.add_report()
        for state in ("TRIAGED", "BLOCKED", "RESPONSE_PENDING"):
            self.registry.transition(report_id, state, {"reason": "synthetic shortcut"})
        with self.assertRaises(ValueError):
            self.registry.transition(report_id, "RESPONDED", {"reason": "arbitrary ID", "response_id": "invented"})
        # Even a delivered information reply does not establish a released fix.
        key = self.registry.queue_response(report_id, "more information needed")
        revision = self.registry.thread_revision(self.registry.get(report_id))
        self.registry.db.execute("UPDATE responses SET status='DELIVERED',provider_id='fixture-sent',content_hash=? WHERE response_key=?", (revision, key))
        self.registry.db.commit()
        self.registry.transition(report_id, "RESPONDED", {"reason": "information reply delivered", "response_id": "fixture-sent"})
        # An information reply is still not a verified, released bug correction.
        with self.assertRaises(ValueError):
            self.registry.transition(report_id, "RESOLVED", {"reason": "no released fix", "response_id": "fixture-sent"})


if __name__ == "__main__":
    unittest.main()
