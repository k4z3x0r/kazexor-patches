"""Đối chứng ngoại tuyến. Tách ảnh hưởng của việc gộp APK khỏi thay đổi XML do bản thử tạo."""
import argparse
import copy
import hashlib
import json
import zipfile
from pathlib import Path

from compare_apks import entries
from validate_stock import ROOT, require, sha, verify_output

XML = "res/xml/sharing_shortcut.xml"


def write_base(stock, patched, destination):
    baseline = json.loads((ROOT / "docs/compatibility/stock.json").read_bytes())["zalo"]
    evidence = json.loads((ROOT / "engineering/apk-comparison.json").read_bytes())["zalo"]
    require(sha(stock) == baseline["parts"]["base.apk"] and sha(patched) == evidence["patched"]["signed"],
            "Unexpected input APK")
    with zipfile.ZipFile(patched) as output:
        replacement = output.read(XML)
    require(hashlib.sha256(replacement).hexdigest() == evidence["patched"]["xml"], "Unexpected patch XML")
    with zipfile.ZipFile(stock) as original:
        names = original.namelist()
        require(names.count(XML) == 1 and len(names) == len(set(names)) and
                hashlib.sha256(original.read(XML)).hexdigest() == evidence["control"]["xml"],
                "Unexpected stock XML or duplicate entry")
        with zipfile.ZipFile(destination, "x") as result:
            for item in original.infolist():
                data = replacement if item.filename == XML else original.read(item)
                result.writestr(copy.copy(item), data)


def compare_base(stock, destination, aapt):
    base, test = entries(stock), entries(destination)
    require(base.keys() == test.keys() and [k for k in base if base[k] != test[k]] == [XML],
            "Expected exactly one changed resource")
    require(verify_output("zalo", aapt, stock, destination) == 7, "Unexpected DEX count")
    return dict(entries=len(base), changed=[XML], table=base["resources.arsc"],
                manifest=base["AndroidManifest.xml"], xml=test[XML], unsigned=sha(destination))


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("base", type=Path)
    parser.add_argument("patched", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("aapt2", type=Path)
    args = parser.parse_args()
    write_base(args.base, args.patched, args.output)
    print(json.dumps(compare_base(args.base, args.output, args.aapt2)))
