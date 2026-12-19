"""Mẫu cục bộ cho phép đối chiếu thông báo trong tài sản lịch sử."""
import tempfile
import unittest
import warnings
from pathlib import Path
from zipfile import ZipFile

from car_notices import NOTICE, digest, inspect_asset, source_index, terms, END


class CarNoticeTest(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.dir = Path(tmp.name)
        self.asset = dict(name="patches-1.0.0.mpp", tag="v1.0.0", notices=[NOTICE])

    def package(self, count):
        path = self.dir / self.asset["name"]
        with warnings.catch_warnings(), ZipFile(path, "w") as archive:
            warnings.simplefilter("ignore", UserWarning)
            for _ in range(count):
                archive.writestr(NOTICE, b"sample")
        self.asset.update(size=path.stat().st_size, sha256=digest(path.read_bytes()))

    def test_missing_or_duplicate_entry(self):
        for count in (0, 2):
            self.package(count)
            with self.assertRaisesRegex(ValueError, "Sai số mục"):
                inspect_asset(self.asset, self.dir)

    def test_unmodified_and_stale_assets(self):
        self.package(1)
        self.assertEqual(inspect_asset(self.asset, self.dir), b"sample")
        self.asset["sha256"] = "0" * 64
        with self.assertRaisesRegex(ValueError, "Sai băm"):
            inspect_asset(self.asset, self.dir)

    def test_absent_notice_and_wrong_path(self):
        self.package(0)
        self.asset["notices"] = []
        self.assertIsNone(inspect_asset(self.asset, self.dir))
        self.asset["name"] = "../patches-1.0.0.mpp"
        with self.assertRaisesRegex(ValueError, "Sai tên"):
            inspect_asset(self.asset, self.dir)

    def test_missing_commit_is_not_an_absent_notice(self):
        with self.assertRaisesRegex(ValueError, "Thiếu commit"):
            source_index([dict(tag="v1.0.0", commit="0" * 40)])

    def test_terms_allow_spacing_but_require_terminator(self):
        self.assertEqual(terms(b"A\n B " + END), terms(b"A B " + END + b"\nAppendix"))
        self.assertNotEqual(terms(b"A C " + END), terms(b"A B " + END))
        for bad in (b"truncated", END + END):
            with self.assertRaises(ValueError):
                terms(bad)


if __name__ == "__main__":
    unittest.main()
