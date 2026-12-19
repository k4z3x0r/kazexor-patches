"""Kiểm tra định dạng và đối chiếu từng ô ngôn ngữ 1.x mà không chạy trình tạo cũ."""
import argparse
import ast
import base64
import gzip
import io
import json
import re
import subprocess
from pathlib import Path

from verify_history import HEADS, HERE, HISTORY, digest, git, read_tree, require

GLOBAL = "c6533cf1219cca47cddaf4f683e1b8effa239228"
PREVIOUS = "2185c2b04fae2c8a3500daabf5f7009034f93db9"
CACHES = "f3dbac094d5f71f4318a5f66ff24c14c6e0810ea"
EXPAND = "scripts/expand_global_l10n_200.py"
GENERATE = "scripts/build_all_apps_l10n.py"
MANIFEST = "shared-ui/l10n/manifest.json"
LOCALES = "shared-ui/l10n/locales/"
CACHE = "docs/l10n/app_cache/"
RESULT = HISTORY / "translation-outputs.json"


def literals(source, name):
    definitions = [n for n in ast.parse(source).body if isinstance(n, ast.AnnAssign)
                   and isinstance(n.target, ast.Name) and n.target.id == name]
    require(len(definitions) == 1, name)
    return ast.literal_eval(definitions[0].value)


def unpack(path, code, langs, caches):
    def array(name):
        raw = code.split("String[] " + name + " = new String[] {", 1)[1].split("\n    };", 1)[0]
        return json.loads("[" + raw + "]")
    keys = array("KEYS")
    packed = base64.b64decode("".join(array("PACKED_CHUNKS")), validate=True)
    require(len(set(keys)) == len(keys) and f"int KEY_COUNT = {len(keys)};" in code and
            f"int LANGUAGE_COUNT = {len(langs)};" in code and
            'String APP_ID = "' + path.split("/")[1] + '";' in code, path)
    with gzip.GzipFile(fileobj=io.BytesIO(packed)) as stream:
        raw = stream.read(20_000_001)
    require(len(raw) <= 20_000_000 and raw.endswith(b"\n"), path)
    lines = raw[:-1].decode().split("\n")
    require(len(lines) == len(langs), path)
    unchanged = missing = mismatches = claims = 0
    for lang, line in zip(langs, lines, strict=True):
        name, *vals = line.split("\t")
        require(lang == name and len(keys) == len(vals), path)
        table = caches[lang]
        for key, value in zip(keys, vals, strict=True):
            claims += bool(re.search(r"clean[\s‐‑–_-]*room", value, re.I))
            missing += key not in table
            unchanged += value == key.replace("\t", " ").replace("\n", " ")
            mismatches += value != table.get(key, key).replace("\t", " ").replace("\n", " ")
    return dict(keys=len(keys), cells=len(keys) * len(langs), equalsInput=unchanged, claimCells=claims,
                missingCache=missing, differsFromCache=mismatches, unpackedSHA256=digest(raw))


def measure():
    base, prior, cache = map(read_tree, (GLOBAL, PREVIOUS, CACHES))
    require(git("rev-parse", GLOBAL + "^").decode().strip() == PREVIOUS and
            base[EXPAND] == "974fb00f78ceea3de9acaf961d206129c7dd37e4" and
            cache[GENERATE] == "7df9afcc760dc88838e17f483582fd556840cc92", "Sai trình tạo")
    origin = git("show", GLOBAL + ":" + EXPAND)
    names = {r[0] for r in literals(origin, "NEW_DISTINCT_LANGUAGES")}
    variants = {r[0]: r[2] for r in literals(origin, "REGIONAL_VARIANTS")}
    langs = [pair[0] for pair in literals(git("show", CACHES + ":" + GENERATE), "TARGET_LANGS")]
    require(len(langs) == len(set(langs)) == 60, "Sai số ngôn ngữ ứng dụng")
    heads = {key: read_tree(commit) for key, commit in HEADS.items()}
    with subprocess.Popen(["git", "cat-file", "--batch"], cwd=HERE, stdin=subprocess.PIPE,
                          stdout=subprocess.PIPE) as reader:
        def read(oid):
            reader.stdin.write((oid + "\n").encode())
            reader.stdin.flush()
            key, kind, size = reader.stdout.readline().split()
            require(key.decode() == oid and kind == b"blob" and 0 < int(size) < 20_000_000, oid)
            data = reader.stdout.read(int(size))
            require(reader.stdout.read(1) == b"\n" and len(data) == int(size), oid)
            return data

        def same(tree, path):
            require(all(t[path] == tree[path] for t in heads.values()), path)
            return read(tree[path])

        raw_manifest = same(base, MANIFEST)
        manifest = json.loads(raw_manifest)
        require((json.dumps(manifest, ensure_ascii=False, indent=2) + "\n").encode() == raw_manifest, MANIFEST)
        entries = {e["code"]: e for e in manifest["locales"]}
        require(len(entries) == len(manifest["locales"]) == manifest["totalLocaleCount"] == 248 and
                len({e["distinctLanguage"] for e in entries.values()}) == manifest["distinctLanguageCount"] == 222
                and sum(e["isRegionalVariant"] for e in entries.values()) == manifest["regionalVariantCount"] == 26
                and sum(e["rtl"] for e in entries.values()) == manifest["rtlLocaleCount"] == 17, MANIFEST)
        en = json.loads(same(base, LOCALES + "en.json"))
        require(len(en) == 204, MANIFEST)
        locales = {}
        for tag in entries:
            path = LOCALES + tag + ".json"
            raw = same(base, path)
            table = json.loads(raw)
            old = json.loads(read(prior[path])) if path in prior else {}
            require(list(table) == list(en) and all(type(v) is str for v in table.values()), path)
            formatted = (json.dumps(table, ensure_ascii=False, indent=2) + "\n").encode() == raw
            locales[tag] = dict(previous=len(old), retained=sum(table.get(k) == v for k, v in old.items()),
                                equalsEnglish=sum(table[k] == en[k] for k in en), orderedJSON=formatted,
                                mode=variants.get(tag, "listed" if tag in names else "existing"))
        caches, metrics, apps = {}, {}, {}
        for tag in langs:
            path = CACHE + tag + ".json"
            raw = same(cache, path)
            table = json.loads(raw)
            require(json.dumps(table, ensure_ascii=False, indent=0, sort_keys=True).encode() == raw, path)
            caches[tag] = table
            metrics[tag] = dict(keys=len(table), equalsInput=sum(k == v for k, v in table.items()),
                                claimKeys=sum(bool(re.search(r"clean[\s‐‑–_-]*room", k, re.I)) for k in table),
                                claimValues=sum(bool(re.search(r"clean[\s‐‑–_-]*room", v, re.I)) for v in table.values()))
        at_generation = {}
        for path, blob in heads["main"].items():
            if path.endswith("/AuroraAppL10nGenerated.java"):
                app = path.split("/")[1]
                source = read(cache[path]).decode()
                record = unpack(path, source, langs, caches)
                require(record["differsFromCache"] == record["missingCache"] == 0, path)
                current = read(blob).decode()
                changed = source.split("package app.zaxor.aurora;", 1)[1]
                target = current.split("package app.zaxor.aurora;", 1)[1]
                edits = [(a, b) for a, b in zip(changed.splitlines(), target.splitlines(), strict=True) if a != b]
                require(len(edits) == {"maps": 2, "locket": 1, "netflix": 1}.get(app, 0) and
                        all("clean-room" in a.lower() and "clean-room" not in b.lower() for a, b in edits), app)
                at_generation[app] = dict(blob=cache[path], keysEdited=changed != target,
                                          rawSHA256=record["unpackedSHA256"])
        for label, tree in heads.items():
            apps[label] = {path.split("/")[1]: unpack(path, read(blob).decode(), langs, caches)
                           for path, blob in tree.items() if path.endswith("/AuroraAppL10nGenerated.java")}
        reader.stdin.close()
        require(reader.wait() == 0, "Lỗi đọc tệp Git")
    require(len(at_generation) == len(apps["main"]) == 18 and len(apps["dev"]) == 2, "Sai số ứng dụng")
    for records in apps.values():
        for app, entry in records.items():
            require(at_generation[app]["rawSHA256"] == entry["unpackedSHA256"], app)
    return dict(globalCommit=GLOBAL, previous=PREVIOUS, cacheCommit=CACHES, locales=locales, caches=metrics,
                generated=at_generation, apps=apps)


def annotations():
    result = measure()
    require(json.loads(RESULT.read_bytes()) == result, "Sai bảng đối chiếu dịch")
    records = {}
    for branch, apps in result["apps"].items():
        def add(path, generator, commit, **more):
            records[branch, path] = dict(classification="GENERATED", generator=generator,
                                         sourceCommit=commit, evidence=RESULT.name,
                                         translationReview="UNVERIFIED", **more)

        add(MANIFEST, EXPAND, GLOBAL)
        for tag, meta in result["locales"].items():
            if not meta["previous"] and meta["orderedJSON"] and meta["mode"] != "existing":
                add(LOCALES + tag + ".json", EXPAND, GLOBAL, source=LOCALES + "en.json")
        for tag, meta in result["caches"].items():
            add(CACHE + tag + ".json", GENERATE, CACHES, claimKeys=meta["claimKeys"],
                claimValues=meta["claimValues"])
        for app, stats in apps.items():
            path = f"extensions/{app}/src/main/java/app/zaxor/aurora/AuroraAppL10nGenerated.java"
            add(path, GENERATE, CACHES, sourceBlob=result["generated"][app]["blob"],
                postGenerationKeyEdit=result["generated"][app]["keysEdited"],
                packedClaimCells=stats["claimCells"], cellsWithoutLookupKey=stats["missingCache"])
    require(len(records) == 208, "Sai số bảng được đối chiếu")
    return records


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    if args.output:
        with args.output.open("x", encoding="utf8", newline="\n") as out:
            out.write(json.dumps(measure(), ensure_ascii=False, indent=2) + "\n")
    else:
        print(len(annotations()), "lượt đầu ra")
