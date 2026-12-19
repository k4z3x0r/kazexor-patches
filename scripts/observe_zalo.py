"""Đối chứng ba bộ cài Zalo trên máy ảo Android 14 mới, không đọc nội dung người dùng."""
import argparse
import hashlib
import json
import os
import re
import subprocess
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
AVD = "kazexor-zalo-api34"
PACKAGE = "com.zing.zalo"
WAITS = [3, 7, 15]


def require(condition, reason):
    if not condition:
        raise RuntimeError(reason)


def sample_times():
    """Đo từ lúc lệnh mở trả về, tính cả thời gian chạy ADB giữa hai mẫu."""
    start = time.monotonic()
    for target in WAITS:
        time.sleep(max(0, target - (time.monotonic() - start)))
        yield target, round((time.monotonic() - start) * 1000)


def read(path):
    return json.loads((ROOT / path).read_bytes())


def verify_inputs(stock, inputs, tools):
    baseline = read("docs/compatibility/stock.json")["zalo"]
    split = read("engineering/zalo-split.json")
    runtime = read("engineering/runtime.json")
    parts = list(baseline["parts"])
    require(parts[0] == "base.apk" and len(parts) == 3, "Sai các phần cài đặt")
    variants = {"stock": [stock / name for name in parts],
                "control": [inputs / "split-zalo" / name for name in ["control.apk", *parts[1:]]],
                "patched": [inputs / "case/zalo-test.apk"]}
    expected = {"stock": list(baseline["parts"].values()),
                "control": split["runs"]["control"]["installed"], "patched": [runtime["zalo"]["signed"]]}
    for mode, files in variants.items():
        cert = baseline["signer"] if mode == "stock" else runtime["testCertificateSHA256"]
        for file, sha in zip(files, expected[mode], strict=True):
            with file.open("rb") as stream:
                require(hashlib.file_digest(stream, "sha256").hexdigest() == sha, file.name)
            signer = tools / ("apksigner.bat" if os.name == "nt" else "apksigner")
            signature = subprocess.check_output([signer, "verify", "--print-certs", file], timeout=60).decode()
            require(re.findall(r"Signer #\d+ certificate SHA-256 digest: (\w+)", signature) == [cert],
                    "Sai chứng thư")
            align = tools / ("zipalign.exe" if os.name == "nt" else "zipalign")
            subprocess.run([align, "-c", "-p", "4", file], check=True, timeout=60)
    return variants, expected


def collect(adb, serial, variants, expected):
    require(re.fullmatch(r"emulator-\d+", serial), "Chỉ dùng máy ảo")

    def command(*args):
        return subprocess.check_output([adb, "-s", serial, *args], timeout=120).decode("utf8", "replace").strip()

    def shell(*args):
        return command("shell", *args)

    def confirm():
        require(command("emu", "avd", "name").splitlines()[0] == AVD and
                shell("getprop", "ro.build.version.sdk") == "34" and
                shell("getprop", "ro.debuggable") == "0" and shell("id", "-u") == "2000",
                "Sai môi trường thử")

    def installed():
        paths = shell("pm", "path", PACKAGE).splitlines()
        require(paths and all(re.fullmatch(r"package:/data/app/[A-Za-z0-9_./=~-]+\.apk", p) for p in paths),
                "Đường dẫn APK không hợp lệ")
        return sorted(shell("sha256sum", p.removeprefix("package:")).split()[0] for p in paths)

    confirm()
    abi = shell("getprop", "ro.product.cpu.abilist").split(",")
    require(shell("getprop", "sys.boot_completed") == "1" and "arm64-v8a" in abi, "Chưa sẵn sàng")
    evidence = dict(avd=AVD, build=shell("getprop", "ro.build.fingerprint"), abi=abi,
                    sdk=34, waitSeconds=WAITS, runs={})
    for mode, files in variants.items():
        confirm()
        require(not shell("pm", "list", "packages", "-u", PACKAGE), "Máy có dữ liệu cũ")
        require("Success" in command("install-multiple" if len(files) > 1 else "install", *files),
                "Cài đặt thất bại")
        hashes = installed()
        require(hashes == sorted(expected[mode]), "Gói cài không khớp")
        intent = ["-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", "-p", PACKAGE]
        component = shell("cmd", "package", "resolve-activity", "--brief", *intent).splitlines()[-1]
        require(component in (PACKAGE + "/.ui.SplashActivity", PACKAGE + "/" + PACKAGE + ".ui.SplashActivity"),
                "Sai điểm mở từ trình khởi chạy")
        launch = shell("am", "start", "-W", *intent[:-2], "-n", component)
        require("Status: ok" in launch, "Không gửi được lệnh mở")
        samples = []
        for seconds, elapsed in sample_times():
            state = shell("dumpsys", "activity", "activities")
            foreground = any("topResumedActivity=" in row and PACKAGE + "/" in row for row in state.splitlines())
            running = bool(shell("pidof " + PACKAGE + " || true"))
            samples.append(dict(waitAfterStartSeconds=seconds, elapsedMs=elapsed,
                                running=running, foreground=foreground))
        raw = shell("dumpsys", "activity", "exit-info", PACKAGE)
        require("PROCESS EXIT INFO" in raw, "Thiếu hồ sơ thoát")
        exits = []
        for record in re.split(r"\bprocess=", raw)[1:]:
            if not re.match(r"com\.zing\.zalo\s", record):
                continue
            reason = re.search(r"\breason=(\d+) \(([A-Z_ ()]+)\)", record)
            status = re.search(r"\bstatus=(-?\d+)", record)
            require(reason and status, "Thiếu lý do thoát")
            exits.append(dict(reason=int(reason[1]), name=reason[2], status=int(status[1])))
        require(len(exits) == len(re.findall(r"\bprocess=com\.zing\.zalo\s", raw)),
                "Sai số bản ghi thoát của tiến trình chính")
        result = dict(installed=hashes, component=component, startOk=True, samples=samples, exits=exits)
        evidence["runs"][mode] = result
        print(mode, samples, exits, flush=True)
        confirm()
        require(installed() == hashes and "Success" in command("uninstall", PACKAGE),
                "Không gỡ được gói thử")
    return evidence


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("adb", type=Path)
    parser.add_argument("serial")
    parser.add_argument("stock", type=Path)
    parser.add_argument("inputs", type=Path)
    parser.add_argument("tools", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    require(not args.output.exists(), "Đích đã tồn tại")
    data = collect(args.adb, args.serial, *verify_inputs(args.stock, args.inputs, args.tools))
    with args.output.open("x", encoding="utf8", newline="\n") as output:
        output.write(json.dumps(data, indent=2) + "\n")
