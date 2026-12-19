"""Đối chiếu thông tin sau công bố với thẻ và tài sản, không tải hoặc chạy mã trong MPP."""
import argparse
import hashlib
import json
import re
import subprocess
from pathlib import Path

from verify_history import HEADS, git, require, rows

REPO = "k4z3x0r/kazexor-patches"
BASE = "https://github.com/" + REPO
PUBLISHED = {"main": "ef22f7080dc7b5d7fc989199d8fb94431e6ad3de",
             "dev": "edf1cfd549dc16ba209ba60e3d339ffe5399b456"}


def snapshot(commit):
    require(re.fullmatch("[a-f0-9]{40}", commit), "Cần SHA đủ 40 ký tự")
    def read(path):
        return git("show", commit + ":" + path)
    catalog = read("patches-list.json")
    return dict(manifest=json.loads(read("patches-bundle.json")),
                state=json.loads(read("engineering/RELEASE_STATE.json")),
                gradle=re.findall(r"^version[ \t]*=[ \t]*(\S+)[ \t]*$",
                                  read("gradle.properties").decode(), re.M),
                catalog=catalog)


def compare(branch, expected, snapshot, release, tag_commit, tagged, sha):
    require(branch in ("dev", "main") and re.fullmatch(r"v\d+\.\d+\.\d+(-dev\.\d+)?", expected)
            and ("-dev." in expected) == (branch == "dev"), "Sai kênh hoặc thẻ")
    version = expected[1:]
    name = "patches-" + version + ".mpp"
    url = BASE + "/releases/download/" + expected + "/" + name
    manifest, state = snapshot["manifest"], snapshot["state"]
    catalog = json.loads(snapshot["catalog"])
    field = "latest_dev_release" if branch == "dev" else "latest_stable_release"
    record = state[field]
    bundles = [a for a in release["assets"] if a["name"].endswith(".mpp")]
    require(len(bundles) == 1, "Cần đúng một MPP")
    asset, = bundles
    differences = []
    def check(condition, key):
        if not condition:
            differences.append(key)
    check(release["tag_name"] == expected and release["draft"] is False and
          release["prerelease"] is (branch == "dev") and release["html_url"] == BASE + "/releases/tag/" + expected
          and bool(release["published_at"]), "publication")
    check(manifest["version"] == version and manifest["download_url"] == url and
          bool(manifest["description"].strip()), "pointer")
    check(snapshot["gradle"] == [version], "gradle")
    check(snapshot["catalog"] == tagged and catalog["version"] == version and
          type(catalog["patches"]) is list and bool(catalog["patches"]), "catalog")
    check(asset["name"] == name and asset["browser_download_url"] == url and
          re.fullmatch("[a-f0-9]{64}", sha) and asset["digest"] == "sha256:" + sha and
          type(asset["size"]) is int and asset["size"] > 0, "asset")
    check(state["repository"] == BASE and record["tag"] == record["version"] == expected and
          record["commit_sha"] == tag_commit and record["published_utc"] == release["published_at"] and
          record["url"] == release["html_url"] and record["asset_name"] == name and
          record["asset_size_bytes"] == asset["size"] and record["asset_sha256"] == sha and
          record["status"] == ("PUBLISHED_PRERELEASE" if branch == "dev" else "PUBLISHED_STABLE"), "state")
    return differences


def remote(tag):
    return json.loads(subprocess.check_output(["gh", "api", "repos/" + REPO + "/releases/tags/" + tag]))


def live(branch, commit, tag, artifact):
    require(re.fullmatch(r"v\d+\.\d+\.\d+(-dev\.\d+)?", tag), "Sai thẻ")
    tag_commit = git("rev-parse", "--verify", "refs/tags/" + tag + "^{commit}").decode().strip()
    require(git("merge-base", tag_commit, commit).decode().strip() == tag_commit, "Sai lịch sử")
    release = remote(tag)
    with artifact.open("rb") as content:
        sha = hashlib.file_digest(content, "sha256").hexdigest()
    require(any(a["size"] == artifact.stat().st_size and a["name"] == artifact.name and
                a["digest"] == "sha256:" + sha for a in release["assets"]), "Sai tệp tải")
    result = compare(branch, tag, snapshot(commit), release, tag_commit,
                     git("show", tag_commit + ":patches-list.json"), sha)
    require(not result, "Sai thông tin sau công bố " + ", ".join(result))
    print("PASS", branch, commit, tag, tag_commit, sha)


def regression():
    tags = {r["tag"]: r for r in rows("tags.jsonl")}
    assets = {r["tag"]: r for r in rows("assets.jsonl")}
    for branch, commit in PUBLISHED.items():
        tag = "v1.159.0" if branch == "main" else "v1.159.0-dev.2"
        row, entry = tags[tag], assets[tag]
        raw = row["release"]
        release = dict(tag_name=tag, html_url=raw["url"], published_at=raw["published"],
                       assets=raw["assets"], draft=False, prerelease=branch == "dev")
        tagged = git("show", row["commit"] + ":patches-list.json")
        sha = entry["sha256"]
        original = snapshot(commit)
        def issues(data, info=release, checksum=sha):
            return compare(branch, tag, data, info, row["commit"], tagged, checksum)
        require(issues(original) == [], tag)
        require(issues(snapshot(HEADS[branch])) ==
                (["pointer", "gradle", "catalog", "state"] if branch == "main" else ["catalog"]), branch)
        require(issues(original, dict(release, draft=True)) == ["publication"], tag)
        require(issues(original, dict(release, prerelease=branch != "dev")) == ["publication"], tag)
        require(issues(original, checksum="0" * 64) == ["asset", "state"], tag)
        require(issues(dict(original, catalog=tagged + b"\n")) == ["catalog"], tag)
        require(issues(dict(original, manifest=dict(original["manifest"], download_url=BASE))) == ["pointer"], tag)
        print("PASS", branch, "đối chứng, sai nhánh lưu trữ và năm thay đổi đơn lẻ")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--live", nargs=4, metavar=("BRANCH", "COMMIT", "TAG", "MPP"))
    args = parser.parse_args()
    if args.live:
        branch, commit, tag, path = args.live
        require(re.fullmatch("[a-f0-9]{40}", commit), "Cần SHA đủ 40 ký tự")
        live(branch, commit, tag, Path(path))
    else:
        regression()
