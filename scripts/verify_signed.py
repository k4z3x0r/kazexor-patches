"""Đối chiếu chữ ký công khai và từng thành phần MPP trước công bố."""
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys
import zipfile


def require(ok, message):
    if not ok:
        raise ValueError(message)


def verify(bundle, reference):
    env = os.environ.copy()
    env.pop("MORPHE_SIGNING_KEY", None)
    expected = json.loads(Path("engineering/validation.json").read_bytes())["bundle"]
    require(hashlib.sha256(reference.read_bytes()).hexdigest() == expected, "Sai gói đối chứng")
    with zipfile.ZipFile(reference) as before, zipfile.ZipFile(bundle) as after:
        names = set(before.namelist())
        require(len(names) == len(before.namelist()) == len(after.namelist()) and
                names == set(after.namelist()), "Mục gói sau ký thay đổi")
        for name in names:
            require(before.read(name) == after.read(name), "Nội dung sau ký thay đổi " + name)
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
    subprocess.run(["java", "-cp", os.pathsep.join(classpath), "scripts/VerifySigned.java",
                    str(bundle)], env=env, timeout=45, check=True)
    print("PASS: signed payload and public identity")


if __name__ == "__main__":
    verify(Path(sys.argv[1]), Path(sys.argv[2]))
