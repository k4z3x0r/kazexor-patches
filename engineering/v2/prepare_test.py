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


def signing_test(workspace, bundle, tested, env):
    cache = Path(env.get("GRADLE_USER_HOME", Path.home() / ".gradle")) / "caches/modules-2/files-2.1"
    jars = {
        "io.github.morpheapp/morphe-patcher/2.9.0": "e84ed02ea40c8f73ef0a50c45a0ac4b365519d32f68908352e6a628d24f8b0e8",
        "org.bouncycastle/bcprov-jdk18on/1.79": "0d81ecc3124536b539bce9aa3fe9621b7f84c9cee371b635a5b31c78b79ab1da",
        "org.jetbrains.kotlin/kotlin-stdlib/2.4.21": "bd8250210584cb659847dce9cda660f8e9906e5def7fbebcea93dc6dcb6a88a3",
    }
    classpath = []
    for coordinate, sha in jars.items():
        artifact, version = coordinate.split("/")[1:]
        hits = [p for p in (cache / coordinate).glob(f"*/{artifact}-{version}.jar")
                if hashlib.sha256(p.read_bytes()).hexdigest() == sha]
        require(len(hits) == 1, "Thiếu phụ thuộc ký đã kiểm tra " + coordinate)
        classpath.append(str(hits[0]))
    reference = workspace / "patches-list.json"
    catalog = reference.read_bytes()
    subprocess.run(["java", "-cp", os.pathsep.join(classpath), str(HERE / "BundleSigningTest.java"),
                    str(bundle), tested], cwd=workspace, env=env, check=True, timeout=480)
    require(reference.read_bytes() == catalog, "Danh mục đổi sau ký")
    print("PASS: signed catalog unchanged")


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
    data = subprocess.check_output(["git", "archive", "--format=zip", revision], cwd=HERE.parents[1])
    with zipfile.ZipFile(io.BytesIO(data)) as archive:
        for entry in archive.infolist():
            require((workspace / entry.filename).resolve().is_relative_to(workspace.resolve()), entry.filename)
            if entry.is_dir():
                continue
            target = workspace / entry.filename
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(archive.read(entry))
    # Giữ kiểm tra phạm vi bản sửa lịch sử, chạy chính mã lấy từ cây ứng viên.
    plugin.write_bytes((workspace / name).read_bytes())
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
    reference = workspace / "verified-unsigned.tmp"
    reference.write_bytes(bundle.read_bytes())
    signing_test(workspace, bundle, tested, env)
    import sys
    subprocess.run([sys.executable, "scripts/verify_signed.py", str(bundle), str(reference)],
                   cwd=workspace, env=env, check=True, timeout=60)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--index", action="store_true", help="Dùng cây đã đưa vào chỉ mục Git ở máy phát triển")
    args = parser.parse_args()
    snapshot = git("write-tree").decode().strip() if args.index else "HEAD"
    with tempfile.TemporaryDirectory(prefix="kazexor-prepare-") as tmp:
        exercise(Path(tmp), snapshot)
