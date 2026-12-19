"""Đo một bộ Zalo duy nhất trên dữ liệu AVD mới đã xóa."""
import argparse
import hashlib
import json
import re
import subprocess
import time
from pathlib import Path

import observe_zalo as base


def filtered_crash_diagnostics(logs, pids):
    categories = {}
    exception_types = set()
    relevant_lines = []
    fatal_blocks = []
    active_fatal = []
    for line in logs.splitlines():
        if "FATAL EXCEPTION" in line:
            if active_fatal:
                fatal_blocks.append(active_fatal)
            active_fatal = [line]
        elif active_fatal:
            active_fatal.append(line)
    if active_fatal:
        fatal_blocks.append(active_fatal)
    for block in fatal_blocks:
        if any(re.search(r"\bProcess:\s*com\.zing\.zalo(?::|,|\s)", line) or
               re.search(r"\(\s*(\d+)\)\s*:", line) and
               int(re.search(r"\(\s*(\d+)\)\s*:", line)[1]) in pids for line in block):
            relevant_lines.extend(block)
            categories["fatal_exception"] = categories.get("fatal_exception", 0) + 1
    patterns = {
        "security_exception": r"SecurityException",
        "signature_or_certificate": r"(?i)(signature|certificate|signing identity)",
        "integrity_or_tamper": r"(?i)(integrity|tamper|repackag|modified package)",
        "native_linker": r"(?i)(UnsatisfiedLinkError|dlopen failed|linker)",
        "verification": r"(?i)(VerifyError|NoClassDefFoundError|ClassNotFoundException)",
        "system_exit_call": r"(?i)\bSystem\.exit(?:\s*\(|\s+called,\s*status:)",
        "kill_process_call": r"(?i)\bProcess\.killProcess\s*\(",
        "exit_requested": r"(?i)\bexit requested\b",
        "process_died": r"(?i)\bProcess\b.{0,80}\bdied\b",
        "process_killed": r"(?i)\bProcess\b.{0,80}\bkilled\b",
        "process_exited": r"(?i)\bProcess\b.{0,80}\bexited\b",
        "force_stopping": r"(?i)\bforce stopping\b",
    }
    for line in logs.splitlines():
        pid_match = re.search(r"\(\s*(\d+)\)\s*:", line)
        if "com.zing.zalo" in line or (pid_match and int(pid_match[1]) in pids):
            relevant_lines.append(line)
    relevant_lines = list(dict.fromkeys(relevant_lines))
    for line in relevant_lines:
        for key, pattern in patterns.items():
            if re.search(pattern, line):
                categories[key] = categories.get(key, 0) + 1
    for line in relevant_lines:
        match = re.search(r"\b([A-Za-z_$][\w$]*(?:\.[A-Za-z_$][\w$]*)*(?:Exception|Error))(?::|$)", line)
        if match:
            exception_types.add(match[1])
    return categories, sorted(exception_types)


def parse_exit_info(after):
    """Tách theo từng bản ghi để PID trước trường process không lẫn sang lượt khác."""
    base.require("PROCESS EXIT INFO" in after, "Thiếu tiêu đề hồ sơ thoát")
    exits, pids = [], set()
    for record in re.split(r"\bApplicationExitInfo\b", after)[1:]:
        processes = re.findall(r"\bprocess=(\S+)", record)
        base.require(len(processes) == 1, "Không tách được hồ sơ từng tiến trình")
        if processes[0] != base.PACKAGE:
            continue
        reason = re.search(r"\breason=(\d+) \(([A-Z_ ()]+)\)", record)
        status = re.search(r"\bstatus=(-?\d+)", record)
        base.require(reason and status, "Thiếu lý do thoát")
        pid = re.search(r"\bpid=(\d+)", record)
        base.require(pid and int(pid[1]) > 0, "Thiếu PID tiến trình thoát")
        pids.add(int(pid[1]))
        subreason = re.search(r"\bsubreason=(\d+) \(([A-Z_ ()]+)\)", record)
        importance = re.search(r"\bimportance=(\d+)", record)
        pss = re.search(r"\bpss=(\d+)", record)
        rss = re.search(r"\brss=(\d+)", record)
        exits.append(dict(reason=int(reason[1]), name=reason[2], status=int(status[1]),
                          subreasonCode=int(subreason[1]) if subreason else None,
                          subreasonName=subreason[2] if subreason else None,
                          importance=int(importance[1]) if importance else None,
                          pssKiB=int(pss[1]) if pss else None,
                          rssKiB=int(rss[1]) if rss else None))
    base.require(len(exits) == len(re.findall(r"\bprocess=com\.zing\.zalo(?:\s|$)", after)), "Sai số lý do thoát")
    return exits, pids


def capture(adb, serial, variant, files, expected, name, output, settle_seconds):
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
    time.sleep(settle_seconds)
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
    prior = len(parse_exit_info(before)[0])
    require(prior == 0, "Hồ sơ thoát ban đầu không rỗng")

    command("logcat", "-c")
    start = command("shell", "am", "start", "-W", *intent[:-2], "-n", activity)
    require("Status: ok" in start, "Không khởi động được activity")
    samples = []
    pids = set()
    for seconds in base.WAITS:
        time.sleep(seconds)
        state = shell("dumpsys", "activity", "activities")
        foreground = any("topResumedActivity=" in row and base.PACKAGE + "/" in row
                         for row in state.splitlines())
        running_pids = shell("pidof " + base.PACKAGE + " || true")
        running = bool(running_pids)
        pids.update(int(pid) for pid in running_pids.split() if pid.isdigit())
        samples.append(dict(waitAfterStartSeconds=seconds, running=running, foreground=foreground))
        print(variant, samples[-1], flush=True)

    after = shell("dumpsys", "activity", "exit-info", base.PACKAGE)
    exits, exited_pids = parse_exit_info(after)
    pids.update(exited_pids)

    # Keep only stable diagnostic categories. Do not write raw log lines or app content.
    logs = command("logcat", "-d", "-b", "all", "-v", "brief")
    categories, exception_types = filtered_crash_diagnostics(logs, pids)

    result = dict(avd=name, variant=variant, sdk=34,
                  build=shell("getprop", "ro.build.fingerprint"), abi=abi,
                  waitSeconds=base.WAITS, installed=hashes, component=activity,
                  startOk=True, settleSeconds=settle_seconds, baselineExitRecords=prior, samples=samples,
                  exits=exits, filteredRuntimeCategories=categories,
                  filteredExceptionTypes=exception_types,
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
    parser.add_argument("--settle-seconds", type=int, default=30)
    args = parser.parse_args()
    require = base.require
    require(0 <= args.settle_seconds <= 120, "Khoảng chờ không hợp lệ")
    require(re.fullmatch(r"kazexor-zalo-api34-(stock|control|patched)", args.avd) and
            args.avd.endswith("-" + args.variant), "Tên AVD sai")
    require(not args.output.exists(), "Kết quả đã tồn tại")
    variants, expected = base.verify_inputs(args.stock, args.inputs, args.tools)
    capture(args.adb, args.serial, args.variant, variants[args.variant],
            expected[args.variant], args.avd, args.output, args.settle_seconds)
