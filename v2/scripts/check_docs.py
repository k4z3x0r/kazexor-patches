"""Đối chiếu chỉ mục từ MPP, liên kết cục bộ và đích trong tài liệu Markdown của bản thử."""
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def anchors(document):
    values = set()
    for title in re.findall(r"^#{1,6}[ \t]+(.+)$", document, re.M):
        base = re.sub(r"[^\w\- ]", "", title.strip().lower()).replace(" ", "-")
        value, counter = base, 0
        while value in values:
            counter += 1
            value = f"{base}-{counter}"
        values.add(value)
    return values


def check_link(root, path, target):
    if target.startswith("https://"):
        if not re.fullmatch(r"https://[A-Za-z0-9.-]+(?:/[^\s<>]*)?", target):
            raise ValueError(f"Malformed HTTPS link: {path} -> {target}")
        return
    name, _, fragment = target.partition("#")
    file = root / path
    local = (file.parent / name if name else file).resolve()
    if not local.is_relative_to(root.resolve()) or not local.is_file():
        raise ValueError(f"Broken link: {path} -> {target}")
    if fragment and (local.suffix != ".md" or fragment not in anchors(local.read_text(encoding="utf8"))):
        raise ValueError(f"Broken anchor: {path} -> {target}")


def verify(root, files):
    for path in files:
        if not path.endswith(".md"):
            continue
        text = (root / path).read_text(encoding="utf8")
        for target in re.findall(r"\]\(([^)\s]+)\)", text):
            check_link(root, path, target)
    docs = subprocess.run([sys.executable, "-I", "-X", "utf8", ".github/scripts/generate_patches_readme.py", "--check"],
                          cwd=root, capture_output=True, timeout=20)
    if docs.returncode:
        raise ValueError("Catalog documentation: " + docs.stderr.decode("utf8", "replace")[-500:])


if __name__ == "__main__":
    paths = [p.relative_to(ROOT).as_posix() for p in ROOT.rglob("*.md")
             if not set(p.relative_to(ROOT).parts) & {".git", "node_modules", "build", ".gradle", ".kotlin"}]
    verify(ROOT, paths)
    print(f"PASS: {len(paths)} Markdown files and generated catalog")
