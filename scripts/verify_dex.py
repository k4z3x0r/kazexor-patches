"""Xác minh DEX trong gói bằng Android SDK, không chạy mã của gói."""
import argparse
import json
import re
import subprocess
import tempfile
import zipfile
from pathlib import Path

from validate_stock import ROOT, require, sha


def verify(dexdump, dex):
    def inspect(flag):
        result = subprocess.run([dexdump, flag, dex], capture_output=True, timeout=45)
        require(result.returncode == 0 and not result.stderr.strip(), "DEX verification failed")
        return result.stdout.decode("utf8", "replace")
    require("Checksum verified" in inspect("-c"), "DEX checksum missing")
    listing = inspect("-d")
    descriptors = re.findall(r"(?m)^\s*Class descriptor\s*:\s*'L([^;]+);'", listing)
    expected = {
        "io/kazexor/SharingKt", "io/kazexor/SharingKt$0", "io/kazexor/SharingKt$1",
        "io/kazexor/WidgetKt", "io/kazexor/WidgetKt$0", "io/kazexor/WidgetKt$1",
        "util/JsonCompatibility", "util/JsonCompatibility$Target", "util/JsonPatch",
        "util/JsonPatch$Option", "util/PatchListGeneratorKt", "util/PatchListGeneratorKt$0",
        "util/PatchListGeneratorKt$WhenMappings", "util/PatchListGeneratorKt$generatePatchList$$inlined$sortedBy$1",
    }
    require(set(descriptors) == expected and len(descriptors) == len(expected), "Unexpected DEX classes")
    sections = re.split(r"(?m)^\s*Class descriptor\s*:\s*'L([^;]+);'", listing)
    bodies = dict(zip(sections[1::2], sections[2::2]))
    for owner, entry, mutation in (
        ("SharingKt", "removeConversationTarget", "Lorg/w3c/dom/Element;.removeChild:"),
        ("WidgetKt", "lowerResizeFloor", "Lorg/w3c/dom/Attr;.setValue:"),
    ):
        body = bodies["io/kazexor/" + owner]
        for target in ("Lapp/morphe/patcher/patch/PatchDefinition;.execute:",
                       "Lio/kazexor/" + owner + ";." + entry + ":", mutation):
            require(len(re.findall(r"\binvoke-\S+\s+[^\n]*" + re.escape(target), body)) == 1,
                    "Unexpected call count: " + target)
    return len(descriptors)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("dexdump", type=Path)
    args = parser.parse_args()
    catalog = json.loads((ROOT / "patches-list.json").read_bytes())
    validation = json.loads((ROOT / "engineering/validation.json").read_bytes())
    mpp = ROOT / f"patches/build/libs/patches-{catalog['version']}.mpp"
    require(sha(mpp) == validation["bundle"], "Bundle not tested")
    with tempfile.TemporaryDirectory() as folder, zipfile.ZipFile(mpp) as archive:
        dex = Path(folder) / "classes.dex"
        require([n for n in archive.namelist() if n.endswith(".dex")] == [dex.name], "Unexpected DEX files")
        data = archive.read(dex.name)
        dex.write_bytes(data)
        count = verify(args.dexdump, dex)
        damaged = bytearray(data)
        damaged[-1] ^= 1
        dex.write_bytes(damaged)
        try:
            verify(args.dexdump, dex)
        except ValueError:
            print(f"PASS: checksum, {count} classes, both mutation calls and corruption rejection")
        else:
            raise ValueError("Corrupt DEX passed")


if __name__ == "__main__":
    main()
