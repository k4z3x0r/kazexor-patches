# Source: https://github.com/MorpheApp/morphe-patches-template/blob/14c57f5ed8013ca20bc8e39b0b5fd558a859331e/.github/scripts/generate_patches_readme.py
# Modified by https://github.com/k4z3x0r/kazexor-patches
# 2026-12-19 · Giới hạn theo hồ sơ APK và ghi rõ kết quả thử, không tạo liên kết tải trước khi công bố.
"""Tạo chỉ mục README và tài liệu từng bản vá từ danh mục Morphe sau khi dựng."""
import argparse
import json
import re
from html import escape
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
START = "<!-- PATCHES_START -->"
END = "<!-- PATCHES_END -->"


def anchor(name):
    """Convert a heading to a GitHub-compatible anchor slug (github-slugger rules).

    All characters except word characters, hyphens and spaces (dots, parens,
    slashes, etc.) are removed, then each space becomes a hyphen, so
    `## 1.1.1.1 (com.foo.bar)` anchors as `#1111-comfoobar`. Like GitHub, runs of
    hyphens are kept and nothing is trimmed: `## Foo - Bar` anchors as `#foo---bar`.
    """
    slug = re.sub(r"[^\w\- ]", "", name.lower())
    return slug.replace(" ", "-")


def app_anchor(app_name, package_name):
    """Unique anchor for an app section heading: `## Name (package)`, or `## Name`
    for the universal patches, which have no package."""
    return anchor(f"{app_name} ({package_name})" if package_name else app_name)


def clean_description(text):
    """Collapse all whitespace in a description into single spaces."""
    return re.sub(r"\s+", " ", (text or "")).strip()


def markdown_cell(text):
    """Escape HTML and markdown table syntax for use inside a table cell."""
    text = escape(text, quote=False)
    return text.replace("|", "\\|").replace("\n", "<br>")


def load(path):
    return json.loads((ROOT / path).read_bytes())


def catalog_entries():
    catalog = load("patches-list.json")
    baseline = load("docs/compatibility/stock.json")
    runtime = load("engineering/runtime.json")
    comparison = load("engineering/apk-comparison.json")
    by_pkg = {}
    for patch in catalog["patches"]:
        package, = patch["compatiblePackages"]
        target, = package["targets"]
        name = package["packageName"]
        key, = [k for k, spec in baseline.items() if spec["name"] == name]
        spec = baseline[key]
        if (name in by_pkg or patch["name"] != spec["patch"] or patch["default"] is not False or
                patch["options"] or package["formFactor"] != "MOBILE" or not target["isExperimental"] or
                target["version"] != spec["versionName"] or target["minSdk"] != spec["minSdk"] or
                target["versionCodes"] != {"ARM64_V8A": spec["versionCode"]} or
                package["signatures"] != [spec["signer"]]):
            raise ValueError(f"Phạm vi chưa được duyệt cho {name}")
        by_pkg[name] = (key, patch, package, target, runtime[key], comparison[key])
    if set(by_pkg) != {spec["name"] for spec in baseline.values()} or len(by_pkg) != len(baseline):
        raise ValueError("Thiếu ứng dụng hoặc trùng hồ sơ APK")
    return catalog["version"], sorted(by_pkg.values(), key=lambda entry: entry[2]["name"].lower())


def render():
    version, entries = catalog_entries()
    title = f"**{version}** · **{len(entries)} bản vá** cho **{len(entries)} ứng dụng**"
    index = [
        title + " · [Chi tiết và giới hạn](PATCHES.md)",
        "",
        "| Ứng dụng | Phiên bản thử | Khởi động | Nghiệm thu tính năng |",
        "|---|---|---|---|",
    ]
    details = [
        "# Danh mục bản thử",
        "",
        title + " · [Danh mục Morphe](patches-list.json) · [Trang chính](README.md)",
        "",
        "Các bản vá tĩnh mặc định bỏ chọn. Dựng lại từ [APK gốc](docs/compatibility/stock.json) "
        "và bỏ chọn bản vá để hoàn tác. Không cài đè ứng dụng đang chứa dữ liệu.",
    ]
    for key, patch, package, target, run, comparison in entries:
        app = package["name"]
        code = target["versionCodes"]["ARM64_V8A"]
        package_name = package["packageName"]
        link = f"[**{markdown_cell(app)}**](PATCHES.md#{app_anchor(app, package_name)})"
        index.append(f"| {link} | {target['version']} | `{run['launch']}` | `{run['feature']}` |")
        details.extend([
            "",
            f"## {app} ({package_name})",
            "",
            f"{target['version']} · mã {code} · API {target['minSdk']} trở lên · arm64-v8a",
            "",
            f"**{markdown_cell(patch['name'])}**",
            "",
            markdown_cell(clean_description(patch['description'])),
            "",
            f"Khởi động `{run['launch']}` · Nghiệm thu tính năng `{run['feature']}`",
            "",
        ])
        if key == "zalo":
            details.append("Bỏ khai báo hội thoại trong bảng chia sẻ Android. "
                           "Gợi ý cũ có thể còn trong bộ nhớ đệm hoặc dịch vụ chọn người nhận.")
            if run["launch"] == "FAIL":
                details.append("Bản ký thử [tự thoát khi khởi động](engineering/09-zalo-case.md).")
            details.append("Cần thư mục phân biệt chữ hoa và chữ thường cho Morphe và tệp tạm của Java.")
        elif key == "locket":
            details.append("Ngưỡng kéo giảm từ 110 xuống 48 dp trên cả hai chiều. "
                           "Kích thước ban đầu vẫn là 2 × 2 ô. "
                           "[Pixel Launcher](engineering/02-widget-launcher.md) cho phép thu xuống 1 × 1 ô.")
            if run.get("authentication") == "FAIL":
                if run["feature"] != "BLOCKED":
                    raise ValueError("Locket authentication failed but acceptance is not blocked")
                details.append("[Dịch vụ từ chối đăng nhập trên bản ký thử](engineering/43-locket-auth.md). "
                               "Chưa nghiệm thu đồng bộ ảnh và thông báo.")
            elif run["feature"] == "MANUAL_TEST_REQUIRED":
                details.append("Chưa xác minh ảnh, đồng bộ và cắt xén sau đăng nhập.")
        else:
            raise ValueError(f"Thiếu ghi chú nghiệm thu cho {key}")
        if not comparison["tableUnchanged"]:
            details.append(f"[Đối chứng APK](engineering/05-apk-comparison.md) ghi nhận "
                           f"{comparison['renamedResources']} tên tài nguyên thay đổi ngoài XML dự kiến.")
    details.extend(["", "[Tiêu chí nghiệm thu](engineering/01-requirements.md) · "
                    "[Kết quả kiểm thử](docs/REBUILD_REPORT.md)"])
    readme = (ROOT / "README.md").read_text(encoding="utf8")
    if readme.count(START) != 1 or readme.count(END) != 1 or readme.index(START) >= readme.index(END):
        raise ValueError("Cần đúng một cặp mốc danh mục trong README")
    updated = readme.partition(START)[0] + START + "\n" + "\n".join(index) + "\n" + END + readme.partition(END)[2]
    return {"README.md": updated, "PATCHES.md": "\n".join(details) + "\n"}


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("repository", nargs="?", default="k4z3x0r/kazexor-patches")
    parser.add_argument("branch", nargs="?", default="rebuild/v2")
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    if not re.fullmatch(r"[^/\s]+/[^/\s]+", args.repository) or not args.branch.strip():
        parser.error("Thiếu tên kho hoặc nhánh")
    outputs = render()
    for name, text in outputs.items():
        path = ROOT / name
        if args.check:
            if not path.is_file() or path.read_text(encoding="utf8") != text:
                raise SystemExit(f"Danh mục không đồng bộ trong {name}")
        else:
            path.write_text(text, encoding="utf8", newline="\n")


if __name__ == "__main__":
    main()
