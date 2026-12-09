#!/usr/bin/env python3
"""Private, transactional Gmail/GitHub support intake. Never sends or closes reports.

Connector snapshots are ingested locally; no OAuth secrets are read by this module.
Public exports contain aggregate counts only, never report text or mailbox identifiers.
"""
from __future__ import annotations

import argparse
from collections import Counter
from contextlib import closing, contextmanager
from datetime import datetime, timezone
import hashlib
import json
import os
from pathlib import Path
import re
import sqlite3
import secrets
import subprocess
from typing import Any

from crash_triage_engine import extract_crashes_from_text

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_STORE = Path(os.environ.get("LOCALAPPDATA", Path.home() / ".local/share")) / "KazeXor/private-support/support.sqlite3"
MAX_SNAPSHOT_BYTES = 20 * 1024 * 1024
MAX_LOG_BYTES = 64 * 1024 * 1024
STATES = set("NEW TRIAGED DUPLICATE NEEDS_INFORMATION REPRODUCING REPRODUCED ROOT_CAUSE_IDENTIFIED FIXING BUILDING QUEUED_FOR_DEVICE TESTING FAILED RETESTING VERIFIED RELEASE_PENDING RELEASED RESPONSE_PENDING RESPONDED RESOLVED BLOCKED NOT_PLANNED".split())
NEXT = {
    "NEW": {"TRIAGED"},
    "TRIAGED": {"DUPLICATE", "NEEDS_INFORMATION", "REPRODUCING", "FIXING", "BLOCKED", "NOT_PLANNED"},
    "NEEDS_INFORMATION": {"TRIAGED", "REPRODUCING", "BLOCKED"},
    "REPRODUCING": {"REPRODUCED", "NEEDS_INFORMATION", "BLOCKED"},
    "REPRODUCED": {"ROOT_CAUSE_IDENTIFIED", "NEEDS_INFORMATION"},
    "ROOT_CAUSE_IDENTIFIED": {"FIXING", "BLOCKED"},
    "FIXING": {"BUILDING", "BLOCKED"},
    "BUILDING": {"QUEUED_FOR_DEVICE", "FAILED", "BLOCKED"},
    "QUEUED_FOR_DEVICE": {"TESTING", "BLOCKED"},
    "TESTING": {"VERIFIED", "FAILED", "BLOCKED"},
    "FAILED": {"FIXING", "RETESTING", "BLOCKED"},
    "RETESTING": {"VERIFIED", "FAILED", "BLOCKED"},
    "VERIFIED": {"RELEASE_PENDING", "FAILED"},
    "RELEASE_PENDING": {"RELEASED", "FAILED", "BLOCKED"},
    "RELEASED": {"RESPONSE_PENDING", "FAILED"},
    "RESPONSE_PENDING": {"RESPONDED", "BLOCKED"},
    "RESPONDED": {"RESOLVED", "NEEDS_INFORMATION"},
    "DUPLICATE": {"TRIAGED"},
    "BLOCKED": {"TRIAGED", "FIXING", "REPRODUCING", "RETESTING", "RESPONSE_PENDING"},
    "NOT_PLANNED": {"TRIAGED"},
    "RESOLVED": {"TRIAGED"},
}


def now() -> str:
    return datetime.now(timezone.utc).isoformat()


def source_time(value: Any) -> float | None:
    if not value:
        return None
    value = str(value)
    try:
        if value.isdigit():
            return int(value) / 1000
        stamp = datetime.fromisoformat(value.replace("Z", "+00:00"))
        return stamp.timestamp() if stamp.tzinfo else None
    except ValueError:
        return None


def digest(value: Any) -> str:
    return hashlib.sha256(json.dumps(value, sort_keys=True, ensure_ascii=False).encode("utf-8")).hexdigest()


def file_digest(path: Path, limit: int = MAX_LOG_BYTES) -> str:
    hasher = hashlib.sha256()
    size = 0
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            size += len(chunk)
            if size > limit:
                raise ValueError("Runtime log evidence exceeds size limit")
            hasher.update(chunk)
    return hasher.hexdigest()


@contextmanager
def transaction(db: sqlite3.Connection):
    # Lock before reading state, not only at the first write: two workers must
    # not both transition from the same stale status or create duplicate intake.
    db.execute("BEGIN IMMEDIATE")
    try:
        yield
        db.commit()
    except BaseException:
        db.rollback()
        raise


def private_path(path: Path) -> Path:
    resolved = path.expanduser().resolve()
    # A worktree .git file is as important as a conventional .git directory.
    if any((parent / ".git").exists() for parent in (resolved.parent, *resolved.parents)):
        raise ValueError("Private support data must be outside every Git checkout")
    return resolved


def windows_user_sid() -> str:
    identity = subprocess.run(
        ["whoami", "/user", "/fo", "csv", "/nh"],
        check=True, capture_output=True, text=True, encoding="utf-8",
    ).stdout
    owner_sids = set(re.findall(r"\bS-1-\d+(?:-\d+)+\b", identity))
    if len(owner_sids) != 1:
        raise RuntimeError("Cannot identify the current Windows user SID")
    return owner_sids.pop()


def secure_private_directory(path: Path, owner_sid: str | None = None) -> None:
    """Limit the private store directory to its owner and SYSTEM."""
    if os.name == "nt":
        owner_sid = owner_sid or windows_user_sid()
        subprocess.run(
            ["icacls", str(path), "/inheritance:r", "/grant:r",
             f"*{owner_sid}:(OI)(CI)F", "*S-1-5-18:(OI)(CI)F"],
            check=True, capture_output=True, text=True, encoding="utf-8",
        )
    else:
        os.chmod(path, 0o700)


def secure_private_file(path: Path, owner_sid: str | None = None) -> None:
    """Limit an existing database file before SQLite opens it."""
    if os.name == "nt":
        owner_sid = owner_sid or windows_user_sid()
        subprocess.run(
            ["icacls", str(path), "/inheritance:r", "/grant:r",
             f"*{owner_sid}:F", "*S-1-5-18:F"],
            check=True, capture_output=True, text=True, encoding="utf-8",
        )
    else:
        os.chmod(path, 0o600)


def read_snapshot(path: Path) -> Any:
    # Reject public-checkout input too: a mail snapshot should never enter Git.
    path = private_path(path)
    with path.open("rb") as fh:
        content = fh.read(MAX_SNAPSHOT_BYTES + 1)
    if len(content) > MAX_SNAPSHOT_BYTES:
        raise ValueError("Support snapshot exceeds size limit")
    return json.loads(content.decode("utf-8"))


def markdown_field(text: str, name: str) -> str | None:
    match = re.search(r"(?im)^[-* ]*\*\*" + re.escape(name) + r":\*\*\s*`?([^`\r\n]+)", text)
    return match.group(1).strip() if match else None


def report_metadata(title: str, body: str) -> dict[str, Any]:
    match = re.search(r"\*\*App:\*\*[^\n]*`([a-zA-Z][\w.]+)`", body)
    package = match.group(1) if match else None
    if not package:
        match = re.search(r"(?im)^(?:Package|process|pkg)\s*[:=]\s*([a-zA-Z][\w.]+)", body)
        package = match.group(1) if match else None
    events = extract_crashes_from_text(title + "\n" + body, "private-intake")
    # Generic symptom-only fingerprints must never assert common root cause.
    crashes = [event for event in events if event.get("exception") and event.get("top_frames")]
    priorities = [event["severity"] for event in events]
    feature_request = "feature request" in title.lower() or title.lower().startswith("feat")
    login_failure = bool(re.search(
        r"(?:\b(?:cannot|can't|unable to|failed to)\s+(?:log\s*in|sign\s*in|register|sign\s*up)\b"
        r"|\b(?:login|sign[ -]?in|registration)\s+(?:failure|failed|unavailable)\b"
        r"|không\s+(?:thể|được)\s+(?:đăng nhập|đăng ký)"
        r"|(?:đăng nhập|đăng ký).{0,40}(?:thất bại|không khả dụng|không được))",
        title + "\n" + body, re.IGNORECASE,
    ))
    if login_failure:
        priorities.append("P1")
    return {
        "app_package": package,
        "apk_version": markdown_field(body, "App Version"),
        "bundle_version": markdown_field(body, "Patch Bundle"),
        "android": markdown_field(body, "Android"),
        "enabled_patches": markdown_field(body, "Active Flags"),
        "category": "FEATURE_REQUEST" if feature_request else "REPORT",
        "severity": "P3" if feature_request else min(priorities, default="P2"),
        "crash_fingerprints": sorted({event["fingerprint"] for event in crashes}),
        "root_cause": None,
        "root_cause_status": "NOT_IDENTIFIED",
    }


def gmail_reports(snapshot: dict[str, Any], expected_mailbox: str | None = None) -> list[dict[str, Any]]:
    """Normalize the minimal private connector export, preserving original text."""
    expected_mailbox = expected_mailbox or os.environ.get("KAZEXOR_SUPPORT_MAILBOX")
    if not expected_mailbox or snapshot.get("mailbox") != expected_mailbox:
        raise ValueError("Unexpected support mailbox")
    reports = []
    for message in snapshot["messages"]:
        headers = message.get("headers") or {}
        title = headers.get("subject", "")
        body = message.get("body", "")
        reports.append({
            "source_id": message["id"], "thread_id": message["thread_id"],
            "updated_at": str(message.get("timestamp") or ""),
            "title": title, "body": body, "url": message.get("url"),
            "headers": headers, "attachments": message.get("attachments", []),
            **report_metadata(title, body),
        })
    return reports


def github_reports(issues: list[dict[str, Any]]) -> list[dict[str, Any]]:
    reports = []
    for issue in issues:
        number = issue.get("issue_number", issue.get("number"))
        if number is None or issue.get("pull_request"):
            continue
        comments = issue.get("comments")
        if not isinstance(comments, list):
            raise ValueError("Full issue comments are required; a comment count is insufficient")
        title, body = issue.get("title", ""), issue.get("body") or ""
        combined = body + "\n" + "\n".join(comment.get("body") or "" for comment in comments)
        reports.append({
            "source_id": str(number), "thread_id": str(number),
            "updated_at": issue.get("updated_at", issue.get("updatedAt", "")),
            "title": title, "body": body, "comments": comments,
            "url": issue.get("url", issue.get("html_url")),
            "source_state": issue.get("state"),
            **report_metadata(title, combined),
        })
    return reports


class SupportRegistry:
    def __init__(self, path: Path = DEFAULT_STORE):
        self.path = private_path(path)
        self.path.parent.mkdir(parents=True, exist_ok=True, mode=0o700)
        if os.name == "nt":
            owner_sid = windows_user_sid()
            secure_private_directory(self.path.parent, owner_sid)
            if self.path.exists():
                secure_private_file(self.path, owner_sid)
        else:
            secure_private_directory(self.path.parent)
            if self.path.exists():
                secure_private_file(self.path)
        self.db = sqlite3.connect(self.path, timeout=30)
        try:
            self.db.row_factory = sqlite3.Row
            secure_private_file(self.path, owner_sid if os.name == "nt" else None)
            self.db.executescript("""
                CREATE TABLE IF NOT EXISTS reports (
                    report_id TEXT PRIMARY KEY, channel TEXT NOT NULL, source_id TEXT NOT NULL,
                    thread_id TEXT NOT NULL, content_hash TEXT NOT NULL, payload TEXT NOT NULL,
                    status TEXT NOT NULL DEFAULT 'NEW', needs_review INTEGER NOT NULL DEFAULT 1,
                    created_at TEXT NOT NULL, updated_at TEXT NOT NULL,
                    UNIQUE(channel, source_id));
                CREATE TABLE IF NOT EXISTS revisions (
                    report_id TEXT NOT NULL, content_hash TEXT NOT NULL, payload TEXT NOT NULL,
                    observed_at TEXT NOT NULL, PRIMARY KEY(report_id, content_hash));
                CREATE TABLE IF NOT EXISTS sync_state (
                    channel TEXT PRIMARY KEY, cursor TEXT NOT NULL, completed_at TEXT NOT NULL);
                CREATE TABLE IF NOT EXISTS transitions (
                    id INTEGER PRIMARY KEY, report_id TEXT NOT NULL, previous TEXT NOT NULL,
                    next TEXT NOT NULL, evidence TEXT NOT NULL, created_at TEXT NOT NULL);
                CREATE TABLE IF NOT EXISTS review_events (
                    id INTEGER PRIMARY KEY, report_id TEXT NOT NULL, content_hash TEXT NOT NULL,
                    thread_revision TEXT NOT NULL, evidence TEXT NOT NULL, reviewed_at TEXT NOT NULL);
                CREATE TABLE IF NOT EXISTS responses (
                    response_key TEXT PRIMARY KEY, report_id TEXT NOT NULL, content_hash TEXT NOT NULL,
                    body TEXT NOT NULL, status TEXT NOT NULL, provider_id TEXT, created_at TEXT NOT NULL);
                CREATE TABLE IF NOT EXISTS response_events (
                    id INTEGER PRIMARY KEY, response_key TEXT NOT NULL, action TEXT NOT NULL,
                    evidence TEXT NOT NULL, created_at TEXT NOT NULL);
            """)
            with transaction(self.db):
                if "claim_token" not in {column[1] for column in self.db.execute("PRAGMA table_info(responses)")}:
                    self.db.execute("ALTER TABLE responses ADD COLUMN claim_token TEXT")
        except BaseException:
            self.db.close()
            raise

    def close(self) -> None:
        self.db.close()

    def ingest(self, channel: str, reports: list[dict[str, Any]], cursor: Any = None,
               complete: bool = False) -> dict[str, int]:
        if channel not in {"gmail", "github", "local"}:
            raise ValueError("Unsupported support channel")
        if complete and (not isinstance(cursor, dict) or source_time(cursor.get("scan_started_at")) is None):
            raise ValueError("Completed synchronization requires a timezone-aware scan_started_at cursor")
        counts = {"new": 0, "updated": 0, "unchanged": 0, "stale": 0}
        with transaction(self.db):
            for report in reports:
                if not all(isinstance(report.get(key), str) and report[key] for key in ("source_id", "thread_id")):
                    raise ValueError("Every report requires immutable source and thread identifiers")
                content_hash = digest(report)
                old = self.db.execute("SELECT * FROM reports WHERE channel=? AND source_id=?",
                                      (channel, report["source_id"])).fetchone()
                if old:
                    before = source_time(json.loads(old["payload"]).get("updated_at"))
                    after = source_time(report.get("updated_at"))
                    if before is not None and (after is None or after < before):
                        counts["stale"] += 1
                        continue
                if old and old["content_hash"] == content_hash:
                    counts["unchanged"] += 1
                    continue
                report_id = old["report_id"] if old else "XOR-" + digest([channel, report["source_id"]])[:20]
                payload = json.dumps(report, ensure_ascii=False, sort_keys=True)
                stamp = now()
                self.db.execute("INSERT OR IGNORE INTO revisions VALUES (?,?,?,?)",
                                (report_id, content_hash, payload, stamp))
                if old:
                    self.db.execute("UPDATE reports SET content_hash=?,payload=?,needs_review=1,updated_at=? WHERE report_id=?",
                                    (content_hash, payload, stamp, report_id))
                    counts["updated"] += 1
                else:
                    self.db.execute("INSERT INTO reports VALUES (?,?,?,?,?,?,'NEW',1,?,?)",
                                    (report_id, channel, report["source_id"], report["thread_id"], content_hash, payload, stamp, stamp))
                    counts["new"] += 1
                # Gmail replies have new message IDs in the existing thread. Any
                # changed/new message invalidates pending replies to older messages.
                self.db.execute("UPDATE reports SET needs_review=1 WHERE channel=? AND thread_id=?",
                                (channel, report["thread_id"]))
                self.db.execute("UPDATE responses SET status='STALE' WHERE report_id IN (SELECT report_id FROM reports WHERE channel=? AND thread_id=?) AND status IN ('DRAFT_PENDING','DRAFTED','DRAFT_CREATING')",
                                (channel, report["thread_id"]))
            # Partial pages may be retried idempotently but cannot advance a completed scan.
            if complete:
                old_cursor = self.db.execute("SELECT cursor FROM sync_state WHERE channel=?", (channel,)).fetchone()
                before = source_time(json.loads(old_cursor[0]).get("scan_started_at")) if old_cursor else None
                if before is None or source_time(cursor["scan_started_at"]) >= before:
                    self.db.execute("INSERT INTO sync_state VALUES (?,?,?) ON CONFLICT(channel) DO UPDATE SET cursor=excluded.cursor,completed_at=excluded.completed_at",
                                    (channel, json.dumps(cursor), now()))
        return counts

    def get(self, report_id: str) -> sqlite3.Row:
        row = self.db.execute("SELECT * FROM reports WHERE report_id=?", (report_id,)).fetchone()
        if not row:
            raise ValueError("Unknown support report")
        return row

    def thread_revision(self, report: sqlite3.Row) -> str:
        rows = self.db.execute("SELECT source_id,content_hash FROM reports WHERE channel=? AND thread_id=? ORDER BY source_id",
                               (report["channel"], report["thread_id"]))
        return digest([list(row) for row in rows])

    def review_thread(self, report_id: str, evidence: dict[str, Any]) -> dict[str, Any]:
        if not isinstance(evidence, dict) or not isinstance(evidence.get("reason"), str) or not evidence["reason"].strip():
            raise ValueError("A review requires an evidence reason")
        with transaction(self.db):
            row = self.get(report_id)
            revision = self.thread_revision(row)
            if evidence.get("content_hash") != row["content_hash"] or evidence.get("thread_revision") != revision:
                raise ValueError("Review evidence must match the current report and complete thread revision")
            members = list(self.db.execute(
                "SELECT * FROM reports WHERE channel=? AND thread_id=? ORDER BY source_id",
                (row["channel"], row["thread_id"])))
            pending = [member for member in members if member["needs_review"]]
            if pending:
                stamp = now()
                for member in pending:
                    self.db.execute(
                        "INSERT INTO review_events(report_id,content_hash,thread_revision,evidence,reviewed_at) VALUES (?,?,?,?,?)",
                        (member["report_id"], member["content_hash"], revision, json.dumps(evidence, sort_keys=True), stamp))
                self.db.execute("UPDATE reports SET needs_review=0,updated_at=? WHERE channel=? AND thread_id=?",
                                (stamp, row["channel"], row["thread_id"]))
            return {"status": row["status"], "needs_review": False, "reviewed_reports": len(pending)}

    def current_acceptance(self, report: sqlite3.Row) -> dict[str, Any]:
        accepted = self.db.execute("SELECT id,evidence FROM transitions WHERE report_id=? AND next='VERIFIED' ORDER BY id DESC LIMIT 1", (report["report_id"],)).fetchone()
        if not accepted:
            raise ValueError("No runtime acceptance is recorded")
        evidence = json.loads(accepted["evidence"])
        invalidated = self.db.execute("SELECT 1 FROM transitions WHERE report_id=? AND id>? AND next IN ('FAILED','TRIAGED','FIXING','RETESTING') LIMIT 1",
                                      (report["report_id"], accepted["id"])).fetchone()
        if invalidated or evidence.get("thread_revision") != self.thread_revision(report):
            raise ValueError("Earlier acceptance was invalidated by later failures or evidence")
        return evidence

    def transition(self, report_id: str, state: str, evidence: dict[str, Any]) -> None:
        with transaction(self.db):
            row = self.get(report_id)
            if state == row["status"] and not (row["needs_review"] and state == "TRIAGED"):
                return
            if state not in STATES or (state not in NEXT.get(row["status"], set()) and not (row["needs_review"] and state == "TRIAGED")):
                raise ValueError("Invalid support state transition")
            if not evidence.get("reason"):
                raise ValueError("A state transition requires an evidence reason")
            if row["needs_review"] and row["status"] != "NEW" and state != "TRIAGED":
                raise ValueError("Updated report must be re-triaged before further engineering or response")
            if row["status"] == "TRIAGED" and state == "FIXING":
                source_commit = str(evidence.get("source_commit", ""))
                work_item_url = str(evidence.get("work_item_url", ""))
                if (evidence.get("work_type") != "feature_request"
                        or not re.fullmatch(r"[a-fA-F0-9]{40,64}", source_commit)
                        or not re.fullmatch(r"https://github\.com/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+/(?:pull|issues)/\d+/?", work_item_url)):
                    raise ValueError("Direct triage-to-fix requires feature-request evidence, a source commit, and a GitHub work item")
            if state == "VERIFIED":
                required = ("source_commit", "apk_sha256", "bundle_sha256", "test_command", "test_result_path", "environment", "observed_result")
                if any(not isinstance(evidence.get(key), str) or not evidence[key].strip() for key in required):
                    raise ValueError("Verification requires exact artifact and runtime evidence")
                if not re.fullmatch(r"[a-fA-F0-9]{40,64}", evidence["source_commit"]) or any(
                    not re.fullmatch(r"[a-fA-F0-9]{64}", evidence[key]) for key in ("apk_sha256", "bundle_sha256")
                ):
                    raise ValueError("Invalid source or artifact digest")
                test_path = Path(evidence["test_result_path"])
                with test_path.open("rb") as fh:
                    raw = fh.read(MAX_SNAPSHOT_BYTES + 1)
                if len(raw) > MAX_SNAPSHOT_BYTES:
                    raise ValueError("Test evidence exceeds size limit")
                result = json.loads(raw.decode("utf-8"))
                if result.get("status") != "PASS" or result.get("verification_scope") != "runtime_workflow":
                    raise ValueError("Compilation and startup checks cannot prove workflow acceptance")
                if (result.get("report_id") != report_id or result.get("content_hash") != row["content_hash"]
                        or result.get("thread_revision") != self.thread_revision(row)):
                    raise ValueError("Runtime acceptance must cover the current report revision")
                if not isinstance(result.get("steps"), list) or not result["steps"]:
                    raise ValueError("Runtime evidence requires explicit test steps")
                for key in ("source_commit", "apk_sha256", "bundle_sha256", "test_command", "environment", "observed_result"):
                    if result.get(key) != evidence[key]:
                        raise ValueError("Test evidence does not match this artifact or environment")
                if not isinstance(result.get("log_evidence"), list) or not result["log_evidence"]:
                    raise ValueError("Runtime steps and log evidence are required")
                for log in result["log_evidence"]:
                    if not isinstance(log, dict) or not re.fullmatch(r"[a-fA-F0-9]{64}", str(log.get("sha256", ""))):
                        raise ValueError("Log evidence requires a real file and SHA-256 digest")
                    if file_digest(Path(log["path"])) != log["sha256"].lower():
                        raise ValueError("Runtime log evidence digest mismatch")
            if state == "RELEASED":
                accepted = self.current_acceptance(row)
                integrity = evidence.get("artifact_integrity_evidence")
                if (not str(evidence.get("release_url", "")).startswith("https://github.com/k4z3x0r/kazexor-patches/releases/tag/")
                        or evidence.get("remote_commit") != accepted["source_commit"]
                        or not isinstance(integrity, dict)
                        or any(integrity.get(key) != accepted[key] for key in ("apk_sha256", "bundle_sha256"))):
                    raise ValueError("Release must identify the accepted source and exact delivered artifacts")
            if state in {"RESPONDED", "RESOLVED"}:
                delivered = self.db.execute("SELECT 1 FROM responses WHERE report_id=? AND content_hash=? AND provider_id=? AND status='DELIVERED'",
                                            (report_id, self.thread_revision(row), evidence.get("response_id"))).fetchone()
                if not delivered:
                    raise ValueError("A draft or arbitrary response ID cannot establish delivery")
            if state == "RESOLVED":
                self.current_acceptance(row)
                delivered_fix = self.db.execute("SELECT evidence FROM transitions WHERE report_id=? AND next='RELEASED' ORDER BY id DESC LIMIT 1", (report_id,)).fetchone()
                if not delivered_fix or json.loads(delivered_fix["evidence"]).get("thread_revision") != self.thread_revision(row):
                    raise ValueError("Resolution requires released acceptance for this report revision")
            if state == "DUPLICATE":
                if evidence.get("canonical_report") == report_id:
                    raise ValueError("A report cannot duplicate itself")
                self.get(evidence.get("canonical_report", ""))
            self.db.execute("UPDATE reports SET status=?,needs_review=0,updated_at=? WHERE report_id=?",
                            (state, now(), report_id))
            recorded_evidence = {**evidence, "content_hash": row["content_hash"], "thread_revision": self.thread_revision(row)}
            self.db.execute("INSERT INTO transitions(report_id,previous,next,evidence,created_at) VALUES (?,?,?,?,?)",
                            (report_id, row["status"], state, json.dumps(recorded_evidence, sort_keys=True), now()))

    def duplicate_candidates(self) -> list[dict[str, str]]:
        """Suggest relationships; never merge tasks or assert a shared root cause."""
        records = [(row, json.loads(row["payload"])) for row in self.db.execute("SELECT * FROM reports")]
        candidates = []
        for index, (left, a) in enumerate(records):
            for right, b in records[index + 1:]:
                if not a.get("app_package") or a["app_package"] != b.get("app_package"):
                    continue
                common = set(a.get("crash_fingerprints", [])) & set(b.get("crash_fingerprints", []))
                if common:
                    same_version = bool(a.get("apk_version")) and a["apk_version"] == b.get("apk_version")
                    candidates.append({"left": left["report_id"], "right": right["report_id"],
                                       "relation": "PROBABLE_DUPLICATE" if same_version else "RELATED",
                                       "evidence": "matching normalized stack; manual root-cause review required"})
        return candidates

    def queue_response(self, report_id: str, body: str) -> str:
        if not body.strip():
            raise ValueError("An empty support response cannot be queued")
        with transaction(self.db):
            row = self.get(report_id)
            revision = self.thread_revision(row)
            response_key = digest([row["channel"], row["thread_id"], revision])
            existing = self.db.execute("SELECT * FROM responses WHERE response_key=?", (response_key,)).fetchone()
            if existing and existing["body"] != body:
                if existing["status"] != "DRAFT_PENDING":
                    raise ValueError("Update the existing provider draft rather than create another response")
                self.db.execute("UPDATE responses SET body=? WHERE response_key=?", (body, response_key))
            self.db.execute("INSERT OR IGNORE INTO responses(response_key,report_id,content_hash,body,status,provider_id,created_at) VALUES (?,?,?,?,'DRAFT_PENDING',NULL,?)",
                            (response_key, report_id, revision, body, now()))
        return response_key

    def claim_response(self, response_key: str) -> str:
        """Reserve once before a connector creates a draft. Never reclaim on timeout.

        If the connector outcome is unknown, inspect actual Gmail drafts before any
        recovery; a second create call is not a safe retry.
        """
        with transaction(self.db):
            response = self.db.execute("SELECT * FROM responses WHERE response_key=?", (response_key,)).fetchone()
            if not response or response["status"] != "DRAFT_PENDING":
                raise ValueError("Response is stale, already claimed or already drafted")
            if self.thread_revision(self.get(response["report_id"])) != response["content_hash"]:
                raise ValueError("Thread changed before response claim")
            report = self.get(response["report_id"])
            unresolved = self.db.execute("SELECT 1 FROM responses WHERE response_key<>? AND report_id IN (SELECT report_id FROM reports WHERE channel=? AND thread_id=?) AND claim_token IS NOT NULL AND status IN ('DRAFT_CREATING','DRAFTED','STALE') LIMIT 1",
                                         (response_key, report["channel"], report["thread_id"])).fetchone()
            if unresolved:
                raise ValueError("Reconcile the existing thread draft or unknown connector outcome before creating another")
            claim = secrets.token_hex(24)
            self.db.execute("UPDATE responses SET status='DRAFT_CREATING',claim_token=? WHERE response_key=?", (claim, response_key))
            return claim

    def record_draft(self, response_key: str, draft_id: str, claim: str) -> bool:
        if not draft_id.strip():
            raise ValueError("A real provider draft ID is required")
        with transaction(self.db):
            response = self.db.execute("SELECT * FROM responses WHERE response_key=?", (response_key,)).fetchone()
            if not response:
                raise ValueError("Unknown response")
            if not response["claim_token"] or not secrets.compare_digest(response["claim_token"], claim):
                raise ValueError("A draft must belong to its atomic creation claim")
            if response["provider_id"] and response["provider_id"] != draft_id:
                raise ValueError("Response already has a draft; update that draft")
            if (response["status"] == "STALE" or self.thread_revision(self.get(response["report_id"])) != response["content_hash"]):
                # The connector may finish after a new Gmail reply arrived. Retain
                # its real ID so later synchronization cannot orphan/duplicate it.
                self.db.execute("UPDATE responses SET status='STALE',provider_id=? WHERE response_key=?", (draft_id, response_key))
                return False
            if response["status"] not in {"DRAFT_CREATING", "DRAFTED"}:
                raise ValueError("Draft claim is no longer current")
            self.db.execute("UPDATE responses SET status='DRAFTED',provider_id=? WHERE response_key=?", (draft_id, response_key))
            return True

    def reconcile_deleted_draft(self, response_key: str, evidence: dict[str, Any]) -> None:
        """Unblock a new reply only after a known stale provider draft is deleted.

        Unknown create outcomes with no provider ID remain blocked: a read-back
        absence alone cannot prove a timed-out provider operation will not finish.
        """
        with transaction(self.db):
            response = self.db.execute("SELECT * FROM responses WHERE response_key=?", (response_key,)).fetchone()
            if not response or response["status"] not in {"STALE", "DRAFTED"} or not response["provider_id"]:
                raise ValueError("Only a known provider draft can be reconciled by deletion")
            report = self.get(response["report_id"])
            checked_at = source_time(evidence.get("checked_at"))
            if (evidence.get("action") != "delete_and_confirm_absent"
                    or evidence.get("draft_id") != response["provider_id"]
                    or evidence.get("thread_id") != report["thread_id"]
                    or checked_at is None
                    or evidence.get("provider_result") != "draft_absent_after_delete"):
                raise ValueError("Reconciliation requires exact draft/thread identity and provider read-back")
            self.db.execute("INSERT INTO response_events(response_key,action,evidence,created_at) VALUES (?,?,?,?)",
                            (response_key, "DELETED_CONFIRMED_ABSENT", json.dumps(evidence, sort_keys=True), now()))
            self.db.execute("UPDATE responses SET status='RECONCILED' WHERE response_key=?", (response_key,))

    def reconcile_terminal_no_draft(self, response_key: str, claim: str,
                                    evidence: dict[str, Any]) -> None:
        """Close a claim only with the connector's terminal no-draft result."""
        with transaction(self.db):
            response = self.db.execute("SELECT * FROM responses WHERE response_key=?", (response_key,)).fetchone()
            if (not response or response["status"] not in {"DRAFT_CREATING", "STALE"}
                    or response["provider_id"] or not response["claim_token"]
                    or not secrets.compare_digest(response["claim_token"], claim)):
                raise ValueError("Only the current claim for a no-ID response can be reconciled")
            report = self.get(response["report_id"])
            checked_at = source_time(evidence.get("checked_at"))
            if (evidence.get("action") != "create_terminal_no_draft"
                    or not str(evidence.get("provider_operation_id", "")).strip()
                    or evidence.get("operation_status") not in {"FAILED", "CANCELLED", "NOT_CREATED"}
                    or evidence.get("thread_id") != report["thread_id"]
                    or checked_at is None
                    or evidence.get("provider_result") != "terminal_no_draft"):
                raise ValueError("Reconciliation requires a terminal provider result tied to this thread")
            self.db.execute("INSERT INTO response_events(response_key,action,evidence,created_at) VALUES (?,?,?,?)",
                            (response_key, "TERMINAL_NO_DRAFT", json.dumps(evidence, sort_keys=True), now()))
            self.db.execute("UPDATE responses SET status='RECONCILED' WHERE response_key=?", (response_key,))

    def public_summary(self) -> dict[str, Any]:
        # An allowlist of aggregate fields prevents private free-form data escaping.
        rows = list(self.db.execute("SELECT channel,status,needs_review FROM reports"))
        return {"schema_version": 1, "scope": "intake counts only; no resolution or runtime claims",
                "report_count": len(rows), "by_channel": dict(Counter(row["channel"] for row in rows)),
                "by_status": dict(Counter(row["status"] for row in rows)),
                "needs_review": sum(row["needs_review"] for row in rows),
                "responses": dict(Counter(row[0] for row in self.db.execute("SELECT status FROM responses")))}


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--store", type=Path, default=DEFAULT_STORE)
    sub = parser.add_subparsers(dest="command", required=True)
    ingest = sub.add_parser("ingest")
    ingest.add_argument("channel", choices=["gmail", "github"])
    ingest.add_argument("snapshot", type=Path)
    ingest.add_argument("--complete", action="store_true", help="All pages and complete threads were retrieved")
    ingest.add_argument("--cursor", default="null", help="JSON cursor; advanced only with --complete")
    sub.add_parser("summary")
    sub.add_parser("duplicates")
    change = sub.add_parser("transition")
    change.add_argument("report_id")
    change.add_argument("state", choices=sorted(STATES))
    change.add_argument("evidence", type=Path)
    review = sub.add_parser("review")
    review.add_argument("report_id")
    review.add_argument("evidence", type=Path)
    args = parser.parse_args()
    with closing(SupportRegistry(args.store)) as registry:
        if args.command == "ingest":
            raw = read_snapshot(args.snapshot)
            reports = gmail_reports(raw) if args.channel == "gmail" else github_reports(raw)
            result = registry.ingest(args.channel, reports, json.loads(args.cursor), args.complete)
        elif args.command == "transition":
            registry.transition(args.report_id, args.state, read_snapshot(args.evidence))
            result = {"status": args.state}
        elif args.command == "review":
            result = registry.review_thread(args.report_id, read_snapshot(args.evidence))
        elif args.command == "duplicates":
            result = registry.duplicate_candidates()
        else:
            result = registry.public_summary()
    print(json.dumps(result, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
