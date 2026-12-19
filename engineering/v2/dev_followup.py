"""Đối chiếu lần phát hành 1.x sau khi chốt bộ 378 thẻ ban đầu."""
from collections import Counter
import json
from pathlib import Path
import sys

from binary_mit import reference, scan
from car_notices import inspect_asset, source_index
from release_pointer import compare, snapshot
from verify_history import digest, git, require, rows

TAG = "v1.159.1-dev.1"
REV = "00b34dad3c37d0a324b696e29cb7e8a52a77df35"
DEV = "e6ee46b93dd1d59f5fd5e9f0d700245f4ae3b9cb"
SHA = "84e820d2275b782bcb09aeb846551123d0ac65faf75a89dc71af10e52bb3a819"


def verify(folder=None):
    require(TAG not in {r["tag"] for r in rows("tags.jsonl")}, "Trùng đợt thống kê")
    require(git("rev-parse", "refs/tags/" + TAG + "^{commit}").decode().strip() == REV, TAG)
    data = snapshot(DEV)
    record = data["state"]["latest_dev_release"]
    asset = dict(name="patches-1.159.1-dev.1.mpp", size=9366343, digest="sha256:" + SHA,
                 browser_download_url=data["manifest"]["download_url"])
    release = dict(tag_name=TAG, draft=False, prerelease=True, published_at="2026-12-19T17:28:01Z",
                   html_url=record["url"], assets=[asset])
    tagged = git("show", REV + ":patches-list.json")
    require(not compare("dev", TAG, data, release, REV, tagged, SHA), "Sai hồ sơ phát hành")
    patches = json.loads(tagged)["patches"]
    packages = Counter(p["packageName"] for item in patches for p in item["compatiblePackages"])
    require(len(patches) == 115 and packages == {"com.locket.Locket": 50, "com.zing.zalo": 65}, TAG)
    require(source_index([dict(tag=TAG, commit=REV)])[TAG] is None, "Đường dẫn AndroidX")
    if folder is not None:
        asset.update(tag=TAG, sha256=SHA, entries=1059, notices=[], extensions={
            "extensions/locket.mpe": "e6b6c0dabeddfbcf73f603543dd86cb87224eae2abf396d4efe5a287a40c0e0e",
            "extensions/zalo.mpe": "971c9e4bc35c9441664763b4eb4bba73586bc3ae07b48c87a0aac4d2230c8152"})
        require(inspect_asset(asset, folder) is None, "Thông báo AndroidX")
        raw = (folder / asset["name"]).read_bytes()
        require(digest(raw) == SHA and scan(asset, raw, reference()) ==
                (TAG, SHA, 1059, 2, 16526927, "-", "-", "-", "-", "-"), "Sai dữ liệu MPP")
    print("PASS", TAG, "Git + MPP" if folder else "Git")


if __name__ == "__main__":
    require(len(sys.argv) <= 2, "Chỉ nhận một thư mục")
    verify(Path(sys.argv[1]) if len(sys.argv) == 2 else None)
