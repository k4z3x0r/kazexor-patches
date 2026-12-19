"""Chạy trong thư mục v2 với đầu vào do chủ dự án cung cấp, không tải APK."""
import argparse
import hashlib
import json
import re
import subprocess
import tempfile
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CLI = "7d6a28a58bd772f80646f6c4aa3bf5fae7836ded0702705750a5bd5d6144b583"


def sha(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def require(condition, why):
    if not condition:
        raise ValueError(why)


def run(*args):
    process = subprocess.run(args, stderr=subprocess.STDOUT, stdout=subprocess.PIPE)
    result = process.stdout.decode("utf-8", "replace")
    require(process.returncode == 0 and not re.search(r"(?im)^(?:error|fatal):", result),
            f"{Path(args[0]).name} failed\n{result[-2400:]}")
    return result


def verify_output(app, tools, base, apk):
    xml = "sharing_shortcut" if app == "zalo" else "locket_widget_info"
    def tree(path):
        return run(tools, "dump", "xmltree", path, "--file", f"res/xml/{xml}.xml")
    before, after = tree(base), tree(apk)
    if app == "zalo":
        require(before.count("E: share-target ") == 1 and "TempShareViaActivity" in before,
                "Unrecognized stock shortcut")
        require("E: shortcuts " in after and "E: share-target " not in after,
                "Conversation target survived")
        manifest = run(tools, "dump", "xmltree", apk, "--file", "AndroidManifest.xml")
        require("android.intent.action.SEND" in manifest and "DirectShareChooserService" in manifest,
                "Missing general share action or legacy chooser")
    else:
        for axis in ("Width", "Height"):
            for tag, value, doc in [("minResize", 110, before), ("minResize", 48, after),
                                    ("targetCell", 2, before), ("targetCell", 2, after)]:
                unit = r"(?:\.0+)?dp" if tag == "minResize" else ""
                require(re.search(rf":{tag}{axis}\([^)]+\)={value}{unit}\s", doc + "\n"),
                        f"{tag}{axis} mismatch")
    with zipfile.ZipFile(base) as src, zipfile.ZipFile(apk) as dst:
        def dex(z):
            return {p: hashlib.sha256(z.read(p)).hexdigest() for p in z.namelist() if p.endswith(".dex")}
        original = dex(src)
        require(original and original == dex(dst), "DEX changed")
        require(dst.testzip() is None, "APK CRC failure")
    return len(original)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("apk_directory", type=Path)
    parser.add_argument("build_tools", type=Path)
    parser.add_argument("cli", type=Path)
    parser.add_argument("report", type=Path)
    args = parser.parse_args()
    require(sha(args.cli) == CLI, "Unexpected CLI SHA-256")
    baseline = json.loads((ROOT / "docs/compatibility/stock.json").read_text(encoding="utf8"))
    catalog = json.loads((ROOT / "patches-list.json").read_text(encoding="utf8"))
    mpp = ROOT / f"patches/build/libs/patches-{catalog['version']}.mpp"
    def tool(name, ext):
        windows = args.build_tools / (name + ext)
        return windows if windows.exists() else args.build_tools / name
    aapt = tool("aapt2", ".exe")
    signer = tool("apksigner", ".bat")
    results = {"bundle": sha(mpp), "cli": CLI, "apps": {}}
    with tempfile.TemporaryDirectory() as tmp:
        for app, spec in baseline.items():
            files = args.apk_directory / app
            parts = sorted(files.glob("*.apk"))
            require({p.name: sha(p) for p in parts} == spec["parts"], f"{app} input set changed")
            for part in parts:
                signature = run(signer, "verify", "--print-certs", part)
                certs = re.findall(r"Signer #\d+ certificate SHA-256 digest: (\w+)", signature)
                require(certs == [spec["signer"]], "Unexpected certificate")
                info = run(aapt, "dump", "badging", part)
                if part.name != "base.apk":
                    split = part.stem.removeprefix("split_")
                    require(f"split='{split}'" in info.splitlines()[0] and
                            "versionName=''" in info.splitlines()[0], "Unexpected split metadata")
                for key in (("name", "versionCode", "versionName") if part.name == "base.apk"
                            else ("name", "versionCode")):
                    require(f"{key}='{spec[key]}'" in info.splitlines()[0], f"{app} {key} mismatch")
            package = Path(tmp) / (app + ".apks")
            with zipfile.ZipFile(package, "w") as archive:
                for part in parts:
                    archive.write(part, part.name)
            output = Path(tmp) / (app + ".apk")
            report = run("java", "-Xmx4g", "-jar", args.cli, "patch", "-p", mpp,
                         "--exclusive", "-e", spec["patch"], "--validate", "--unsigned",
                         "-o", output, package)
            require(report.count("INFO: Applied: ") == 1 and "Applied: " + spec["patch"] in report,
                    "Patch was skipped or more than one patch ran")
            count = verify_output(app, aapt, files / "base.apk", output)
            results["apps"][app] = {"stock": spec["parts"]["base.apk"], "unsigned": sha(output),
                                    "dexUnchanged": count, "resources": "PASS", "validate": "PASS"}
    args.report.write_text(json.dumps(results, indent=2) + "\n", encoding="utf8")
    print(json.dumps(results))


if __name__ == "__main__":
    main()
