"""Theo dõi Locket trên máy ảo thử. Không chụp màn hình hoặc nội dung nhật ký."""
import argparse
import json
import re
import subprocess
import time
from pathlib import Path

PACKAGE = "com.locket.Locket"
AVD = "kazexor-perf-patched-35"


def require(ok, detail):
    if not ok:
        raise RuntimeError(detail)


def collect(adb, serial, evidence):
    require(re.fullmatch(r"emulator-\d+", serial), "Chỉ dùng máy ảo")

    def command(*args):
        return subprocess.check_output([adb, "-s", serial, *args], timeout=30).decode("utf8", "replace").strip()

    def shell(*args):
        return command("shell", *args)

    def active():
        state = shell("dumpsys", "activity", "activities")
        return any("topResumedActivity=" in row and PACKAGE + "/.MainActivity " in row
                   for row in state.splitlines())

    def exits():
        data = shell("dumpsys", "activity", "exit-info", PACKAGE)
        require("PROCESS EXIT INFO" in data, "Thiếu thông tin tiến trình")
        return re.findall(r"\breason=(\d+)\s+\(", data)

    require(command("emu", "avd", "name").splitlines()[0] == AVD, "Sai máy ảo")
    installed = sorted(r.split()[0] for r in shell(
        "pm path com.locket.Locket | cut -d: -f2 | xargs sha256sum").splitlines())
    build = shell("getprop", "ro.build.fingerprint")
    require(build == evidence["build"] and installed == evidence["installed"], "Sai cấu hình")
    pid = shell("pidof", PACKAGE)
    original = exits()
    require(pid.isdigit() and active() and original and set(original) == {"10"}, "Sai trạng thái đầu")
    start = time.monotonic()
    records = []
    for index in range(21):
        time.sleep(max(0, start + index * 30 - time.monotonic()))
        navigate = index in (4, 8, 12, 16, 20)
        if navigate:
            shell("input", "keyevent", "HOME")
            time.sleep(2)
            require(not active(), "Không rời ứng dụng")
            result = shell("am", "start", "-W", "-n", PACKAGE + "/.MainActivity")
            require("Status: ok" in result, "Không mở lại được ứng dụng")
            time.sleep(2)
        require(active() and shell("pidof", PACKAGE) == pid and exits() == original, "Ứng dụng đổi trạng thái")
        memory = shell("dumpsys", "meminfo", PACKAGE)
        pss = int(re.search(r"TOTAL PSS:\s+(\d+)", memory)[1])
        records.append(dict(seconds=round(time.monotonic() - start, 2), pssKiB=pss, returnedHome=navigate))
        print(index, records[-1], flush=True)
    return dict(avd=AVD, build=build, installed=installed, samples=records,
                processUnchanged=True, newExitRecords=0)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("adb", type=Path)
    parser.add_argument("serial")
    parser.add_argument("evidence", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    result = collect(args.adb, args.serial, json.loads(args.evidence.read_bytes()))
    with args.output.open("x", encoding="utf8", newline="\n") as stream:
        stream.write(json.dumps(result, indent=2) + "\n")
