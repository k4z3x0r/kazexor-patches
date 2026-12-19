"""Kiểm tra ghép PID với đúng bản ghi thoát của tiến trình Zalo chính."""
import unittest
from unittest.mock import patch

from observe_zalo import sample_times

from observe_zalo_isolated import filtered_crash_diagnostics, parse_exit_info


HEADER = "ACTIVITY MANAGER PROCESS EXIT INFO (dumpsys activity exit-info)\n"
RECORD = ("  ApplicationExitInfo #0:\n"
          "    pid=1234 realUid=10001 process=com.zing.zalo\n"
          "    reason=1 (EXIT_SELF) subreason=0 (UNKNOWN) status=0 importance=100\n")


class ZaloExitTest(unittest.TestCase):
    def test_pid_precedes_process_and_stays_in_its_record(self):
        other = RECORD.replace("1234", "5678").replace("com.zing.zalo", "com.zing.zalo:push")
        exits, pids = parse_exit_info(HEADER + RECORD + other)
        self.assertEqual(pids, {1234})
        self.assertEqual(len(exits), 1)
        self.assertEqual((exits[0]["name"], exits[0]["status"]), ("EXIT_SELF", 0))
        self.assertNotIn("pid", exits[0])
        markers, types = filtered_crash_diagnostics(
            "I/System( 1234): System.exit called, status: 0\n"
            "E/Other( 5678): java.lang.SecurityException: unrelated\n", pids)
        self.assertEqual(markers, {"system_exit_call": 1})
        self.assertEqual(types, [])

    def test_adjacent_crash_and_spoofed_pid_do_not_belong_to_zalo(self):
        logs = ("E/AndroidRuntime( 9): FATAL EXCEPTION: unrelated\n"
                "E/AndroidRuntime( 9): java.lang.SecurityException: com.zing.zalo (42): test\n"
                "E/Test( 42): System.exit called, status: 0\n" * 2)
        self.assertEqual(filtered_crash_diagnostics(logs, {42}), ({"system_exit_call": 2}, []))
        self.assertEqual(filtered_crash_diagnostics(logs, set()), ({}, []))

    def test_elapsed_time_includes_slow_adb_commands(self):
        with patch("observe_zalo.time.monotonic", side_effect=[10, 10, 13, 14, 17, 26, 26]), \
                patch("observe_zalo.time.sleep") as sleep:
            self.assertEqual(list(sample_times()), [(3, 3000), (7, 7000), (15, 16000)])
            self.assertEqual([c.args[0] for c in sleep.call_args_list], [3, 3, 0])

    def test_multiple_exits_and_empty_baseline(self):
        self.assertEqual(parse_exit_info(HEADER), ([], set()))
        second = RECORD.replace("1234", "5678").replace("status=0", "status=-1")
        exits, pids = parse_exit_info(HEADER + RECORD + second)
        self.assertEqual(pids, {1234, 5678})
        self.assertEqual([row["status"] for row in exits], [0, -1])

    def test_missing_fields_never_borrow_from_next_record(self):
        for field in ("pid=1234", "status=0", "reason=1 (EXIT_SELF)", "ApplicationExitInfo"):
            with self.subTest(field=field), self.assertRaises(RuntimeError):
                parse_exit_info(HEADER + RECORD.replace(field, "") + RECORD)
        with self.assertRaises(RuntimeError):
            parse_exit_info("permission denied")


if __name__ == "__main__":
    unittest.main()
