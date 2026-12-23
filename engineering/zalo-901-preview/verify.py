# SPDX-License-Identifier: GPL-3.0-or-later
"""Check the actual Morphe catalog and archive before staging a dev preview."""
import hashlib
import json
from pathlib import Path
import shutil
import subprocess
import zipfile


def verify_catalog(catalog):
    extra = {
        "Confirm Calls in Floating Chats",
        "Sculpted Glass Chat Controls",
        "Conversation Notification Groups and Quiet Hours",
        "Highlighted Chat Filter",
        "Draft Countdown and Text Attachments",
        "Chat Attachment Audit and PDF Export",
        "Local OA List and Timed Chat Mute",
        "Metered Network Photo Rules",
        "Composer Translation and Checked Copy",
        "Conversation Tints and Bubble Contrast",
        "Wristwatch Video Speaker Routing",
        "Visible Profile Image Export",
        "Offline Chat Image Text Search",
        "Personal Maps SDK Credential",
    }
    original = json.loads(subprocess.check_output(["git", "show", "HEAD:patches-list.json"]))
    baseline = {p["name"]: p["default"] for p in original["patches"]
                if any(c["packageName"] == "com.zing.zalo" for c in p["compatiblePackages"])}
    if len(baseline) != 65 or sum(baseline.values()) != 60 or extra.intersection(baseline):
        raise ValueError("Unexpected base catalog or duplicate research entry")
    opt_in = {"Wristwatch Video Speaker Routing", "Personal Maps SDK Credential"}
    expected = {**baseline, **{name: name not in opt_in for name in extra}}
    zalo = [p for p in catalog["patches"] if any(c["packageName"] == "com.zing.zalo" for c in p["compatiblePackages"])]
    if len(zalo) != 79 or {p["name"]: p["default"] for p in zalo} != expected:
        raise ValueError("Incomplete 26.12.01 research catalog or changed defaults")
    for patch in zalo:
        package, = patch["compatiblePackages"]
        target, = package["targets"]
        if (target["version"], target["minSdk"], target["isExperimental"]) != ("26.12.01", 32, False):
            raise ValueError(patch["name"])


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
            b"ChatCallWindow;", b"ChatGlassFinish;", b"SmartCallShield;", b"Blocklist only", b"Wave901;", b"ConversationTools;", b"Studio;", b"DeviceTools;",
            b"ArchiveTools;", b"ComposerTools;", b"Transparency;", b"LocalPolicy;",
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
