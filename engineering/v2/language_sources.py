"""Đối chiếu dữ liệu ngôn ngữ 1.x với thư mục kiểm toán và các cây Git, chỉ ghi số liệu."""
import argparse
import csv
import io
import json
import subprocess
from pathlib import Path

from verify_history import HEADS, HERE, HISTORY, digest, git, require, rows

CLDR = "7d2b9cb11cec08f4d333ad73209deb3df0711c3b"
SIL = "https://iso639-3.sil.org/sites/iso639-3/files/downloads/iso-639-3.tab"
IANA = "https://www.iana.org/assignments/language-subtag-registry/language-subtag-registry"
DATA = "docs/l10n/cache/iso_639_3.txt"
REGISTRY = "docs/l10n/global-language-registry.json"
SUMMARY = HISTORY / "language-sources.json"
PATHS = {
    "cldr_available_locales": "cldr-core/availableLocales.json",
    "cldr_likely_subtags": "cldr-core/supplemental/likelySubtags.json",
    "cldr_parent_locales": "cldr-core/supplemental/parentLocales.json",
    "cldr_script_metadata": "cldr-core/scriptMetadata.json",
    **{f"cldr_{lang}_{key}": f"cldr-localenames-full/main/{lang}/{key}.json"
       for lang in ("vi", "en") for key in ("languages", "territories", "scripts")
       if (lang, key) != ("vi", "scripts")},
}


def sources(folder=None):
    refs = {}
    for key, location in sorted({**PATHS, "iana_subtag_registry": IANA, "iso_639_3": SIL}.items()):
        suffix = ".json" if key in PATHS else ".txt"
        path = "docs/l10n/cache/" + key + suffix
        binary = git("show", HEADS["dev"] + ":" + path)
        require(binary == git("show", HEADS["main"] + ":" + path), path)
        original = location.replace("/", "_") if key in PATHS else "iana.txt" if location == IANA else "iso.txt"
        if folder:
            require(binary == (folder / original).read_bytes(), original)
        row = dict(sha256=digest(binary), sourceBlob=git("rev-parse", HEADS["dev"] + ":" + path).decode().strip())
        if key in PATHS:
            row.update(source="https://github.com/unicode-org/cldr-json/blob/" + CLDR + "/cldr-json/" + location,
                       sourceCommit=CLDR, license="Unicode-3.0", classification="VERBATIM_UPSTREAM")
        elif location == IANA:
            require(binary.startswith(b"File-Date: 2026-11-30"), path)
            row.update(source=IANA, license="CC0-1.0", classification="VERBATIM_UPSTREAM")
        else:
            require(digest(binary) == "07ce5fed94472312bdd1a4bd7f297c83e7cd4ac4ff335dfbed0824a270f482ed", path)
            row.update(source=SIL, license="LicenseRef-SIL-ISO-639-3", classification="LICENSE_CONFLICT")
        refs[path] = row
    license_data = (HISTORY / "Unicode-3.0.txt").read_bytes().replace(b"\r\n", b"\n")
    require(digest(license_data) == "220ba0e1c43b99530d2d5bdb892a99dca0989414f51ab695ecd90163eaa1ec3b" and
            (not folder or license_data == (folder / "LICENSE").read_bytes()), "Unicode-3.0")
    return refs


def review(folder=None):
    refs = sources(folder)
    codes = {r["Id"] for r in csv.DictReader(io.StringIO(git("show", HEADS["dev"] + ":" + DATA).decode()),
                                           delimiter="\t")}
    require(len(codes) == 7928, "ISO 639-3")
    tags = rows("tags.jsonl")
    queries = [row["commit"] + ":" + path for row in tags for path in (DATA, REGISTRY)]
    results = subprocess.check_output(["git", "cat-file", "--batch-check=%(objectname)"], cwd=HERE,
                                      input=("\n".join(queries) + "\n").encode()).decode().splitlines()
    require(len(results) == len(queries), "Thiếu kết quả theo thẻ")
    versions = {}
    affected = []
    for index, row in enumerate(tags):
        raw, derived = results[2 * index:2 * index + 2]
        if raw.endswith(" missing") and derived.endswith(" missing"):
            continue
        require(raw == refs[DATA]["sourceBlob"] and len(derived) == 40, row["tag"])
        if derived not in versions:
            value = git("cat-file", "blob", derived)
            document = json.loads(value)
            found = {item["iso639_3"] for item in document["languages"]}
            versions[derived] = dict(sha256=digest(value), matched=len(found & codes),
                                     rows=len(document["languages"]))
        affected.append(dict(tag=row["tag"], commit=row["commit"], releaseId=row["release"]["id"]
                             if row["release"] else None, registry=derived))
    require(len(affected) == 292 and sum(bool(a["releaseId"]) for a in affected) == 289, "Phạm vi thẻ")
    return dict(observed="2026-12-19", sources=refs, registries=versions, tags=affected)


def check_current(root):
    require(not (root / DATA).exists(), "Bảng mã SIL đã trở lại")
    if (root / REGISTRY).exists():
        summary = json.loads((root / REGISTRY).read_bytes())
        other = json.loads((root / "docs/l10n/unsupported-locales.json").read_bytes())
        require(summary["scope"] == "aggregate-only" and summary["source"] == SIL and
                "languages" not in summary and "blockedOrUnsupportedLanguages" not in other and
                sum(summary["statusCounts"].values()) == summary["totalLanguages"] == 8278 and
                other["blockedOrUnsupportedLanguageCount"] == 1054, "Tệp thống kê không hợp lệ")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--sources", type=Path)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    result = review(args.sources)
    if args.output:
        require(args.sources is not None, "Cần tệp tải từ nguồn khi tạo hồ sơ")
        with args.output.open("x", encoding="utf8", newline="\n") as stream:
            stream.write(json.dumps(result, indent=2) + "\n")
    else:
        require(result == json.loads(SUMMARY.read_bytes()), "Sai hồ sơ ngôn ngữ")
    check_current(HERE.parents[1])
    check_current(HERE.parents[1] / "v2")
    print(len(result["sources"]), len(result["tags"]), len(result["registries"]))
