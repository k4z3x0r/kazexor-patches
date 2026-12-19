"""Kiểm tra phân biệt khai báo DEX với chuỗi tham chiếu trong kiểm toán lịch sử."""
import unittest
from glass_classes import definitions, LEDGER, PREFIX, verify


class DefinitionTest(unittest.TestCase):
    def descriptor(self, name):
        return f"  Class descriptor  : 'L{PREFIX}{name};'\r\n".encode()

    def test_references_do_not_define_classes(self):
        reference = f"    type : 'L{PREFIX}LiquidGlassView;'\n".encode()
        self.assertEqual(definitions(self.descriptor("Other") + reference), ["Other"])

    def test_exact_package_and_top_level(self):
        raw = b"".join(self.descriptor(name) for name in
                       ("LiquidGlassView", "LiquidGlassView$Child", "nested/LiquidGlassView", "A"))
        self.assertEqual(definitions(raw), ["A", "LiquidGlassView"])

    def test_reject_mismatched_evidence(self):
        lines = LEDGER.read_bytes().splitlines(keepends=True)
        for column, value in ((1, b"0" * 40), (5, b"0" * 64), (6, b"0"), (7, b"Other")):
            fields = lines[1].split(b"\t")
            fields[column] = value
            with self.subTest(column=column), self.assertRaises(ValueError):
                verify(lines[0] + b"\t".join(fields).rstrip() + b"\n" + b"".join(lines[2:]))
        with self.assertRaises(ValueError):
            verify(b"".join(lines[:-1]))

    def test_invalid_or_duplicate_output(self):
        valid = self.descriptor("Example")
        for raw in (b"", valid * 2, valid + b"  Class descriptor  : 'invalid'\n"):
            with self.subTest(raw=raw), self.assertRaises(ValueError):
                definitions(raw)


if __name__ == "__main__":
    unittest.main()
