"""Đối chiếu bộ APK được cung cấp. Không cài đặt, tải xuống hoặc đọc dữ liệu thiết bị."""
import argparse
import hashlib
import json
import re
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PORTFOLIO = "engineering/portfolio/"
REPORT = PORTFOLIO + "verified-inputs.json"
LAUNCHES = {"APP-14": ".app.LoginActivity", "APP-40": "launcher.default", "APP-43": ".MainActivity"}
FOLDERS = {
    "APP-06": "booking", "APP-12": "warp1111", "APP-14": "duolingo", "APP-15": "facebook",
    "APP-16": "fblite", "APP-17": "messenger", "APP-18": "maps", "APP-19": "photos",
    "APP-27": "instagram", "APP-28": "threads", "APP-33": "locket", "APP-34": "netflix",
    "APP-40": "reddit", "APP-42": "soundcloud", "APP-43": "spotify", "APP-44": "tinder",
    "APP-48": "waze", "APP-53": "zalo",
}
PUBLISHERS = PORTFOLIO + "publisher-links.json"
FILES = {REPORT, PUBLISHERS, *(PORTFOLIO + task + "-stock-api35.json" for task in LAUNCHES)}
RELATION = "delegate_permission/common.handle_all_urls"
SOURCES = {
    "APP-06": "www.booking.com", "APP-15": "www.facebook.com", "APP-16": "www.facebook.com",
    "APP-17": "www.messenger.com", "APP-28": "www.threads.com", "APP-42": "soundcloud.com",
    "APP-44": "tinder.com", "APP-48": "www.waze.com",
    "APP-14": "www.duolingo.com", "APP-18": "maps.google.com", "APP-19": "photos.google.com",
    "APP-27": "www.instagram.com", "APP-34": "www.netflix.com",
    "APP-40": "www.reddit.com", "APP-43": "open.spotify.com",
}
SIGNER = re.compile(r"^Signer (#[0-9]+|\(minSdkVersion=\d+, maxSdkVersion=\d+\)) "
                    r"certificate SHA-256 digest: ([0-9a-f]{64})$", re.MULTILINE)


def require(ok, message):
    if not ok:
        raise ValueError(message)


def read(root, path):
    return json.loads((root / path).read_bytes())


def parse_signers(output):
    # Loại chứng thư dấu nguồn, giữ nguyên khoảng API của từng người ký.
    lines = output.replace("\r\n", "\n")
    pairs = SIGNER.findall(lines)
    require(pairs and len(pairs) == len(dict(pairs)) == sum(
        line.startswith("Signer ") and "certificate SHA-256 digest:" in line
        for line in lines.splitlines()), "Unrecognized APK signers")
    return [list(pair) for pair in pairs]


def parse_lineage(verification, output, signers):
    """Đọc chuỗi từ APK sau khi apksigner xác minh thành công cả hai sơ đồ."""
    for version in ("v3", "v3.1"):
        prefix = f"Verified using {version} scheme "
        require([line for line in verification.splitlines() if line.startswith(prefix)] ==
                [prefix + f"(APK Signature Scheme {version}): true"], "Missing verified signature scheme")
    rows = [line for line in output.splitlines() if "certificate SHA-256 digest:" in line]
    chain = []
    for index, line in enumerate(rows, 1):
        prefix = f"Signer #{index} in lineage certificate SHA-256 digest: "
        require(line.startswith(prefix) and re.fullmatch("[0-9a-f]{64}", line[len(prefix):]),
                "Malformed signing lineage")
        chain.append(line[len(prefix):])
    verify_chain(chain, signers)
    return chain


def verify_chain(chain, signers):
    require(isinstance(chain, list) and len(chain) >= 2 and
            all(isinstance(d, str) and re.fullmatch("[0-9a-f]{64}", d) for d in chain) and
            len(set(chain)) == len(chain) and len(signers) == 2 and
            [chain[-1], chain[0]] == [digest for _, digest in signers], "Signing lineage mismatch")


def inspect(row, directory, tools):
    def run(name, *args):
        tool = tools / name
        if not tool.is_file():
            tool = tools / (name + (".bat" if name == "apksigner" else ".exe"))
        return subprocess.check_output([tool, *args], stderr=subprocess.PIPE, timeout=120).decode("utf8", "replace")

    folder = directory / FOLDERS[row["task"]]
    files = sorted(folder.glob("*.apk"))
    require(not folder.is_symlink() and {p.name for p in files} == set(row["parts"]), "APK set mismatch")
    result = {key: row[key] for key in ("task", "package", "versionCode", "versionName")}
    result["parts"] = {}
    for path in files:
        require(path.is_file() and not path.is_symlink(), "Invalid APK input")
        with path.open("rb") as stream:
            sha = hashlib.file_digest(stream, "sha256").hexdigest()
        require(sha == row["parts"][path.name], f"APK hash mismatch: {row['task']} {path.name}")
        verification = run("apksigner", "verify", "--verbose", "--print-certs", path)
        signers = parse_signers(verification)
        if len(signers) == 2:
            lineage = run("apksigner", "lineage", "--in", path, "--print-certs")
            result.setdefault("lineages", {})[path.name] = parse_lineage(verification, lineage, signers)
        line = run("aapt2", "dump", "badging", path).splitlines()[0]
        attrs = dict(re.findall(r"(\w+)='([^']*)'", line))
        require(line.startswith("package: ") and attrs.get("name") == row["package"] and
                attrs.get("versionCode") == str(row["versionCode"]) and
                (path.name != "base.apk" or attrs.get("versionName") == row["versionName"]),
                f"APK metadata mismatch: {row['task']} {path.name}")
        result["parts"][path.name] = {"sha256": sha, "split": attrs.get("split"), "signers": signers}
    return result


def verify_launch(root, row):
    task = row["task"]
    record = read(root, PORTFOLIO + task + "-stock-api35.json")
    exit_key = "exitRecords" if task == "APP-40" else "exitCount"
    require(set(record) & {"exitCount", "exitRecords"} == {exit_key} and
            all(type(record[k]) is int and record[k] == 0 for k in ("priorExits", exit_key)),
            f"Stock launch exits: {task}")
    require(all(record[k] == row[k] for k in ("package", "versionCode", "versionName", "parts")) and
            row["verifiedSignerDigests"] == [record["stockSigner"]] and row["publisherBaseline"] == "PASS" and
            record["component"] == row["package"] + "/" + LAUNCHES[task] and
            record["variant"] == "stock" and record["api"] == 35 and record["physical"] is False and
            record["accountUsed"] is False and record["cameras"] is False and
            record["build"] == read(root, "engineering/widget-stock.json")["build"] and
            record["installation"] == "PASS" and record["launchAccepted"] is True and
            record["abi"] == "x86_64,arm64-v8a" and record["device"] == "Pixel 6 AVD Google Play" and
            re.fullmatch("[0-9a-f]{40}", record["source"]),
            f"Stock launch identity or scope: {task}")
    samples = record["samples"]
    require(len(samples) == 4 and all(s["foreground"] is True and s["running"] is True and
            type(s["seconds"]) in (float, int) and abs(s["seconds"] - target) <= 0.01
            for s, target in zip(samples, (3, 7, 15, 65))), f"Stock launch samples: {task}")
    if task == "APP-40":
        require(record["firstLaunchCommandAccepted"] is False and record["firstLaunchCommandExitCode"] == 1 and
                record["statusScope"] == "explicitComponentLaunch" and record["installedHashesMatch"] is True and
                record["absentBefore"] is True and record["absentAfter"] is True and
                record["status"] == "PASS" and record["emulatorStopped"] is True,
                "Reddit first attempt missing")
    else:
        require(record["packageAbsentAfterTest"] is True, "Stock package cleanup missing")
    if task == "APP-14":
        require(record["installedHashesMatched"] is True and record["firstLaunchToWelcome"] == "PASS" and
                record["visibleKnownLabels"] == ["get started", "i already have an account"] and
                type(record["appNodeCount"]) is int and record["appNodeCount"] >= 2 and record["avdStopped"] is True and
                record["learningPath"] == record["lessonPrompt"] == "MANUAL_TEST_REQUIRED",
                "Duolingo welcome screen cannot establish lesson acceptance")


def extract_statement(raw, package):
    """Chỉ giữ dấu vân tay từ đúng khai báo ứng dụng, quan hệ và mã gói."""
    statements = json.loads(raw)
    require(isinstance(statements, list), "Invalid publisher response")
    matches = set()
    for item in statements:
        target = item.get("target", {})
        relations = item.get("relation", [])
        if not (isinstance(relations, list) and RELATION in relations and
                target.get("namespace") == "android_app" and target.get("package_name") == package):
            continue
        values = target.get("sha256_cert_fingerprints")
        require(isinstance(values, list) and values and all(
            isinstance(value, str) and re.fullmatch(r"(?:[a-fA-F0-9]{2}:){31}[a-fA-F0-9]{2}", value)
            for value in values), "Invalid publisher fingerprints")
        matches.update(value.lower().replace(":", "") for value in values)
    require(matches, "Missing publisher statement")
    return {"package": package, "relation": RELATION, "declared": sorted(matches),
            "responseSha256": hashlib.sha256(raw).hexdigest()}


def verify(root, responses=None):
    rows = read(root, PORTFOLIO + "local-inputs.json")
    evidence_by_task = read(root, PUBLISHERS)
    require(set(evidence_by_task) == set(SOURCES), "Publisher coverage mismatch")
    responses_by_host = {}
    report = read(root, REPORT)
    tasks = {item["task"]: item["package"] for item in read(root, PORTFOLIO + "inventory.json")}
    baseline = {s["name"]: s for s in read(root, "docs/compatibility/stock.json").values()}
    require([r["task"] for r in rows] == list(FOLDERS) == [r["task"] for r in report],
            "Local APK coverage mismatch")
    for row, observed in zip(rows, report, strict=True):
        task = row["task"]
        parts = row["parts"]
        digests = row["verifiedSignerDigests"]
        require(row["package"] == tasks[task] and all(row[k] == observed[k] for k in
                ("package", "versionCode", "versionName")) and "base.apk" in parts and
                set(parts) == set(observed["parts"]), f"APK assignment mismatch: {task}")
        signers = observed["parts"]["base.apk"]["signers"]
        expected_ranges = (["#1"] if len(digests) == 1 else
                           ["(minSdkVersion=33, maxSdkVersion=2147483647)", "(minSdkVersion=24, maxSdkVersion=32)"])
        require(len(expected_ranges) == len(set(digests)) == len(digests) and
                signers == [list(pair) for pair in zip(expected_ranges, digests)] and
                all(re.fullmatch("[0-9a-f]{64}", d) for d in digests), f"Signer mismatch: {task}")
        for name, sha in parts.items():
            part = observed["parts"][name]
            split = None if name == "base.apk" else name[6:-4]
            require((name == "base.apk" or re.fullmatch(r"split_[A-Za-z0-9_.]+\.apk", name)) and
                    re.fullmatch("[0-9a-f]{64}", sha) and part == {"sha256": sha, "split": split, "signers": signers},
                    f"Split identity mismatch: {task} {name}")
        if len(digests) == 2:
            chains = observed.get("lineages", {})
            require(set(chains) == set(parts), f"Missing split signing lineage: {task}")
            for chain in chains.values():
                verify_chain(chain, signers)
                require(chain == chains["base.apk"], f"Split signing lineage mismatch: {task}")
        else:
            require("lineages" not in observed, f"Unexpected signing lineage: {task}")
        evidence = row.get("publisherEvidence")
        if task in SOURCES:
            host = SOURCES[task]
            statement = evidence_by_task[task]
            declared = statement["declared"]
            sha = statement["responseSha256"]
            require(isinstance(statement.get("checkedUtc"), str) and
                    re.fullmatch(r"\d{4}-\d{2}-\d{2}", statement["checkedUtc"]), "Missing publisher date")
            require(statement["package"] == row["package"] and statement["relation"] == RELATION and
                    statement["host"] == host and re.fullmatch("[a-f0-9]{64}", sha) and
                    responses_by_host.setdefault(host, sha) == sha and
                    declared == sorted(set(declared)) and all(re.fullmatch("[a-f0-9]{64}", d) for d in declared),
                    f"Publisher statement mismatch: {task}")
            if responses is not None:
                raw = (responses / (host + ".json")).read_bytes()
                require(dict(extract_statement(raw, row["package"]), host=host,
                             checkedUtc=statement["checkedUtc"]) == statement,
                        f"Publisher snapshot mismatch: {task}")
            matched = [d for d in digests if d in declared]
            require(matched and evidence == dict(url="https://" + host + "/.well-known/assetlinks.json",
                    relation=RELATION, checkedUtc=statement["checkedUtc"], matchingDigests=matched),
                    f"Publisher source mismatch: {task}")
            if len(digests) == 2:
                require(chains["base.apk"][0] in matched, f"Unanchored signing lineage: {task}")
            verified = matched == digests
        else:
            require(evidence is None, f"Unexpected publisher evidence: {task}")
            stock = baseline.get(row["package"])
            verified = stock is not None
            if stock:
                require([stock["signer"]] == digests and all(stock[k] == row[k] for k in
                        ("versionCode", "versionName", "parts")), f"Stock input mismatch: {task}")
        require(row["publisherBaseline"] == ("PASS" if verified else "UNVERIFIED"),
                f"Unsupported publisher status: {task}")
        if task in LAUNCHES:
            verify_launch(root, row)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk_directory", type=Path)
    parser.add_argument("build_tools", type=Path)
    parser.add_argument("--responses", type=Path, help="Thư mục chứa phản hồi HTTPS theo tên miền.json")
    args = parser.parse_args()
    verify(ROOT, args.responses)
    rows = read(ROOT, PORTFOLIO + "local-inputs.json")
    for row, expected in zip(rows, read(ROOT, REPORT), strict=True):
        require(inspect(row, args.apk_directory, args.build_tools) == expected,
                f"APK observation mismatch: {row['task']}")
        print("PASS", row["task"], len(row["parts"]), flush=True)
