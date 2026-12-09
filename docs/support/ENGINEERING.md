# Unified support engineering

The issue tracker is <https://github.com/k4z3x0r/kazexor-patches/issues>. Gmail
application patches and Gmail mailbox support are separate concerns. Keep the
support mailbox address in the local `KAZEXOR_SUPPORT_MAILBOX` environment variable,
never in repository files. Telegram must remain unavailable until an official
destination is verified from project configuration.

## Private intake

Use the connected Gmail and GitHub tools for live discovery. Search all dates and
read states using project-specific names, support subjects, packages and error
terms. Read complete relevant threads, issue bodies and all comment pages. Record
the actual query scope; completing one search does not prove every possible
report was discovered. Ignore unrelated correspondence returned by broad queries.

The default private store is `%LOCALAPPDATA%/KazeXor/private-support/support.sqlite3`
(on other systems, `~/.local/share/KazeXor/private-support/support.sqlite3`). The
registry enforces owner+SYSTEM Windows ACLs or owner-only POSIX permissions on the
store directory and database. It rejects storage or snapshot
input anywhere inside a Git checkout, including linked worktrees and resolved
symlinks. Raw originals remain private; public output is an allowlisted aggregate.

Minimal Gmail connector exports contain `mailbox` and `messages`; each message has
`id`, `thread_id`, `timestamp`, selected `headers`, `body`, attachment metadata and
the connector-provided `url`. Keep the original text and stable message identifiers.
The Gmail API connector handles OAuth; this tool never retrieves browser secrets.

GitHub exports are issue arrays containing the complete `comments` list. A comment
count or missing comments field is insufficient. Preserve source update timestamps.
`scripts/github_support_sync.py` uses the authenticated GitHub CLI to fetch every
issue page (open and closed) and every comment page, then writes a private snapshot
and ingests it transactionally. It does not post comments, change issue state, or
close issues. Run it from the checkout when a live refresh is needed:

```powershell
python scripts/github_support_sync.py
```

```powershell
python scripts/support_registry.py ingest gmail <private-gmail-snapshot.json> --complete --cursor '{"query":"<actual search>","scan_started_at":"<actual UTC ISO timestamp>","next_page_token":null}'
python scripts/support_registry.py ingest github <private-github-snapshot.json> --complete --cursor '{"query":"<actual search>","scan_started_at":"<actual UTC ISO timestamp>"}'
python scripts/support_registry.py summary
python scripts/support_registry.py duplicates
```

SQLite transactions cover reports, revisions and completed cursors together. Partial
pages do not advance completed cursors; failed batches roll back. Older snapshots
cannot replace newer source timestamps or scan cursors. Use overlapping scan windows
when searching incrementally, and restart a complete bounded search when a provider
cursor expires. The GitHub synchronizer is manual and read-only; it is not a scheduled
background poller. Gmail discovery still runs through the connected Gmail tool in the
active chat; no Gmail OAuth adapter is installed in the repository.

## Triage and evidence

Every immutable source report has a stable internal `XOR-...` identifier. New replies
are tracked as new messages in the same thread, not as proof the prior issue was
resolved. Revisions preserve earlier text. New evidence invalidates pending responses
and requires re-triage, including for previously verified reports.

Stack matches only suggest probable duplicates or related defects when package
identity is known. They do not merge tasks or assert a common root cause. Generic
exceptions and shared words alone are insufficient. Review feature requests and
multiple requests within a single issue separately.

Prioritize reproducible scope from report evidence: `P0` for startup failure, data
loss or serious security/privacy defects; `P1` for login failure, repeated crashes,
ANRs, camera freezes or broken essential workflows; `P2` for individual optional
patch, performance, settings, visual or translation defects; and `P3` for feature
requests. A title or symptom sets triage priority only; it does not establish a root
cause. Feature requests remain `P3` even when they mention login or accounts.

After inspecting a complete updated thread, record private evidence with its current
content hash, thread revision, and a concise reason, then run
`python scripts/support_registry.py review <report_id> <evidence.json>`. This clears
the thread's needs-review flag without changing engineering state, so a report can
remain BLOCKED or BUILDING after review. Stale hashes are rejected.

State transitions are explicit and audited. `VERIFIED` requires runtime workflow
evidence tied to the current report and thread revision, exact source/artifact
digests, observed results, test steps and hashed log files. A build/startup result
cannot establish workflow acceptance. A later failure or re-triage invalidates prior
acceptance. `RELEASED` must match that accepted revision and artifact digests;
`RESOLVED` additionally requires recorded delivered-response evidence. An arbitrary
response ID, draft, or historical release cannot satisfy resolution.

These checks validate evidence consistency. They do not independently witness
physical-device behavior or certify the truth of an imported test record.

## Drafts and delivery

Before writing to Gmail, inspect existing drafts for the actual thread. Never
create a second response just because a previous call timed out.

1. Call `queue_response(report_id, body)` locally. Its key is stable for the thread
   revision, so retries do not create duplicate pending replies.
2. Call `claim_response(key)` and persist the returned claim privately before the
   external connector action. Only one worker can claim a response.
3. Create an unsent connector draft with the exact recipient, original subject and
   `reply_message_id`. Use the reporter's language; state only verified facts.
4. Always call `record_draft(key, returned_draft_id, claim)`. If a reply arrived
   during creation, the returned ID is retained as `STALE` for reconciliation.
5. Delete a known stale provider draft, verify it is absent, and record that
   provider read-back with `reconcile_deleted_draft(key, evidence)` before a newer
   response can be claimed. An unknown create outcome with no provider ID remains
   blocked until the connector returns a terminal no-draft result recorded through
   `reconcile_terminal_no_draft(key, claim, evidence)`. A one-time absence search
   cannot prove a timed-out request will not finish later. The registry never
   reclaims claims solely because of a timeout.

This module does not send emails, close GitHub issues, upload private diagnostics,
or automatically mark drafts as delivered. Sending remains subject to explicit
authorization and actual connector evidence; a draft is never a resolution.

## Validation

```powershell
python -B scripts/test_support_registry.py
python -B scripts/test_device_coordinator.py
python -B scripts/test_localization_evidence.py
```

Synthetic tests exercise transactional safety, actual Gmail reply identities,
concurrent response claims, stale draft deletion, private storage and state gates.
They do not replace application workflow/device acceptance.
