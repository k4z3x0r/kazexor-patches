"""Theo dõi Locket trên máy ảo thử. Không chụp màn hình hoặc nội dung nhật ký."""
import argparse
import json
import re
import subprocess
import time
from pathlib import Path
from measure_locket import network_totals

PACKAGE = "com.locket.Locket"
AVD = "kazexor-perf-patched-35"
LONG_AVD = "kazexor-long-locket-35"


def require(ok, detail):
    if not ok:
        raise RuntimeError(detail)


def collect(adb, serial, evidence, extended=False):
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

    def network():
        require("Forced poll" in shell("dumpsys", "netstats", "--poll"), "Không đọc được thống kê")
        return network_totals(shell("dumpsys", "netstats", "detail"), uid)

    avd = LONG_AVD if extended else AVD
    require(command("emu", "avd", "name").splitlines()[0] == avd, "Sai máy ảo")
    require(shell("getprop", "ro.debuggable") == "0" and shell("id", "-u") == "2000", "Sai ảnh hệ thống")
    installed = sorted(r.split()[0] for r in shell(
        "pm path com.locket.Locket | cut -d: -f2 | xargs sha256sum").splitlines())
    build = shell("getprop", "ro.build.fingerprint")
    require(build == evidence["build"] and installed == evidence["installed"], "Sai cấu hình")
    if extended:
        require(len(installed) == 1, "Cần đúng một APK")
        uid = re.fullmatch(r"package:com\.locket\.Locket uid:(\d+)", shell("pm", "list", "packages", "-U", PACKAGE))[1]
        require("Status: ok" in shell("am", "start", "-W", "-n", PACKAGE + "/.MainActivity"), "Không mở được")
        time.sleep(8)
    pid = shell("pidof", PACKAGE)
    original = exits()
    require(pid.isdigit() and active(), "Sai trạng thái đầu")
    if extended:
        require(not set(original) & {"4", "5", "6"}, "Đã có lỗi khởi động")
        before = network()
    else:
        require(original and set(original) == {"10"}, "Sai lịch sử khởi động")
    start = time.monotonic()
    records = []
    for index in range(61 if extended else 21):
        time.sleep(max(0, start + index * 30 - time.monotonic()))
        navigate = index > 0 and index % 4 == 0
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
    result = dict(avd=avd, build=build, installed=installed, samples=records,
                  processUnchanged=True, newExitRecords=0)
    if extended:
        received, sent = [b - a for a, b in zip(before, network(), strict=True)]
        require(min(received, sent) >= 0, "Bộ đếm bị đặt lại")
        result.update(installed=installed[0], receivedBytes=received, sentBytes=sent, loggedIn=False)
    return result


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("adb", type=Path)
    parser.add_argument("serial")
    parser.add_argument("evidence", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--extended", action="store_true", help="Máy ảo mới, chưa đăng nhập, 30 phút")
    args = parser.parse_args()
    require(not args.output.exists(), "Tệp kết quả đã tồn tại")
    result = collect(args.adb, args.serial, json.loads(args.evidence.read_bytes()), args.extended)
    with args.output.open("x", encoding="utf8", newline="\n") as stream:
        stream.write(json.dumps(result, indent=2) + "\n")
