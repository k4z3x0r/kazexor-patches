#!/usr/bin/env python3
"""Read-only, paginated GitHub issue intake into the private support registry."""
from __future__ import annotations

import argparse
from contextlib import closing
from datetime import datetime, timezone
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import tempfile
from typing import Any, Callable

from support_registry import DEFAULT_STORE, MAX_SNAPSHOT_BYTES, SupportRegistry, github_reports, private_path

DEFAULT_REPOSITORY = "k4z3x0r/kazexor-patches"


def run_graphql(
    query: str,
    variables: dict[str, str | None],
    runner: Callable[..., Any] = subprocess.run,
) -> dict[str, Any]:
    command = ["gh", "api", "graphql", "-f", f"query={query}"]
    for key, value in variables.items():
        command.extend(["-F", f"{key}={'null' if value is None else value}"])
    try:
        result = runner(
            command,
            check=False,
            capture_output=True,
            text=True,
            encoding="utf-8",
            timeout=120,
        )
    except subprocess.TimeoutExpired as error:
        raise RuntimeError("GitHub request timed out; no registry cursor was advanced") from error
    if result.returncode != 0:
        raise RuntimeError("Authenticated GitHub API request failed; no registry cursor was advanced")
    try:
        response = json.loads(result.stdout)
    except json.JSONDecodeError as error:
        raise RuntimeError("GitHub returned an invalid GraphQL response") from error
    if not isinstance(response, dict) or response.get("errors") or not isinstance(response.get("data"), dict):
        raise RuntimeError("GitHub returned an incomplete GraphQL response")
    return response["data"]


def normalize_comment(comment: dict[str, Any]) -> dict[str, Any]:
    """Match the connector's stored shape: blank minimized reason and active reactions only."""
    normalized = dict(comment)
    normalized["minimizedReason"] = normalized.get("minimizedReason") or ""
    groups = normalized.get("reactionGroups")
    if not isinstance(groups, list):
        raise RuntimeError("GitHub comment is missing reaction groups")
    normalized["reactionGroups"] = [
        group for group in groups
        if isinstance(group, dict) and (
            ((group.get("users") or {}).get("totalCount") or 0) > 0 or group.get("viewerHasReacted") is True
        )
    ]
    return normalized


def _comment_semantics(comment: dict[str, Any]) -> tuple[str, str, str, str]:
    author = comment.get("author") or comment.get("user") or {}
    if not isinstance(author, dict):
        author = {}
    url = str(comment.get("url") or comment.get("html_url") or "")
    id_match = re.search(r"issuecomment-(\d+)$", url)
    identity = id_match.group(1) if id_match else str(comment.get("databaseId") or comment.get("id") or "")
    return (
        identity,
        str(comment.get("body") or ""),
        str(author.get("login") or ""),
        str(comment.get("createdAt") or comment.get("created_at") or ""),
    )


def reports_semantically_equal(previous: dict[str, Any], current: dict[str, Any]) -> bool:
    """Ignore connector-vs-GraphQL serialization differences, not report content changes."""
    keys = (
        "source_id", "thread_id", "title", "body", "updated_at", "app_package", "apk_version",
        "bundle_version", "android", "enabled_patches", "category", "severity", "crash_fingerprints",
        "root_cause", "root_cause_status",
    )
    if any(previous.get(key) != current.get(key) for key in keys):
        return False
    if str(previous.get("source_state") or "").casefold() != str(current.get("source_state") or "").casefold():
        return False
    old_comments = previous.get("comments")
    new_comments = current.get("comments")
    if not isinstance(old_comments, list) or not isinstance(new_comments, list):
        return False
    return sorted(map(_comment_semantics, old_comments)) == sorted(map(_comment_semantics, new_comments))


ISSUES_QUERY = """
query($owner:String!, $name:String!, $cursor:String) {
  repository(owner:$owner, name:$name) {
    issues(first:100, after:$cursor, states:[OPEN,CLOSED]) {
      nodes { id number title body state updatedAt url comments { totalCount } }
      pageInfo { hasNextPage endCursor }
    }
  }
}
"""

COMMENTS_QUERY = """
query($id:ID!, $cursor:String) {
  node(id:$id) {
    ... on Issue {
      id updatedAt
      comments(first:100, after:$cursor) {
        totalCount
        nodes {
          id author { login } authorAssociation body createdAt includesCreatedEdit
          isMinimized minimizedReason reactionGroups { content users { totalCount } viewerHasReacted }
          url viewerDidAuthor
        }
        pageInfo { hasNextPage endCursor }
      }
    }
  }
}
"""

ISSUE_REVISION_QUERY = """
query($id:ID!) {
  node(id:$id) { ... on Issue { id state updatedAt comments { totalCount } } }
}
"""


def fetch_issues(repository: str, runner: Callable[..., Any] = subprocess.run) -> list[dict[str, Any]]:
    if not re.fullmatch(r"[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+", repository):
        raise ValueError("Repository must use owner/name form")
    owner, name = repository.split("/", 1)
    issues: list[dict[str, Any]] = []
    issue_cursor: str | None = None
    seen_issue_cursors: set[str] = set()
    while True:
        data = run_graphql(ISSUES_QUERY, {"owner": owner, "name": name, "cursor": issue_cursor}, runner)
        connection = ((data.get("repository") or {}).get("issues"))
        if not isinstance(connection, dict) or not isinstance(connection.get("nodes"), list):
            raise RuntimeError("GitHub issue page is missing its complete connection")
        page_info = connection.get("pageInfo") or {}
        for issue in connection["nodes"]:
            if not isinstance(issue, dict) or not isinstance(issue.get("number"), int):
                raise RuntimeError("GitHub returned an issue without its stable identifiers")
            original_updated_at = issue.get("updatedAt")
            original_comment_count = ((issue.get("comments") or {}).get("totalCount"))
            if not isinstance(original_updated_at, str) or not isinstance(original_comment_count, int):
                raise RuntimeError(f"Issue #{issue['number']} is missing revision metadata")
            comments: list[dict[str, Any]] = []
            comment_cursor: str | None = None
            seen_comment_cursors: set[str] = set()
            while True:
                comment_data = run_graphql(
                    COMMENTS_QUERY, {"id": issue["id"], "cursor": comment_cursor}, runner,
                )
                node = comment_data.get("node") or {}
                comment_connection = node.get("comments")
                if node.get("id") != issue["id"] or not isinstance(comment_connection, dict):
                    raise RuntimeError(f"Issue #{issue['number']} comment page is missing")
                if comment_connection.get("totalCount") != original_comment_count:
                    raise RuntimeError(f"Issue #{issue['number']} changed while comments were retrieved")
                nodes = comment_connection.get("nodes")
                if not isinstance(nodes, list) or any(not isinstance(comment, dict) for comment in nodes):
                    raise RuntimeError(f"Issue #{issue['number']} returned an incomplete comment page")
                comments.extend(normalize_comment(comment) for comment in nodes)
                comment_page = comment_connection.get("pageInfo") or {}
                if not comment_page.get("hasNextPage"):
                    break
                next_cursor = comment_page.get("endCursor")
                if not isinstance(next_cursor, str) or not next_cursor or next_cursor in seen_comment_cursors:
                    raise RuntimeError(f"Issue #{issue['number']} returned an invalid comment cursor")
                seen_comment_cursors.add(next_cursor)
                comment_cursor = next_cursor
            if len(comments) != original_comment_count:
                raise RuntimeError(f"Issue #{issue['number']} comment count changed during retrieval")
            latest = run_graphql(ISSUE_REVISION_QUERY, {"id": issue["id"]}, runner).get("node") or {}
            latest_count = ((latest.get("comments") or {}).get("totalCount"))
            if (latest.get("updatedAt") != original_updated_at or latest_count != original_comment_count or
                    latest.get("state") != issue.get("state")):
                raise RuntimeError(f"Issue #{issue['number']} changed during retrieval; no cursor was advanced")
            issue["comments"] = comments
        issues.extend(connection["nodes"])
        if not page_info.get("hasNextPage"):
            break
        next_cursor = page_info.get("endCursor")
        if not isinstance(next_cursor, str) or not next_cursor or next_cursor in seen_issue_cursors:
            raise RuntimeError("GitHub returned an invalid issue pagination cursor")
        seen_issue_cursors.add(next_cursor)
        issue_cursor = next_cursor
    return issues


def write_private_snapshot(store_path: Path, issues: list[dict[str, Any]]) -> Path:
    directory = private_path(store_path).parent
    directory.mkdir(parents=True, exist_ok=True)
    filename_time = datetime.now(timezone.utc).strftime("%Y%m%dT%H%M%S%fZ")
    snapshot = directory / f"github-issues-{filename_time}.json"
    payload = json.dumps(issues, ensure_ascii=False, sort_keys=True, separators=(",", ":"))
    if len(payload.encode("utf-8")) > MAX_SNAPSHOT_BYTES:
        raise ValueError("Complete GitHub snapshot exceeds the private registry size limit")
    with tempfile.NamedTemporaryFile(
        mode="w", encoding="utf-8", newline="\n", dir=directory,
        prefix=".github-issues-", suffix=".tmp", delete=False,
    ) as stream:
        temporary = Path(stream.name)
        stream.write(payload)
        stream.flush()
        os.fsync(stream.fileno())
    try:
        if os.name != "nt":
            os.chmod(temporary, 0o600)
        temporary.replace(snapshot)
    finally:
        temporary.unlink(missing_ok=True)
    return snapshot


def synchronize(
    repository: str = DEFAULT_REPOSITORY,
    store_path: Path = DEFAULT_STORE,
    runner: Callable[..., Any] = subprocess.run,
) -> dict[str, Any]:
    # Opening the registry first establishes its owner-only directory ACL.
    with closing(SupportRegistry(store_path)):
        pass
    scan_started_at = datetime.now(timezone.utc).isoformat()
    issues = fetch_issues(repository, runner)
    snapshot = write_private_snapshot(store_path, issues)
    cursor = {
        "query": f"repo:{repository} state:all (issues; complete comment pages)",
        "scan_started_at": scan_started_at,
        "repository": repository,
        "issue_count": len(issues),
        "next_page_token": None,
    }
    with closing(SupportRegistry(store_path)) as registry:
        reports = github_reports(issues)
        changed_reports: list[dict[str, Any]] = []
        unchanged_count = 0
        for report in reports:
            prior = registry.db.execute(
                "SELECT payload FROM reports WHERE channel='github' AND source_id=?", (report["source_id"],)
            ).fetchone()
            if not prior:
                changed_reports.append(report)
                continue
            prior_payload = json.loads(prior["payload"])
            if reports_semantically_equal(prior_payload, report):
                unchanged_count += 1
                continue
            prior_state = prior_payload.get("source_state")
            if isinstance(prior_state, str) and prior_state.casefold() == str(report.get("source_state", "")).casefold():
                report["source_state"] = prior_state
            if isinstance(prior_payload.get("url"), str):
                report["url"] = prior_payload["url"]
            changed_reports.append(report)
        counts = registry.ingest("github", changed_reports, cursor=cursor, complete=True)
        counts["unchanged"] += unchanged_count
    return {"repository": repository, "issue_count": len(issues), "ingest": counts, "snapshot": str(snapshot)}


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repository", default=DEFAULT_REPOSITORY)
    parser.add_argument("--store", type=Path, default=DEFAULT_STORE)
    args = parser.parse_args()
    try:
        print(json.dumps(synchronize(args.repository, args.store), ensure_ascii=False, indent=2))
    except (OSError, ValueError, RuntimeError) as error:
        print(str(error), file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
