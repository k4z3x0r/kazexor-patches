"""Generate the bilingual documentation index from the catalog and provenance registry."""

import argparse
from collections import Counter
import json
import posixpath
from pathlib import Path
from urllib.parse import quote, urlsplit

ROOT = Path(__file__).resolve().parents[1]
OUTPUTS = {True: ROOT / "docs/PATCH_CREDITS.md", False: ROOT / "docs/PATCH_CREDITS.en.md"}


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def cell(value):
    return str(value).replace("|", "&#124;").replace("\n", " ")


def file_link(path, label=None):
    target = quote(posixpath.relpath(path, "docs"), safe="/")
    return f"[{label or Path(path).name}]({target})"


def source_link(url, repository_only=False):
    parts = urlsplit(url).path.strip("/").split("/")
    label = "/".join(parts[:2]) if len(parts) >= 2 else urlsplit(url).netloc
    if repository_only:
        url = f"https://github.com/{label}"
    elif len(parts) > 4 and parts[2] == "blob":
        label = f"{label} · {parts[-1]}"
    elif len(parts) > 3 and parts[2] == "tree":
        label = f"{label} @ {parts[3][:8]}"
    return f"[{label}]({url})"


def table(headers, rows):
    return [
        "| " + " | ".join(headers) + " |",
        "| " + " | ".join("---" for _ in headers) + " |",
        *("| " + " | ".join(map(cell, row)) + " |" for row in rows),
        "",
    ]


def patch_row(record, description, decision, historical_finding, vi):
    classification = record["classification"]
    statuses = {
        "ORIGINAL": ("KazeXor tự triển khai", "KazeXor implementation"),
        "UPSTREAM_PERMITTED": ("Dùng mã nguồn khác", "Credited upstream use"),
        "UPSTREAM_SUBSTANTIALLY_MODIFIED": ("KazeXor mở rộng mã nguồn khác", "Upstream code extended by KazeXor"),
    }
    status = statuses[classification][not vi]
    sources = [source_link(url) for url in record.get("upstream", [])]
    if record.get("sharedLookup"):
        label = "Bảng tra dùng chung" if vi else "Shared feature lookup"
        sources.append(f"{label} ({source_link(record['sharedLookup'])})")
    if record.get("comparisonOnly"):
        label = "Nguồn đối chiếu" if vi else "Comparison reference"
        sources.append(f"{label} ({source_link(record['comparisonOnly'])})")
    if record.get("permission"):
        label = "Giấy phép ghi trong hồ sơ" if vi else "License recorded"
        sources.append(f"{label} — {record['permission']}")
    if record.get("sharedDependencies"):
        label = "Phụ thuộc nội bộ" if vi else "Internal dependencies"
        sources.append(f"{label} — {', '.join(record['sharedDependencies'])}")

    changes = [record[key] for key in ("modification", "kazexorChanges", "scope") if record.get(key)]
    if decision:
        decision_path, record_of_decision = decision
        if not changes and record_of_decision.get("implementation", {}).get("basis"):
            changes.append(record_of_decision["implementation"]["basis"])
        changes.append(file_link(decision_path, "Hồ sơ nghiên cứu và quyết định" if vi else "Research and decision record"))
    if classification == "ORIGINAL":
        changes.insert(0, description or ("Hồ sơ triển khai ở cột kế bên." if vi else "See the implementation evidence."))
    if historical_finding:
        label = "Đối chiếu lịch sử" if vi else "Historical comparison"
        history = file_link("engineering/catalog-review.json", label)
        changes.append(f"{history} — {historical_finding}")
    if not changes:
        changes.append("Hồ sơ chưa ghi phần thay đổi cụ thể." if vi else "The registry has no separate change note.")

    declaration = record["declaration"]["path"]
    paths = dict.fromkeys([declaration, *(entry["path"] for entry in record["implementation"])])
    evidence = ", ".join(
        file_link(path) if (ROOT / path).is_file() else f"`{path}`" for path in paths
    )
    return record["name"], status, "<br>".join(sources) or "—", "<br>".join(changes), evidence


def file_row(record, vi):
    path = record["path"]
    repos = record["upstreamRepos"]
    sources = [source_link(url, repository_only=True) for url in repos]
    for key in ("upstreamRevision", "upstreamPath", "requiredCopyright"):
        if record.get(key):
            sources.append(record[key])
    note = record.get("evidence") or record.get("kazexorChanges")
    if not note:
        note = "Hồ sơ ghi nguồn ở cấp tệp." if vi else "The registry credits the source at file level."
    return f"`{path}`", "<br>".join(sources), record["license"], note


def render_language(registry, catalog, decisions, historical_findings, vi):
    heading = "Tiếng Việt" if vi else "English"
    lines = [f"## {heading}", ""]
    if vi:
        lines.extend([
            "Bản vá, nguồn mã dùng lại, phần KazeXor tự triển khai, phần sửa trên mã có sẵn và hồ sơ nghiên cứu. Tên bản vá, tên tệp và trích yếu kỹ thuật giữ theo hồ sơ gốc để tra cứu.",
            "",
            "Nhãn tự triển khai áp dụng cho phần triển khai ghi trong hàng. Mã dùng chung và nguồn đối chiếu được ghi ở cột nguồn. Chi tiết còn thiếu được đánh dấu tại từng hàng.",
        ])
    else:
        lines.extend([
            "Patch-by-patch upstream, KazeXor implementation and modification records, including linked research where the registry identifies it.",
            "",
            "The KazeXor implementation label applies to the implementation documented in that row. The source column records shared code and comparison references. Rows identify where the registry has no separate change note.",
        ])
    lines.append("")
    counts = Counter(p["classification"] for p in registry["patches"])
    totals = (
        f"**{sum(counts.values())} bản vá** · {counts['ORIGINAL']} bản tự triển khai · "
        f"{counts['UPSTREAM_PERMITTED']} bản ghi nhận dùng mã nguồn khác · "
        f"{counts['UPSTREAM_SUBSTANTIALLY_MODIFIED']} bản mở rộng mã nguồn khác."
        if vi else
        f"**{sum(counts.values())} patches** · {counts['ORIGINAL']} KazeXor implementations · "
        f"{counts['UPSTREAM_PERMITTED']} with credited upstream use · "
        f"{counts['UPSTREAM_SUBSTANTIALLY_MODIFIED']} with documented upstream extensions."
    )
    lines.extend([totals, ""])
    apps = sorted(registry["applications"], key=lambda app: app["appName"].casefold())
    lines.extend([" · ".join(f"[{app['appName']}](#{app['slug']})" for app in apps), ""])
    files = registry["upstreamDerivedFiles"]
    mapped_files = set()
    patch_headers = ["Bản vá", "Phần triển khai", "Nguồn và phụ thuộc", "KazeXor làm gì / hồ sơ", "Mã trong dự án"] if vi else ["Patch", "Implementation", "Sources and dependencies", "KazeXor work / evidence", "Project source"]
    file_headers = ["Tệp", "Nguồn ghi công", "Giấy phép", "Phạm vi ghi nhận"] if vi else ["File", "Credited sources", "License", "Recorded scope"]
    for app in apps:
        package = app["packageName"]
        patches = [p for p in registry["patches"] if p["packageName"] == package]
        if not patches:
            continue
        patches.sort(key=lambda p: p["name"].casefold())
        lines.extend([f'<a id="{app["slug"]}"></a>', "", f"### {app['appName']} (`{package}`)", ""])
        rows = []
        for patch in patches:
            key = package, patch["name"]
            rows.append(patch_row(patch, catalog[key], decisions.get(key), historical_findings.get(key), vi))
        lines.extend(table(patch_headers, rows))
        files_for_app = [f for f in files if f"/{app['slug']}/" in f"/{f['path']}"]
        if files_for_app:
            title = "Nguồn ghi theo tệp" if vi else "File-level source credits"
            lines.extend(["<details>", f"<summary>{title} ({len(files_for_app)})</summary>", ""])
            lines.extend(table(file_headers, (file_row(f, vi) for f in sorted(files_for_app, key=lambda f: f["path"]))))
            lines.extend(["</details>", ""])
            mapped_files.update(f["path"] for f in files_for_app)
        historical = app.get("historicalAttribution")
        if historical:
            label = "Ghi công trong các bản cũ" if vi else "Historical source credits"
            historical_headers = ["Tệp", "Nguồn", "Mốc trong KazeXor", "Loại ghi công"] if vi else ["File", "Source", "KazeXor revision", "Credit type"]
            types = {"source credit": "Ghi nguồn trong tệp", "inspiration comment": "Ghi nguồn cảm hứng"}
            lines.extend(["<details>", f"<summary>{label}</summary>", ""])
            lines.extend(table(historical_headers, (
                (f"`{f['path']}`", source_link(historical["repository"]),
                 f"[{f['revision'][:8]}]({registry['repository']}/blob/{f['revision']}/{f['path']})",
                 types.get(f["evidence"], f["evidence"]) if vi else f["evidence"])
                for f in historical["files"]
            )))
            lines.extend(["</details>", ""])
    other_files = [f for f in files if f["path"] not in mapped_files]
    if other_files:
        title = "Tệp dùng chung và tệp ngoài danh mục" if vi else "Shared files and files outside the catalog"
        lines.extend([f"### {title}", ""])
        lines.extend(table(file_headers, (file_row(f, vi) for f in sorted(other_files, key=lambda f: f["path"]))))
    return lines


def render():
    registry = read(ROOT / "docs/provenance-registry.json")
    published = read(ROOT / "patches-list.json")
    catalog = {
        (app["packageName"], patch["name"]): patch.get("description")
        for patch in published["patches"] for app in patch["compatiblePackages"]
    }
    registered = Counter((p["packageName"], p["name"]) for p in registry["patches"])
    if registered != Counter(catalog.keys()):
        raise SystemExit("Catalog and registry patch identities differ.")
    decisions = {}
    for path in sorted((ROOT / "engineering/provenance-decisions").glob("*.json")):
        decision = read(path)
        identity = decision["package"], decision["patch"]
        if identity in decisions:
            raise SystemExit(f"Multiple provenance decisions for {identity}.")
        decisions[identity] = path.relative_to(ROOT).as_posix(), decision
    history = ROOT / "engineering/catalog-review.json"
    historical_findings = {
        (entry["packageName"], entry["name"]): entry["sourceFinding"]
        for entry in read(history)["entries"] if entry.get("priorImport") and entry.get("sourceFinding")
    } if history.is_file() else {}
    return {
        output: "\n".join([
            "# Nguồn mã theo từng bản vá" if vi else "# Patch-by-patch credits",
            "",
            "<!-- Generated by scripts/generate_patch_credits.py. -->",
            "",
            "[Tiếng Việt](PATCH_CREDITS.md) · [English](PATCH_CREDITS.en.md) · [README](../README.md) · [NOTICE](../NOTICE) · [Registry](provenance-registry.json)",
            "",
            *render_language(registry, catalog, decisions, historical_findings, vi),
        ])
        for vi, output in OUTPUTS.items()
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="Verify the saved Markdown matches the registry.")
    args = parser.parse_args()
    for output, content in render().items():
        if args.check:
            if not output.is_file() or output.read_text(encoding="utf-8") != content:
                raise SystemExit(f"{output.name} is stale. Run python scripts/generate_patch_credits.py.")
        else:
            output.write_text(content, encoding="utf-8", newline="\n")


if __name__ == "__main__":
    main()
