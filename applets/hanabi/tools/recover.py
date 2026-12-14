#!/usr/bin/env python3
"""Recover explicitly discovered Hanabi files with wget; never execute classes."""
from email.utils import parsedate_to_datetime
import hashlib
import json
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
BASE = "http://www.maedastudio.com/1997/cal4/"
PAGE = "https://maedastudio.com/1997/cal4/index.php?category=all&next=exists&prev=exists&this=hanabi_calendar"


def fetch(url, local, discovered_from, kind):
    destination = ROOT / local
    log = ROOT / "evidence" / (destination.name + ".http.log")
    destination.parent.mkdir(parents=True, exist_ok=True)
    if not destination.exists():
        temporary = destination.with_name(destination.name + ".part")
        with log.open("w") as output:
            result = subprocess.run(["wget", "--server-response", "--timeout=20", "--tries=2",
                                     "-O", str(temporary), url], stderr=output)
        if result.returncode:
            temporary.unlink(missing_ok=True)
            raise RuntimeError(f"Download failed: {url}; see {log}")
        data = temporary.read_bytes()
        if kind == "class" and not data.startswith(bytes.fromhex("cafebabe")):
            temporary.unlink()
            raise RuntimeError(f"Not a Java class: {url}")
        if kind == "gif" and not data.startswith((b"GIF87a", b"GIF89a")):
            temporary.unlink()
            raise RuntimeError(f"Not a GIF: {url}")
        temporary.replace(destination)
    data = destination.read_bytes()
    # Existing files are recorded using their saved wget log, without downloading again.
    if not log.exists() and destination.name == "index.html":
        log = ROOT / "evidence/index.http.log"
    log_text = log.read_text()
    statuses = re.findall(r"HTTP/\S+ (\d+)", log_text)
    redirects = re.findall(r"Location: (\S+)", log_text)
    response_dates = re.findall(r"(?m)^\s+Date: (.+)$", log_text)
    modified_dates = re.findall(r"(?m)^\s+Last-Modified: (.+)$", log_text)
    record = dict(requested_url=url, effective_url=redirects[-1] if redirects else url,
                  retrieved_at_utc=parsedate_to_datetime(response_dates[-1]).isoformat(),
                  retrieved_time_basis="saved HTTP response Date (second precision)",
                  server_last_modified=modified_dates[-1] if modified_dates else None,
                  local_path=local, http_status=int(statuses[-1]),
                  sha256=hashlib.sha256(data).hexdigest(), bytes=len(data),
                  detected_type=kind, discovered_from=discovered_from,
                  validation="magic checked; see classes.json or assets.json for structural validation")
    manifest = ROOT / "archive/manifest.jsonl"
    records = [json.loads(line) for line in manifest.read_text().splitlines()] if manifest.exists() else []
    if not any(item["local_path"] == local for item in records):
        with manifest.open("a") as output:
            output.write(json.dumps(record, sort_keys=True) + "\n")


def inspect():
    result = subprocess.check_output([sys.executable, str(ROOT / "tools/inspect_classes.py"),
                                      "archive/classes"], cwd=ROOT, text=True)
    (ROOT / "evidence/classes.json").write_text(result)
    return json.loads(result)


def main():
    fetch(PAGE, "archive/pages/index.html", "user-supplied URL", "html")
    fetch(BASE + "calhanabi.class", "archive/classes/calhanabi.class", "archive/pages/index.html applet code", "class")
    attempted = {"calhanabi"}
    while True:
        report = inspect()
        if report["errors"]:
            raise RuntimeError(report["errors"])
        missing = report["unresolved_application_references"]
        if not missing:
            break
        for name in missing:
            if name in attempted:
                raise RuntimeError(f"Unresolved class after download: {name}")
            attempted.add(name)
            fetch(BASE + name + ".class", "archive/classes/" + name + ".class",
                  "class/descriptor references in evidence/classes.json", "class")
    print("Recovered classes:", ", ".join(report["defined_classes"]))
    for name in [f"m{i}.gif" for i in range(12)] + ["maeda.gif", "shiseido.gif"]:
        fetch(BASE + "ims/" + name, "archive/assets/ims/" + name,
              "cal3panel constructor; m0..m11, maeda, shiseido", "gif")


if __name__ == "__main__":
    main()
