"""Đo một bộ Zalo duy nhất trên dữ liệu AVD mới đã xóa."""
import argparse
import hashlib
import json
import re
import subprocess
import time
from pathlib import Path

import observe_zalo as base


def capture(adb, serial, variant, files, expected, name, output):
    require = base.require

    def command(*args):
        return subprocess.check_output([str(adb), "-s", serial, *map(str, args)],
                                       timeout=120).decode("utf8", "replace").strip()

    def shell(*args):
        return command("shell", *args)

    require(command("emu", "avd", "name").splitlines()[0] == name, "Sai AVD")
    require(shell("getprop", "ro.build.version.sdk") == "34" and
            shell("getprop", "ro.debuggable") == "0" and shell("id", "-u") == "2000" and
            shell("getprop", "sys.boot_completed") == "1", "Sai môi trường API 34")
    abi = shell("getprop", "ro.product.cpu.abilist").split(",")
    require("arm64-v8a" in abi, "Thiếu ABI ARM64")
    require(not shell("pm", "list", "packages", "-u", base.PACKAGE), "Có dữ liệu Zalo trước lượt")
    install = command("install-multiple" if len(files) > 1 else "install", *files)
    require("Success" in install, "Cài đặt thất bại")
    hashes = []
    for line in shell("pm", "path", base.PACKAGE).splitlines():
        match = re.fullmatch(r"package:(/data/app/[A-Za-z0-9_./=~-]+\.apk)", line)
        require(match, "Đường dẫn APK không hợp lệ")
        hashes.append(shell("sha256sum", match[1]).split()[0])
    hashes.sort()
    require(hashes == sorted(expected), "APK đã cài không khớp")

    intent = ["-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", "-p", base.PACKAGE]
    activity = shell("cmd", "package", "resolve-activity", "--brief", *intent).splitlines()[-1]
    require(activity in (base.PACKAGE + "/.ui.SplashActivity", base.PACKAGE + "/com.zing.zalo.ui.SplashActivity"),
            "Không tìm thấy SplashActivity")
    before = shell("dumpsys", "activity", "exit-info", base.PACKAGE)
    prior = len(re.findall(r"\bprocess=com\.zing\.zalo\s", before))
    require(prior == 0, "Hồ sơ thoát ban đầu không rỗng")

    start = command("shell", "am", "start", "-W", *intent[:-2], "-n", activity)
    require("Status: ok" in start, "Không khởi động được activity")
    samples = []
    for seconds in base.WAITS:
        time.sleep(seconds)
        state = shell("dumpsys", "activity", "activities")
        foreground = any("topResumedActivity=" in row and base.PACKAGE + "/" in row
                         for row in state.splitlines())
        running = bool(shell("pidof " + base.PACKAGE + " || true"))
        samples.append(dict(waitAfterStartSeconds=seconds, running=running, foreground=foreground))
        print(variant, samples[-1], flush=True)

    after = shell("dumpsys", "activity", "exit-info", base.PACKAGE)
    exits = []
    for record in re.split(r"\bprocess=", after)[1:]:
        if not re.match(r"com\.zing\.zalo\s", record):
            continue
        reason = re.search(r"\breason=(\d+) \(([A-Z_ ()]+)\)", record)
        status = re.search(r"\bstatus=(-?\d+)", record)
        require(reason and status, "Thiếu lý do thoát")
        exits.append(dict(reason=int(reason[1]), name=reason[2], status=int(status[1])))
    require(len(exits) == len(re.findall(r"\bprocess=com\.zing\.zalo\s", after)), "Sai số lý do thoát")

    # Keep only stable diagnostic categories. Do not write raw log lines or app content.
    logs = command("logcat", "-d", "-b", "crash", "-v", "brief")
    categories = {}
    for line in logs.splitlines():
        if "com.zing.zalo" not in line and "AndroidRuntime" not in line:
            continue
        for key, pattern in {
            "fatal_exception": r"FATAL EXCEPTION",
            "security_exception": r"SecurityException",
            "signature_or_certificate": r"(?i)(signature|certificate|signing identity)",
            "integrity_or_tamper": r"(?i)(integrity|tamper|repackag|modified package)",
            "native_linker": r"(?i)(UnsatisfiedLinkError|dlopen failed|linker)",
            "verification": r"(?i)(VerifyError|NoClassDefFoundError|ClassNotFoundException)",
        }.items():
            if re.search(pattern, line):
                categories[key] = categories.get(key, 0) + 1

    result = dict(avd=name, variant=variant, sdk=34,
                  build=shell("getprop", "ro.build.fingerprint"), abi=abi,
                  waitSeconds=base.WAITS, installed=hashes, component=activity,
                  startOk=True, baselineExitRecords=prior, samples=samples,
                  exits=exits, filteredCrashCategories=categories,
                  status="PASS" if all(s["running"] and s["foreground"] for s in samples) and not exits else "FAIL")
    with output.open("x", encoding="utf8", newline="\n") as stream:
        stream.write(json.dumps(result, indent=2) + "\n")
    installed_now = sorted(
        shell("sha256sum", re.fullmatch(r"package:(/data/app/[A-Za-z0-9_./=~-]+\.apk)", line)[1]).split()[0]
        for line in shell("pm", "path", base.PACKAGE).splitlines())
    require(installed_now == hashes, "APK đã cài đổi")
    require("Success" in command("uninstall", base.PACKAGE), "Không gỡ được APK thử")
    print(variant, result["status"], "isolated exits", len(exits), categories, flush=True)
    return result


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("adb", type=Path)
    parser.add_argument("serial")
    parser.add_argument("stock", type=Path)
    parser.add_argument("inputs", type=Path)
    parser.add_argument("tools", type=Path)
    parser.add_argument("variant", choices=("stock", "control", "patched"))
    parser.add_argument("output", type=Path)
    parser.add_argument("--avd", required=True)
    args = parser.parse_args()
    require = base.require
    require(re.fullmatch(r"kazexor-zalo-api34-(stock|control|patched)", args.avd) and
            args.avd.endswith("-" + args.variant), "Tên AVD sai")
    require(not args.output.exists(), "Kết quả đã tồn tại")
    variants, expected = base.verify_inputs(args.stock, args.inputs, args.tools)
    capture(args.adb, args.serial, args.variant, variants[args.variant],
            expected[args.variant], args.avd, args.output)
