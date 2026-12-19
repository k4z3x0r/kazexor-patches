"""So các phiên bản nguồn Zalo với mốc nhập, không tải hay chạy dự án lịch sử."""
import csv
import hashlib
import io
from pathlib import Path
import subprocess
import tempfile
from collections import Counter

from compare_sources import significant
from glass_classes import ROOT, inputs, require

HERE = Path(__file__).resolve().parent
REPORT = HERE.parent / "glass-bodies.tsv"
ORIGINAL = "0ddfa4201cfbf4e9a3bbaa48fc1bbe0068350655"


def audit():
    counts = Counter((blob, scope) for _, scope, blob in inputs())
    blobs = [ORIGINAL] + sorted({b for b, _ in counts} - {ORIGINAL})
    sources = {b: subprocess.check_output(["git", "cat-file", "blob", b], cwd=ROOT) for b in blobs}
    original = significant(sources[ORIGINAL])
    imported = {}
    for line in sources[ORIGINAL].decode("utf-8-sig").splitlines():
        value = line.strip()
        imported[hashlib.sha256(value.encode()).digest()] = value
    require(len(original) == 150 and sum(counts.values()) == 374, "Sai phạm vi đối chiếu")
    with tempfile.TemporaryDirectory() as tmp:
        paths = []
        for i, blob in enumerate(blobs):
            p = Path(tmp) / f"input{i}.txt"
            p.write_text(sources[blob].decode("utf-8-sig"), encoding="utf8", newline="\n")
            paths.append(p)
        rows = subprocess.check_output(["java", "-Dfile.encoding=UTF-8", HERE / "GlassBodyAudit.java",
                                        *paths], timeout=90, cwd=ROOT).decode().splitlines()
    metrics = dict(zip(blobs, rows, strict=True))
    output = io.StringIO()
    writer = csv.writer(output, delimiter="\t", lineterminator="\n")
    writer.writerow(["blob", "scope", "releases", "sharedLines", "publicOrProtected", "sharedSetSha256", "nonemptyBodies",
                     "uniqueBodies", "sameOneStatement", "sameMultipleStatements", "soleOriginalCurrentCount"])
    for (blob, scope), n in sorted(counts.items()):
        shared = original & significant(sources[blob])
        declarations = sum(imported[h].startswith(("public ", "protected ")) for h in shared)
        fields = metrics[blob].split("\t")
        require(len(fields) == 5 and all(v.isdecimal() for v in fields[:4]), "Sai số liệu thân phương thức")
        if scope in {"MIT_REVIEW", "FOLLOWUP"}:
            require(len(shared) == 29 and declarations == 23 and fields[2:] == ["0", "1", "onLayout/onLayout/2"], blob)
        writer.writerow([blob, scope, n, len(shared), declarations, hashlib.sha256(b"".join(sorted(shared))).hexdigest(), *fields])
    return output.getvalue().encode()


if __name__ == "__main__":
    require(REPORT.read_bytes().replace(b"\r\n", b"\n") == audit(), "Khác sổ thân phương thức")
    print("PASS", REPORT.name)
