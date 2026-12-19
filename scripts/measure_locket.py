"""Đo khởi động và bộ đếm theo UID trên hai máy ảo trống dành riêng cho thử nghiệm."""
import argparse
import json
import re
import subprocess
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PACKAGE = "com.locket.Locket"


def require(ok, detail):
    if not ok:
        raise RuntimeError(detail)


CRASH_OR_ANR = frozenset({4, 5, 6})


def exit_snapshot(data):
    """Chỉ giữ định danh bản ghi trong bộ nhớ, không lưu mô tả hay nhật ký."""
    require("PROCESS EXIT INFO" in data, "Thiếu tiêu đề hồ sơ thoát")
    chunks = re.split(r"(?m)^[ \t]*ApplicationExitInfo[ \t]+#\d+:[ \t]*\r?$", data)
    require(not re.search(r"\b(?:ApplicationExitInfo|reason=|process=)", chunks[0]),
            "Sai định dạng hồ sơ thoát")
    result = []
    for chunk in chunks[1:]:
        metadata = re.split(r"\bdescription=", chunk, maxsplit=1)[0]
        require("ApplicationExitInfo" not in chunk, "Không tách được bản ghi thoát")
        def field(pattern):
            values = re.findall(pattern, metadata)
            require(len(values) == 1, "Trường hồ sơ thoát thiếu hoặc trùng")
            return values[0]

        process = field(r"\bprocess=(\S+)")
        require(process == PACKAGE or process.startswith(PACKAGE + ":"), "Sai tiến trình thử")
        stamp = field(r"\btimestamp=([^\r\n]+?)\s+pid=")
        pid = int(field(r"\bpid=(\d+)\b"))
        reason = int(field(r"\breason=(\d+)\s+\("))
        require(stamp.strip() and pid > 0, "Sai thời điểm hoặc PID")
        result.append((process, stamp, pid, reason))
    return tuple(sorted(result))


def crash_count(records):
    return sum(record[3] in CRASH_OR_ANR for record in records)


def network_totals(data, uid):
    counters = [0, 0]
    found = selected = False
    for line in data.splitlines():
        if "ident=" in line or "uid=" in line:
            selected = f" uid={uid} " in line and re.search(r"\btag=0x0(?:\s|$)", line) is not None
        elif selected:
            pair = re.search(r"\brb=(\d+)\b.*\btb=(\d+)\b", line)
            if pair:
                found = True
                counters[0] += int(pair[1])
                counters[1] += int(pair[2])
    require(found, "Không có bộ đếm mạng độc lập")
    return counters


def run(adb, serial, mode):
    require(re.fullmatch(r"emulator-\d+", serial), "Chỉ chạy trên máy ảo")
    avd = f"kazexor-perf-{mode}-35"

    def command(*args):
        return subprocess.check_output([adb, "-s", serial, *args], timeout=60).decode("utf8", "replace").strip()

    def shell(*args):
        return command("shell", *args)

    def network():
        require("Forced poll" in shell("dumpsys", "netstats", "--poll"), "Không làm mới được bộ đếm")
        return network_totals(shell("dumpsys", "netstats", "detail"), uid)

    def foreground():
        lines = shell("dumpsys", "activity", "activities").splitlines()
        require(any("topResumedActivity=" in line and PACKAGE + "/.MainActivity " in line
                    for line in lines), "Locket không ở tiền cảnh")

    def errors():
        info = shell("dumpsys", "activity", "exit-info", PACKAGE)
        return crash_count(exit_snapshot(info))

    require(command("emu", "avd", "name").splitlines()[0] == avd, "Sai máy ảo")
    build = shell("getprop", "ro.build.fingerprint")
    previous = json.loads((ROOT / f"engineering/widget-{mode}.json").read_bytes())
    require(build == previous["build"], "Sai ảnh hệ thống")
    installed = sorted(row.split()[0] for row in shell(
        "pm path com.locket.Locket | cut -d: -f2 | xargs sha256sum").splitlines())
    require(installed == previous["installed"], "Sai APK thử")
    uid = re.fullmatch(r"package:com\.locket\.Locket uid:(\d+)", shell("pm", "list", "packages", "-U", PACKAGE))
    require(uid, "Sai UID")
    uid = uid[1]
    foreground()
    require(errors() == 0, "Có lỗi trước khi thử")
    shell("dumpsys", "battery", "unplug")
    try:
        shell("dumpsys", "batterystats", "--reset")
        before = network()
        start = time.monotonic()
        cold = []
        pss = []
        for _ in range(3):
            result = shell("am", "start", "-S", "-W", "-n", PACKAGE + "/.MainActivity")
            require("Status: ok" in result and "LaunchState: COLD" in result, "Khởi động không hợp lệ")
            cold.append(int(re.search(r"TotalTime: (\d+)", result)[1]))
            time.sleep(5)
            foreground()
            pss.append(int(re.search(r"TOTAL PSS:\s+(\d+)", shell("dumpsys", "meminfo", PACKAGE))[1]))
            shell("input", "keyevent", "HOME")
            time.sleep(2)
        shell("am", "start", "-W", "-n", PACKAGE + "/.MainActivity")
        for _ in range(12):
            time.sleep(5)
            foreground()
        after = network()
        elapsed = round(time.monotonic() - start, 2)
        delta = [b - a for a, b in zip(before, after)]
        require(min(delta) >= 0 and errors() == 0, "Bộ đếm bị đặt lại hoặc có lỗi tiến trình")
        stats = shell("dumpsys", "batterystats", "--checkin", PACKAGE)
        power = re.search(rf"(?m)^9,{uid},l,pwi,uid,([\d.]+),", stats)
        cpu = re.search(rf"(?m)^9,{uid},l,cpu,(\d+),(\d+),", stats)
        return dict(mode=mode, avd=avd, build=build, installed=installed, elapsedSeconds=elapsed,
                    coldMs=cold, pssKiB=pss, foregroundChecks=12, crashOrAnrExits=0,
                    receivedBytes=delta[0], sentBytes=delta[1], modeledUidMah=float(power[1]) if power else None,
                    cpuUserSystemMs=list(map(int, cpu.groups())) if cpu else None)
    finally:
        shell("dumpsys", "battery", "reset")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("adb", type=Path)
    parser.add_argument("serial")
    parser.add_argument("mode", choices=["stock", "patched"])
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    result = run(args.adb, args.serial, args.mode)
    with args.output.open("x", encoding="utf8", newline="\n") as stream:
        stream.write(json.dumps(result, indent=2) + "\n")
    print(json.dumps(result))
