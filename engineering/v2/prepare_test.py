"""Thử bước prepare của semantic-release bằng cây v2 tách riêng và remote Git cục bộ."""
import argparse
import hashlib
import io
import json
import os
import subprocess
import tempfile
import zipfile
from pathlib import Path

from verify_history import HEADS, HERE, git, require


def environment():
    allowed = {"PATH", "HOME", "USERPROFILE", "SYSTEMROOT", "WINDIR", "COMSPEC", "PATHEXT",
               "TEMP", "TMP", "TMPDIR", "APPDATA", "LOCALAPPDATA", "PROGRAMFILES", "JAVA_HOME",
               "ANDROID_HOME", "ANDROID_SDK_ROOT", "GRADLE_USER_HOME", "LANG", "LC_ALL", "HOMEDRIVE", "HOMEPATH"}
    env = {k: v for k, v in os.environ.items() if k.upper() in allowed}
    if os.name == "nt":
        shell_dir = Path(os.environ["ProgramFiles"]) / "Git/bin"
        require((shell_dir / "sh.exe").is_file(), "Cần Git for Windows để chạy gradlew")
        env["PATH"] = str(shell_dir) + os.pathsep + os.environ["PATH"]
    env.update(GIT_ALLOW_PROTOCOL="file", GIT_TERMINAL_PROMPT="0", GIT_CONFIG_GLOBAL=os.devnull,
               GIT_CONFIG_NOSYSTEM="1", JAVA_TOOL_OPTIONS="-Duser.timezone=UTC", PYTHONUTF8="1",
               GIT_AUTHOR_NAME="Test", GIT_COMMITTER_NAME="Test", GIT_AUTHOR_EMAIL="test@example.invalid",
               GIT_COMMITTER_EMAIL="test@example.invalid")
    return env


def exercise(folder, revision):
    env = environment()
    workspace = folder / "project"
    remote = folder / "local.git"
    workspace.mkdir()
    name = "scripts/release-bundle.mjs"
    plugin = folder / name
    plugin.parent.mkdir()
    original = git("show", HEADS["dev"] + ":" + name)
    require(git("rev-parse", HEADS["dev"] + ":" + name).decode().strip() ==
            "22608c6ebdc62d1e77e2cc2d269ced5c22d8de2b", "Sai bản gốc của phần bổ trợ")
    plugin.write_bytes(original)
    patch = (HERE / "prepare-v2.patch").read_bytes().replace(b"\r\n", b"\n")
    subprocess.run(["git", "apply", "--whitespace=error", "-"], cwd=folder, env=env, input=patch, check=True)
    changed = plugin.read_bytes()
    require(original.partition(b"export function prepare(")[0] == changed.partition(b"export function prepare(")[0]
            and original.partition(b"export function publish(")[2] == changed.partition(b"export function publish(")[2],
            "Bản sửa vượt phạm vi chuẩn bị")
    (folder / "test_prepare.mjs").write_bytes((HERE / "test_prepare.mjs").read_bytes())
    data = subprocess.check_output(["git", "archive", "--format=zip", revision + ":v2"], cwd=HERE.parents[1])
    with zipfile.ZipFile(io.BytesIO(data)) as archive:
        for entry in archive.infolist():
            require((workspace / entry.filename).resolve().is_relative_to(workspace.resolve()), entry.filename)
            if entry.is_dir():
                continue
            target = workspace / entry.filename
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(archive.read(entry))
    wrapper = workspace / "gradle/wrapper/gradle-wrapper.jar"
    require(hashlib.sha256(wrapper.read_bytes()).hexdigest() ==
            "621008afc4f5d59357fcf06ffa644dd5aade5e091bdc363742710445f73cdaf8", "Sai trình bao Gradle")
    (workspace / "gradlew").chmod(0o755)
    catalog = json.loads((workspace / "patches-list.json").read_bytes())
    branch = "dev" if "-dev." in catalog["version"] else "main"

    def local_git(*args):
        subprocess.run(["git", *args], cwd=workspace, env=env, check=True)

    local_git("init", "-q", "-b", branch, "--bare", str(remote))
    local_git("init", "-q", "-b", branch)
    local_git("remote", "add", "origin", str(remote))
    local_git("add", ".")
    local_git("commit", "-q", "-m", "Local candidate")
    local_git("push", "-q", "origin", branch)
    subprocess.run(["node", "test_prepare.mjs"], cwd=folder, env=env, check=True, timeout=720)
    bundle = workspace / f"patches/build/libs/patches-{catalog['version']}.mpp"
    tested = json.loads((workspace / "engineering/validation.json").read_bytes())["bundle"]
    require(hashlib.sha256(bundle.read_bytes()).hexdigest() == tested, "Gói chưa thử")
    print("PASS: prepared MPP", tested)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--index", action="store_true", help="Dùng cây đã đưa vào chỉ mục Git ở máy phát triển")
    args = parser.parse_args()
    snapshot = git("write-tree").decode().strip() if args.index else "HEAD"
    with tempfile.TemporaryDirectory(prefix="kazexor-prepare-") as tmp:
        exercise(Path(tmp), snapshot)
