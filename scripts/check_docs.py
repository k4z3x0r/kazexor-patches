"""Đối chiếu chỉ mục từ MPP, liên kết cục bộ và đích trong tài liệu Markdown của bản thử."""
import argparse
import http.client
import re
import subprocess
import sys
import time
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from urllib.parse import urljoin, urlsplit

ROOT = Path(__file__).resolve().parents[1]
PUBLIC_HOSTS = {"github.com", "developer.android.com", "morphe.software", "morphe-patches.software",
                "services.gradle.org", "downloads.gradle.org", "www.antlr2.org", "www.contributor-covenant.org"}


def destination(url):
    endpoint = urlsplit(url)
    if (endpoint.scheme != "https" or endpoint.netloc not in PUBLIC_HOSTS
            or endpoint.query or endpoint.fragment or not url.isascii()
            or re.search(r"[\s\\\x00-\x1f\x7f]", url)):
        raise ValueError(f"Unreviewed external URL: {url!r}")
    return endpoint


def request(url):
    endpoint = destination(url)
    connection = http.client.HTTPSConnection(endpoint.netloc, timeout=15)
    try:
        connection.request("HEAD", endpoint.path or "/", headers={"User-Agent": "KazeXor-docs-check/2"})
        response = connection.getresponse()
        return response.status, response.getheader("Location")
    finally:
        connection.close()


def resolve(url, fetch=request):
    seen = set()
    for _ in range(5):
        destination(url)
        if url in seen:
            raise ValueError(f"Redirect cycle: {url}")
        seen.add(url)
        for attempt in range(3):
            try:
                status, location = fetch(url)
            except (OSError, http.client.HTTPException) as exc:
                if attempt == 2:
                    raise ValueError(f"HTTPS failed: {url} ({exc})") from exc
            else:
                if status == 200:
                    return url
                if status in {301, 302, 303, 307, 308} and location:
                    url = urljoin(url, location)
                    break
                if status not in {429, 500, 502, 503, 504} or attempt == 2:
                    raise ValueError(f"HTTP {status}: {url}")
            time.sleep(2 ** (attempt + 1))
    raise ValueError(f"Too many redirects: {url}")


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


def markdown_paths(root=ROOT):
    required = {"README.md", "PATCHES.md", "CHANGELOG.md", "ROADMAP.md", "SECURITY.md", "SUPPORT.md",
                ".github/CODE_OF_CONDUCT.md", ".github/CONTRIBUTING.md", ".github/PULL_REQUEST_TEMPLATE.md"}
    paths = []
    for path in root.rglob("*.md"):
        rel = path.relative_to(root).as_posix()
        if rel in required or rel.startswith("docs/") or (
                path.parent == root / "engineering" and re.match(r"^\d{2}-.*\.md$", path.name)):
            paths.append(rel)
    return paths


def verify(root, files):
    urls = set()
    for path in files:
        if not path.endswith(".md"):
            continue
        text = (root / path).read_text(encoding="utf8")
        for target in re.findall(r"\]\(([^)\s]+)\)", text):
            check_link(root, path, target)
            if target.startswith("https://"):
                destination(target)
                urls.add(target)
    docs = subprocess.run([sys.executable, "-I", "-X", "utf8", ".github/scripts/generate_patches_readme.py", "--check"],
                          cwd=root, capture_output=True, timeout=20)
    if docs.returncode:
        raise ValueError("Catalog documentation: " + docs.stderr.decode("utf8", "replace")[-500:])
    return sorted(urls)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--online", action="store_true", help="Kiểm tra từng đích HTTPS công khai")
    args = parser.parse_args()
    paths = markdown_paths(ROOT)
    urls = verify(ROOT, paths)
    print(f"PASS: {len(paths)} Markdown files and generated catalog")
    if args.online:
        if not 0 < len(urls) <= 150:
            sys.exit("Unexpected external URL count")
        with ThreadPoolExecutor(max_workers=2) as pool:
            for start, end in zip(urls, pool.map(resolve, urls)):
                print(f"200 {start}" + (f" -> {end}" if start != end else ""))
        print(f"PASS: {len(urls)} external HTTPS destinations")
