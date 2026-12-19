"""Ba cặp khởi động theo thứ tự đối xứng, trên cùng máy ảo thử và cùng dữ liệu trống."""
import argparse
import json
import re
import subprocess
import time
from pathlib import Path

from measure_locket import PACKAGE, ROOT, require
from validate_stock import sha

ORDER = ("patched", "control", "control", "patched", "control", "patched")


def run(adb, serial, inputs):
    require(re.fullmatch(r"emulator-\d+", serial), "Chỉ chạy trên máy ảo")
    evidence = json.loads((ROOT / "engineering/apk-comparison.json").read_bytes())["locket"]
    previous = json.loads((ROOT / "engineering/perf-patched.json").read_bytes())

    def command(*args):
        return subprocess.check_output([adb, "-s", serial, *args], timeout=100).decode("utf8", "replace").strip()

    def shell(*args):
        return command("shell", *args)

    def installed():
        files = shell("pm path com.locket.Locket | cut -d: -f2 | xargs sha256sum").splitlines()
        require(len(files) == 1, "Cần đúng một APK")
        return files[0].split()[0]

    def foreground():
        state = shell("dumpsys", "activity", "activities")
        require(any("topResumedActivity=" in line and PACKAGE + "/.MainActivity " in line
                    for line in state.splitlines()), "Locket không ở tiền cảnh")

    def launch():
        result = shell("am", "start", "-S", "-W", "-n", PACKAGE + "/.MainActivity")
        require("Status: ok" in result and "LaunchState: COLD" in result, "Không mở được ứng dụng")
        time.sleep(5)
        foreground()
        return int(re.search(r"TotalTime: (\d+)", result)[1])

    def verify_avd():
        require(command("emu", "avd", "name").splitlines()[0] == previous["avd"] == "kazexor-perf-patched-35",
                "Sai máy thử")
        require(shell("getprop", "ro.build.fingerprint") == previous["build"], "Sai Android")

    verify_avd()
    files = {"patched": inputs / "locket-test.apk", "control": inputs / "locket-control.apk"}
    hashes = {mode: sha(path) for mode, path in files.items()}
    require(all(hashes[m] == evidence[m]["signed"] for m in files) and
            hashes["control"] != hashes["patched"] and installed() in hashes.values(), "Sai bản thử")
    samples = []
    for mode in ORDER:
        verify_avd()
        require(installed() in hashes.values() and sha(files[mode]) == hashes[mode], "Tệp đầu vào bị thay")
        result = command("install", "--no-incremental", "-r", str(files[mode]))
        require("Success" in result and installed() == hashes[mode], "Không cài được bản đối chiếu")
        warmup = launch()
        shell("input", "keyevent", "HOME")
        time.sleep(2)
        cold = launch()
        pss = int(re.search(r"TOTAL PSS:\s+(\d+)", shell("dumpsys", "meminfo", PACKAGE))[1])
        samples.append(dict(mode=mode, warmupMs=warmup, coldMs=cold, pssKiB=pss))
        print(samples[-1], flush=True)
        shell("input", "keyevent", "HOME")
        time.sleep(2)
    return dict(build=previous["build"], avd=previous["avd"], inputs=hashes, samples=samples)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("adb", type=Path)
    parser.add_argument("serial")
    parser.add_argument("inputs", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    result = run(args.adb, args.serial, args.inputs)
    with args.output.open("x", encoding="utf8", newline="\n") as stream:
        stream.write(json.dumps(result, indent=2) + "\n")
