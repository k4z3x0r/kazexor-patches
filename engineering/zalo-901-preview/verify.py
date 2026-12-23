# SPDX-License-Identifier: GPL-3.0-or-later
"""Check the actual Morphe catalog and archive before staging a dev preview."""
import hashlib
import json
from pathlib import Path
import shutil
import subprocess
import zipfile


def verify_catalog(catalog):
    for name in ("Confirm Calls in Floating Chats", "Sculpted Glass Chat Controls",
                 "Per-Contact Call Auto-Record & Auto-Mute"):
        patch, = [p for p in catalog["patches"] if p["name"] == name]
        package, = patch["compatiblePackages"]
        versions = [target["version"] for target in package["targets"]]
        if package["packageName"] != "com.zing.zalo" or not patch["default"] or "26.12.01" not in versions:
            raise ValueError(f"Missing recommended Zalo 26.12.01 entry for {name}")
        if not name.startswith("Per-Contact") and versions != ["26.12.01"]:
            raise ValueError(f"Unexpected preview target for {name}")


def main():
    catalog = Path("patches-list.json")
    verify_catalog(json.loads(catalog.read_bytes()))
    source, = [p for p in Path("patches/build/libs").glob("patches-*.mpp")
               if not p.name.endswith(("-sources.mpp", "-javadoc.mpp"))]
    with zipfile.ZipFile(source) as bundle:
        if bundle.testzip() or not {"classes.dex", "extensions/zalo.mpe"}.issubset(bundle.namelist()):
            raise ValueError("Missing Android DEX or Zalo extension")
        if b"Zalo901PreviewKt" not in bundle.read("classes.dex"):
            raise ValueError("Preview declaration missing from DEX")
        extension = bundle.read("extensions/zalo.mpe")
        if not extension.startswith(b"dex\n") or not all(symbol in extension for symbol in (
            b"ChatCallWindow;", b"ChatGlassFinish;", b"SmartCallShield;", b"Blocklist only",
        )):
            raise ValueError("Missing preview code in Zalo extension")
    out = Path("build/zalo-901-preview")
    out.mkdir(parents=True, exist_ok=True)
    target = out / "KazeXor-Zalo-26.12.01-preview.mpp"
    shutil.copyfile(source, target)
    shutil.copyfile(catalog, out / catalog.name)
    digest = hashlib.sha256(target.read_bytes()).hexdigest()
    (out / "SHA256SUMS").write_text(f"{digest}  {target.name}\n", encoding="ascii")
    (out / "source-commit.txt").write_bytes(subprocess.check_output(["git", "rev-parse", "HEAD"]))


if __name__ == "__main__":
    main()
