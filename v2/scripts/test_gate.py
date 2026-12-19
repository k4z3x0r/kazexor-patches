import json
import shutil
import tempfile
import unittest
from pathlib import Path
from provenance_attribution_gate import ROOT, audit


class GateTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name) / "v2"
        shutil.copytree(ROOT, self.root, ignore=shutil.ignore_patterns(".git", ".gradle", ".kotlin", "build", "__pycache__"))
        for folder in ("patches/build/libs", "patches/build/test-results/test"):
            shutil.copytree(ROOT / folder, self.root / folder)
        audit(self.root)

    def change(self, name, edit):
        file = self.root / name
        data = json.loads(file.read_bytes())
        edit(data)
        file.write_text(json.dumps(data), encoding="utf8")

    def test_unknown_source(self):
        (self.root / "patches/src/main/Surprise.java").write_text("class Surprise {}")
        with self.assertRaisesRegex(ValueError, "Unclassified"):
            audit(self.root)

    def test_notice(self):
        (self.root / "NOTICE").write_text("Removed")
        with self.assertRaisesRegex(ValueError, "Protected"):
            audit(self.root)

    def test_duplicate(self):
        self.change("patches-list.json", lambda c: c["patches"].append(c["patches"][0]))
        with self.assertRaisesRegex(ValueError, "Duplicate"):
            audit(self.root)

    def test_wrong_version(self):
        self.change("patches-list.json", lambda c: c.update(version="9.0.0"))
        with self.assertRaisesRegex(ValueError, "Version mismatch"):
            audit(self.root)

    def test_no_execution_even_with_updated_hash(self):
        from provenance_attribution_gate import source_hash
        path = "patches/src/main/kotlin/io/kazexor/Widget.kt"
        file = self.root / path
        file.write_text(file.read_text(encoding="utf8").replace("lowerResizeFloor(it.documentElement)", "Unit"),
                        encoding="utf8")
        def update(reg):
            next(f for f in reg["files"] if f["path"] == path)["sha256"] = source_hash(file)
        self.change("docs/provenance-registry.json", update)
        with self.assertRaisesRegex(ValueError, "Unconnected"):
            audit(self.root)

    def test_release_blocked(self):
        with self.assertRaisesRegex(ValueError, "Runtime blocked"):
            audit(self.root, release=True)


if __name__ == "__main__":
    unittest.main()
