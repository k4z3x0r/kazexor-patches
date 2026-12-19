"""Kiểm tra tệp MPP qua HTTPS, không chạy mã hoặc giải nén tệp ra thư mục làm việc."""
import argparse
import hashlib
import io
import json
import re
import subprocess
import time
import zipfile
from pathlib import Path

from verify_history import HISTORY, require, rows


def inventory(row):
    tag = row["tag"]
    asset, = row["release"]["assets"]
    require(re.fullmatch(r"v[0-9]+(?:\.[0-9]+){2}(?:-dev\.[0-9]+)?", tag), tag)
    name = "patches-" + tag[1:] + ".mpp"
    url = "https://github.com/k4z3x0r/kazexor-patches/releases/download/" + tag + "/" + name
    require(asset["name"] == name and url == asset["browser_download_url"] and
            0 < asset["size"] < 100_000_000, tag)
    data = subprocess.check_output(["curl", "--disable", "--proto", "=https", "--proto-redir", "=https",
                                    "-fsSL", "--max-filesize", str(asset["size"]), "--max-time", "180",
                                    "--retry", "3", url])
    sha = hashlib.sha256(data).hexdigest()
    require(len(data) == asset["size"] and "sha256:" + sha == asset["digest"], "Sai mã băm " + tag)
    with zipfile.ZipFile(io.BytesIO(data)) as archive:
        names = archive.namelist()
        require(len(names) == len(set(names)) and sum(x.file_size for x in archive.infolist()) < 650_000_000,
                "Gói bất thường " + tag)
        require(archive.testzip() is None, "CRC " + tag)
        manifest = archive.read("META-INF/MANIFEST.MF").decode("utf8")
        versions = [s.removeprefix("Version: ") for s in manifest.splitlines() if s.startswith("Version: ")]
        extensions = {}
        for entry in names:
            if entry.endswith(".mpe"):
                with archive.open(entry) as stream:
                    extensions[entry] = hashlib.file_digest(stream, "sha256").hexdigest()
        notices = [n for n in names if re.search(r"(^|/)(LICENSE|NOTICE|COPYING)([.-]|$)", n, re.I)]
        return dict(tag=tag, commit=row["commit"], name=name, sha256=sha, size=len(data),
                    manifestVersions=versions, extensions=extensions, notices=notices, sha256AndCrc="PASS")


def verify(report, published):
    index = {x["tag"]: x for x in published}
    require(len(report) == len(index) and {r["tag"] for r in report} == set(index), "Thiếu hoặc trùng bản phát hành")
    for r in report:
        row = index[r["tag"]]
        asset, = row["release"]["assets"]
        require(r["commit"] == row["commit"] and r["name"] == asset["name"] and
                r["sha256AndCrc"] == "PASS" and "sha256:" + r["sha256"] == asset["digest"] and
                r["size"] == asset["size"], "Sai tham chiếu " + r["tag"])
        require(all(n.endswith(".mpe") and re.fullmatch("[0-9a-f]{64}", h)
                    for n, h in r["extensions"].items()), "Sai bằng chứng MPE")
        require(r["manifestVersions"] == [r["tag"][1:]], "Sai phiên bản " + r["tag"])
    canonical = "".join(json.dumps(r, separators=(",", ":")) + "\n" for r in report)
    require(hashlib.sha256(canonical.encode()).hexdigest() ==
            "34c195b95f3668e376a46bbcfc78acc8332fa64fe64f8e1be3b0894b602c6fac",
            "Dữ liệu thành phần lịch sử đã thay đổi")
    print("MPP", len(report), "MPE", sum(len(r["extensions"]) for r in report),
          "bytes", sum(r["size"] for r in report))
    print("Mã băm MPE phân biệt", len({h for r in report for h in r["extensions"].values()}))
    print("Có tên tệp thông báo", sum(bool(r["notices"]) for r in report))


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--download-to", type=Path, help="Lưu kết quả riêng theo thẻ, không lưu tệp nhị phân")
    args = parser.parse_args()
    releases = [x for x in rows("tags.jsonl") if x["release"]]
    if args.download_to:
        args.download_to.mkdir(exist_ok=True)
        report = []
        for number, row in enumerate(releases, 1):
            require(re.fullmatch(r"v[0-9a-z.-]+", row["tag"]), "Tên thẻ không hợp lệ")
            path = args.download_to / (row["tag"] + ".json")
            if not path.exists():
                try:
                    record = inventory(row)
                except (ValueError, OSError, subprocess.CalledProcessError, zipfile.BadZipFile) as exc:
                    print("FAIL", row["tag"], str(exc)[:170], flush=True)
                    continue
                with path.open("x", encoding="utf8", newline="\n") as stream:
                    stream.write(json.dumps(record, separators=(",", ":")) + "\n")
                time.sleep(0.3)
            report.append(json.loads(path.read_bytes()))
            print(number, row["tag"], len(report[-1]["extensions"]), flush=True)
        verify(report, releases)
    else:
        verify(rows("assets.jsonl"), releases)
