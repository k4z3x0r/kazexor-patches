"""Thử widget bằng thao tác thật trên Pixel Launcher của ba AVD thử nghiệm riêng."""
import argparse
import json
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PACKAGE = "com.locket.Locket"
LAUNCHER = "com.google.android.apps.nexuslauncher"


def require(condition, detail):
    if not condition:
        raise RuntimeError(detail)


def bounds(node):
    coords = list(map(int, re.findall(r"\d+", node.get("bounds", ""))))
    require(len(coords) == 4, "Thiếu tọa độ")
    return coords


def center(node):
    left, top, right, bottom = bounds(node)
    return (left + right) // 2, (top + bottom) // 2


def dimensions(node):
    left, top, right, bottom = bounds(node)
    return [right - left, bottom - top]


def run(adb, serial, mode):
    require(re.fullmatch(r"emulator-\d+", serial), "Chỉ chạy trên AVD")
    avd = {"stock": "kazexor-widget-control-35", "control": "kx-widget-merged-35",
           "patched": "kazexor-widget-35"}[mode]
    patched = mode == "patched"

    def command(*args):
        output = subprocess.check_output([adb, "-s", serial, *map(str, args)], timeout=30)
        return output.decode("utf8", "replace").strip()

    def shell(*args):
        return command("shell", *args)

    def active():
        info = shell("dumpsys", "activity", "activities")
        matches = re.findall(r"topResumedActivity=.*? u0 ([\w.]+)/([\w.]+)", info)
        require(len(matches) == 1, "Không xác định được ứng dụng đang mở")
        return matches[0]

    require(command("emu", "avd", "name").splitlines()[0] == avd, "Sai máy thử")
    require(shell("getprop", "ro.build.version.sdk") == "35" and
            shell("wm", "size") == "Physical size: 1080x2400" and
            shell("wm", "density") == "Physical density: 420", "Sai cấu hình màn hình")
    require(active()[0] == LAUNCHER, "Cần mở Pixel Launcher trước khi thử")
    baseline = json.loads((ROOT / "docs/compatibility/stock.json").read_bytes())["locket"]
    runtime = json.loads((ROOT / "engineering/runtime.json").read_bytes())["locket"]
    comparison = json.loads((ROOT / "engineering/apk-comparison.json").read_bytes())["locket"]
    expected = {"stock": sorted(baseline["parts"].values()),
                "control": [comparison["control"]["signed"]], "patched": [runtime["signed"]]}[mode]
    installed = sorted(line.split()[0] for line in shell(
        "pm path com.locket.Locket | cut -d: -f2 | xargs sha256sum").splitlines())
    require(installed == expected, "APK cài đặt không khớp hồ sơ")

    def snapshot():
        xml = command("exec-out", "uiautomator", "dump", "/dev/tty")
        require("</hierarchy>" in xml, "Không đọc được cây giao diện")
        return list(ET.fromstring(xml[:xml.index("</hierarchy>") + len("</hierarchy>")]).iter("node"))

    def one(nodes, attr, value):
        found = [n for n in nodes if n.get(attr) == value]
        require(len(found) == 1, f"Cần đúng một phần tử {value}, thấy {len(found)}")
        return found[0]

    def gesture(*args):
        shell("input", *args)
        time.sleep(1.2)

    def widget(nodes):
        return one(nodes, "resource-id", PACKAGE + ":id/widget_image")

    def drag(nodes, edge, dx, dy):
        x, y = center(one(nodes, "resource-id", LAUNCHER + ":id/widget_resize_" + edge + "_handle"))
        gesture("swipe", x, y, x + dx, y + dy, 740)
        return snapshot()

    nodes = snapshot()
    if not any(n.get("resource-id") == PACKAGE + ":id/widget_image" for n in nodes):
        gesture("swipe", 500, 920, 500, 920, 850)
        gesture("tap", *center(one(snapshot(), "text", "Widgets")))
        gesture("tap", *center(one(snapshot(), "text", "Search")))
        gesture("text", "Locket")
        gesture("keyevent", "BACK")
        entries = [n for n in snapshot() if n.get("text") == "Locket" and bounds(n)[1] > 500]
        require(entries, "Không tìm thấy bộ chọn Locket")
        gesture("tap", *center(entries[0]))
        previews = [n for n in snapshot() if n.get("content-desc", "").startswith("Locket widget, 2 wide by 2 high")]
        require(len(previews) == 1, "Không tìm thấy widget 2 × 2")
        gesture("tap", *center(previews[0]))
        gesture("tap", *center(one(snapshot(), "content-desc", "Add Locket widget")))
        time.sleep(2)
        nodes = snapshot()
    initial = dimensions(widget(nodes))
    require(initial == [452, 588], "Cần bắt đầu từ lưới 2 × 2 của Pixel 6")
    x, y = center(widget(nodes))
    gesture("swipe", x, y, x, y, 850)
    nodes = drag(snapshot(), "right", -247, 0)
    narrow = dimensions(widget(nodes))
    nodes = drag(nodes, "bottom", 0, -315)
    small = dimensions(widget(nodes))
    require(narrow == ([205, 588] if patched else initial), "Kéo ngang ngoài dự kiến")
    require(small == ([205, 273] if patched else initial), "Kéo dọc ngoài dự kiến")
    x, y = center(widget(nodes))
    gesture("tap", 798, 882)
    gesture("tap", x, y)
    time.sleep(3)
    foreground = active()
    require(foreground == (PACKAGE, ".MainActivity"), "Nhấn widget không mở Locket")
    gesture("keyevent", "HOME")
    nodes = snapshot()
    require(dimensions(widget(nodes)) == small, "Kích thước không được giữ khi quay về")
    if patched:
        gesture("swipe", x, y, x, y, 850)
        nodes = drag(snapshot(), "right", 247, 0)
        nodes = drag(nodes, "bottom", 0, 315)
        gesture("tap", 798, 882)
    restored = dimensions(widget(snapshot()))
    require(restored == initial, "Không khôi phục được kích thước ban đầu")
    return dict(mode=mode, avd=avd, build=shell("getprop", "ro.build.fingerprint"),
                installed=installed, initial=initial, horizontal=narrow, both=small,
                tap="/".join(foreground), restored=restored, status="PASS")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("adb", type=Path)
    parser.add_argument("serial")
    parser.add_argument("mode", choices=["stock", "control", "patched"])
    parser.add_argument("report", type=Path)
    args = parser.parse_args()
    report = run(args.adb, args.serial, args.mode)
    args.report.write_text(json.dumps(report, indent=2) + "\n", encoding="utf8", newline="\n")
    print(json.dumps(report))
