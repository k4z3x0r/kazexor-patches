"""Đối chiếu mã đối tượng và tập dòng giữa cây lưu trữ. Không giải nén ra đĩa hay chạy mã bên thứ ba."""
import argparse
import hashlib
import json
import re
import subprocess
import zipfile
from collections import Counter, defaultdict
from pathlib import Path

HERE = Path(__file__).resolve().parent
HISTORY = HERE / "history"
EXTENSIONS = {".kt", ".java", ".c", ".cpp", ".h", ".hpp", ".rs"}


def require(ok, detail):
    if not ok:
        raise ValueError(detail)


def significant(raw):
    lines = set()
    for value in raw.decode("utf-8-sig", "replace").splitlines():
        value = value.strip()
        if len(value) >= 32 and not value.startswith(("//", "*", "/*", "import ", "package ", "@")):
            lines.add(hashlib.sha256(value.encode()).digest())
    return lines


def index_source(folder, stem):
    commit = (folder / (stem + ".sha")).read_text().strip()
    repo = (folder / (stem + ".meta")).read_text().split()[0]
    objects = {}
    for line in (folder / (stem + ".tree")).read_text(encoding="utf8").splitlines():
        oid, path = line.split("\t", 1)
        if Path(path).suffix in EXTENSIONS:
            objects[path] = oid
    archive = folder / (stem + "-" + commit + ".zip")
    lines = defaultdict(list)
    sizes = {}
    with zipfile.ZipFile(archive) as files:
        for entry in files.infolist():
            prefix, _, path = entry.filename.partition("/")
            if Path(path).suffix not in EXTENSIONS:
                continue
            require(prefix.endswith("-" + commit) and path in objects and path not in sizes, path)
            require(entry.file_size < 20_000_000, "Tệp lớn ngoài dự kiến")
            data = files.read(entry)
            oid = hashlib.sha1(b"blob " + str(len(data)).encode() + b"\0" + data).hexdigest()
            require(oid == objects[path], "Nội dung khác Git " + path)
            hashes = significant(data)
            sizes[path] = len(hashes)
            for line in hashes:
                lines[line].append(path)
    require(set(sizes) == set(objects) and sizes, "Thiếu mã nguồn trong tệp lưu " + stem)
    return dict(repo=repo, commit=commit, files=len(sizes)), lines, sizes, objects


def verify_index():
    result = json.loads((HISTORY / "source-comparison.json").read_bytes())
    refs = json.loads((HISTORY / "trees.json").read_bytes())
    expected = [(r["repo"], r["commit"]) for r in refs] + [
        ("Nezumi-2711/morphe-patches", c) for c in (
            "b10f5c8b596df1b3f9a0cb5ff917c6bcaf79aff1", "10a2e2032c0407a5118af7db40b1a570fe12828f")]
    require([(s["repo"], s["commit"]) for s in result["sources"]] == expected and
            sum(s["files"] for s in result["sources"]) == 17165, "Sai tập đối chiếu")
    rows = [json.loads(line) for line in (HISTORY / "files.jsonl").read_bytes().splitlines()]
    selected = [x for x in rows if Path(x["path"]).suffix in EXTENSIONS]
    require(len(result["files"]) == len(selected) == 2031, "Thiếu kết quả đối chiếu")
    for record, ref in zip(result["files"], selected):
        require(all(record[k] == ref[k] for k in ("path", "branch", "blob")) and
                record["prior"] == ref["classification"], "Sai tệp gốc")
        matches = record["matches"]
        require(len({m["source"] for m in matches}) == len(matches), "Trùng nguồn")
        for m in matches:
            require(0 <= m["source"] < len(expected) and 0 < m["shared"] <= min(record["local"], m["upstream"])
                    and re.fullmatch("[0-9a-f]{40}", m["blob"]), "Sai số liệu đối chiếu")
    print("Đã kiểm tra chỉ mục", len(selected), "lượt tệp với", len(expected), "cây nguồn")


def inspect(folder, stems):
    sources = [index_source(folder, name) for name in stems]
    rows = [json.loads(line) for line in (HISTORY / "files.jsonl").read_bytes().splitlines()]
    output = []
    cache = {}
    with subprocess.Popen(["git", "cat-file", "--batch"], cwd=HERE, stdin=subprocess.PIPE,
                          stdout=subprocess.PIPE) as reader:
        for item in rows:
            path, blob = item["path"], item["blob"]
            if Path(path).suffix not in EXTENSIONS:
                continue
            if (blob, Path(path).name) not in cache:
                reader.stdin.write((blob + "\n").encode())
                reader.stdin.flush()
                oid, kind, length = reader.stdout.readline().split()
                require(oid.decode() == blob and kind == b"blob", path)
                data = reader.stdout.read(int(length))
                require(reader.stdout.read(1) == b"\n", path)
                hashes = significant(data)
                results = []
                for i, (source, lines, sizes, objects) in enumerate(sources):
                    counts = Counter(p for h in hashes for p in lines.get(h, ()))
                    if not counts:
                        continue
                    best = min(counts, key=lambda p: (-counts[p], -int(Path(path).name == Path(p).name), p))
                    results.append(dict(source=i, path=best, blob=objects[best], shared=counts[best],
                                        upstream=sizes[best]))
                results.sort(key=lambda m: (-m["shared"], m["source"]))
                cache[blob, Path(path).name] = len(hashes), [
                    m for rank, m in enumerate(results)
                    if rank == 0 or (m["shared"] >= 5 and 2 * m["shared"] >= len(hashes))
                ]
            size, results = cache[blob, Path(path).name]
            output.append(dict(branch=item["branch"], path=path, blob=blob, local=size,
                               matches=results, prior=item["classification"]))
        reader.stdin.close()
        require(reader.wait() == 0, "Không đọc được đối tượng Git")
    return dict(sources=[s[0] for s in sources], files=output)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("archives", type=Path, nargs="?")
    parser.add_argument("stems", nargs="*")
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    if not args.archives and not args.output:
        verify_index()
        raise SystemExit(0)
    if not args.archives or not args.stems:
        parser.error("Thiếu thư mục hoặc tên bộ đối chiếu")
    result = inspect(args.archives, args.stems)
    if args.output:
        with args.output.open("x", encoding="utf8", newline="\n") as stream:
            stream.write('{"sources":' + json.dumps(result["sources"], ensure_ascii=False) + ',"files":[\n')
            stream.write(",\n".join(json.dumps(r, separators=(",", ":"), ensure_ascii=False) for r in result["files"]))
            stream.write("\n]}\n")
    else:
        require(result == json.loads((HISTORY / "source-comparison.json").read_bytes()), "Sai đối chiếu")
    print(result["sources"])
    print("Tệp theo nhánh", len(result["files"]))
    for threshold in (1, 5, 10, 20):
        print(threshold, Counter(row["prior"] for row in result["files"]
                                 if any(m["shared"] >= threshold and m["shared"] * 2 >= row["local"]
                                        for m in row["matches"])))
