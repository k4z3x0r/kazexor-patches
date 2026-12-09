#!/usr/bin/env python3
"""Offline regression tests for the read-only GitHub support synchronizer."""
from __future__ import annotations

import json
import subprocess
import unittest

from github_support_sync import fetch_issues, normalize_comment, reports_semantically_equal, run_graphql


def graph(data):
    return json.dumps({"data": data})


class GitHubSupportSyncTest(unittest.TestCase):
    def test_normalize_comment_discards_empty_reactions(self) -> None:
        comment = {
            "minimizedReason": None,
            "reactionGroups": [
                {"content": "THUMBS_UP", "users": {"totalCount": 0}, "viewerHasReacted": False},
                {"content": "HEART", "users": {"totalCount": 1}, "viewerHasReacted": False},
            ],
        }
        normalized = normalize_comment(comment)
        self.assertEqual(normalized["minimizedReason"], "")
        self.assertEqual([group["content"] for group in normalized["reactionGroups"]], ["HEART"])
        self.assertIsNone(comment["minimizedReason"])

    def test_semantic_comparison_ignores_serialization_only_changes(self) -> None:
        base = {
            "source_id": "17", "thread_id": "17", "title": "Report", "body": "Details",
            "updated_at": "2026-12-09T10:00:00Z", "source_state": "open", "url": "https://api.github.com/issue/17",
            "app_package": "com.example.app", "comments": [{
                "id": 123, "user": {"login": "reporter"}, "body": "Reply", "created_at": "2026-12-09T10:01:00Z",
                "author_association": "NONE", "reactions": {"total_count": 0},
            }],
        }
        graphql = {
            **base,
            "source_state": "OPEN",
            "url": "https://github.com/o/r/issues/17",
            "comments": [{
                "id": "IC_123", "author": {"login": "reporter"}, "body": "Reply",
                "createdAt": "2026-12-09T10:01:00Z", "authorAssociation": "NONE",
                "reactionGroups": [], "url": "https://github.com/o/r/issues/17#issuecomment-123",
            }],
        }
        self.assertTrue(reports_semantically_equal(base, graphql))
        graphql["comments"][0]["body"] = "Edited reply"
        self.assertFalse(reports_semantically_equal(base, graphql))

    def test_graphql_uses_authenticated_gh_cli_and_rejects_failure(self) -> None:
        calls = []

        def success(command, **kwargs):
            calls.append(command)
            return subprocess.CompletedProcess(command, 0, graph({"repository": {}}), "")

        result = run_graphql("query { repository { id } }", {"owner": "owner", "cursor": None}, success)
        self.assertEqual(result, {"repository": {}})
        self.assertEqual(calls[0][:3], ["gh", "api", "graphql"])
        self.assertIn("owner=owner", calls[0])
        self.assertIn("cursor=null", calls[0])

        def failure(command, **kwargs):
            return subprocess.CompletedProcess(command, 1, "", "private error text")

        with self.assertRaisesRegex(RuntimeError, "no registry cursor"):
            run_graphql("query { repository { id } }", {}, failure)

    def test_fetch_issues_preserves_complete_comment_shape(self) -> None:
        issue = {
            "id": "I_1", "number": 17, "title": "A report", "body": "Details", "state": "OPEN",
            "updatedAt": "2026-12-09T10:00:00Z", "url": "https://github.com/o/r/issues/17",
            "comments": {"totalCount": 1},
        }
        comment = {
            "id": "IC_1", "author": {"login": "reporter"}, "authorAssociation": "NONE", "body": "Reply",
            "createdAt": "2026-12-09T10:01:00Z", "includesCreatedEdit": False, "isMinimized": False,
            "minimizedReason": "", "reactionGroups": [],
            "url": "https://github.com/o/r/issues/17#issuecomment-1", "viewerDidAuthor": False,
        }
        responses = [
            {"repository": {"issues": {"nodes": [issue], "pageInfo": {"hasNextPage": False, "endCursor": None}}}},
            {"node": {"id": "I_1", "updatedAt": issue["updatedAt"], "comments": {
                "totalCount": 1, "nodes": [comment], "pageInfo": {"hasNextPage": False, "endCursor": None},
            }}},
            {"node": {"id": "I_1", "state": "OPEN", "updatedAt": issue["updatedAt"], "comments": {"totalCount": 1}}},
        ]
        commands = []

        def runner(command, **kwargs):
            commands.append(command)
            return subprocess.CompletedProcess(command, 0, graph(responses.pop(0)), "")

        reports = fetch_issues("o/r", runner)
        self.assertEqual(len(reports), 1)
        self.assertEqual(reports[0]["comments"], [comment])
        self.assertEqual(len(commands), 3)
        self.assertIn("comments(first:100", commands[1][4])

    def test_fetch_issues_walks_issue_and_comment_pages(self) -> None:
        def issue(number, node_id):
            return {
                "id": node_id, "number": number, "title": f"Issue {number}", "body": "", "state": "CLOSED",
                "updatedAt": "2026-12-09T10:00:00Z", "url": f"https://github.com/o/r/issues/{number}",
                "comments": {"totalCount": 0},
            }

        first, second = issue(1, "I_1"), issue(2, "I_2")
        responses = [
            {"repository": {"issues": {"nodes": [first], "pageInfo": {"hasNextPage": True, "endCursor": "issue-cursor"}}}},
            {"node": {"id": "I_1", "updatedAt": first["updatedAt"], "comments": {
                "totalCount": 0, "nodes": [], "pageInfo": {"hasNextPage": False, "endCursor": None},
            }}},
            {"node": {"id": "I_1", "state": "CLOSED", "updatedAt": first["updatedAt"], "comments": {"totalCount": 0}}},
            {"repository": {"issues": {"nodes": [second], "pageInfo": {"hasNextPage": False, "endCursor": None}}}},
            {"node": {"id": "I_2", "updatedAt": second["updatedAt"], "comments": {
                "totalCount": 0, "nodes": [], "pageInfo": {"hasNextPage": False, "endCursor": None},
            }}},
            {"node": {"id": "I_2", "state": "CLOSED", "updatedAt": second["updatedAt"], "comments": {"totalCount": 0}}},
        ]

        def runner(_command, **_kwargs):
            return subprocess.CompletedProcess([], 0, graph(responses.pop(0)), "")

        reports = fetch_issues("o/r", runner)
        self.assertEqual([report["number"] for report in reports], [1, 2])
        self.assertEqual(responses, [])

    def test_fetch_issues_rejects_comment_count_race(self) -> None:
        issue = {
            "id": "I_1", "number": 17, "state": "OPEN", "updatedAt": "old",
            "comments": {"totalCount": 1},
        }
        responses = [
            {"repository": {"issues": {"nodes": [issue], "pageInfo": {"hasNextPage": False}}}},
            {"node": {"id": "I_1", "updatedAt": "old", "comments": {
                "totalCount": 1, "nodes": [], "pageInfo": {"hasNextPage": False},
            }}},
        ]

        def runner(_command, **_kwargs):
            return subprocess.CompletedProcess([], 0, graph(responses.pop(0)), "")

        with self.assertRaisesRegex(RuntimeError, "comment count changed"):
            fetch_issues("o/r", runner)

    def test_fetch_issues_rejects_unscoped_repository(self) -> None:
        with self.assertRaisesRegex(ValueError, "owner/name"):
            fetch_issues("--repo=other", lambda *_args, **_kwargs: None)


if __name__ == "__main__":
    unittest.main()
