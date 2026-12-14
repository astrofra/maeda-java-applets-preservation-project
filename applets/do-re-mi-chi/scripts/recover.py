#!/usr/bin/env python3
"""Recover the explicitly identified original files; never overwrite an archive.

Requires wget. The two inspect_* scripts were copied unchanged from the
reactivate-maeda-java skill on 2026-10-01.
"""
import concurrent.futures
from datetime import datetime, timezone
from email.utils import parsedate_to_datetime
import hashlib
import json
from pathlib import Path
import re
import struct
import subprocess
from urllib.parse import urljoin

from inspect_classes import inspect_class

ROOT = Path(__file__).resolve().parents[1]
BASE = "http://www.maedastudio.com/1998/shisgame1/"
PAGE = "https://maedastudio.com/1998/shisgame1/index.php?category=all&next=exists&prev=exists&this=do_re_mi-chi"
NOTES = ([f"{i}a.au" for i in range(1, 13)]
         + [f"{i}b.au" for i in range(1, 9)]
         + [f"x{i}.au" for i in range(1, 14)])


def validate(path, data):
    if path.endswith(".class"):
        info = inspect_class(data, path)
        assert info["name"] == Path(path).stem, "Wrong internal class name"
        return "java-class", {"class_version": f'{info["major_version"]}.{info["minor_version"]}'}
    if path.endswith(".au"):
        magic, offset, length, encoding, rate, channels = struct.unpack(">6I", data[:24])
        assert magic == 0x2e736e64 and 24 <= offset <= len(data), "Invalid AU header"
        assert length == 0xffffffff or len(data) >= offset + length, "Truncated AU"
        assert encoding in (1, 2, 3, 4, 5, 6, 7, 27) and rate > 0 and channels > 0
        return "sun-au", {"encoding": encoding, "sample_rate": rate, "channels": channels}
    assert b'<APPLET CODE="game1.class"' in data, "Unexpected HTML"
    return "html", {}


def retrieve(spec):
    url, relative, source = spec
    path = ROOT / relative
    log = ROOT / "evidence" / (path.stem + ".http.log")
    if path.suffix == ".au":
        log = ROOT / "evidence/http" / (path.name + ".log")
    path.parent.mkdir(parents=True, exist_ok=True)
    log.parent.mkdir(parents=True, exist_ok=True)
    record = {"requested_url": url, "local_path": relative, "discovered_from": source}
    part = path.with_suffix(path.suffix + ".part")
    try:
        if not path.exists():
            with log.open("wb") as out:
                result = subprocess.run(["wget", "--server-response", "--timeout=20", "--tries=2",
                                         "-O", str(part), url], stderr=out, stdout=subprocess.DEVNULL)
            if result.returncode:
                raise ValueError(f"wget exit {result.returncode}; see {log.relative_to(ROOT)}")
            detected, extra = validate(relative, part.read_bytes())
            part.rename(path)
        data = path.read_bytes()
        detected, extra = validate(relative, data)
        record.update(sha256=hashlib.sha256(data).hexdigest(), bytes=len(data),
                      detected_type=detected, validation="structure-checked", **extra)
    except Exception as error:
        record.update(validation="failed", error=str(error))
        part.unlink(missing_ok=True)
    text = log.read_text() if log.exists() else ""
    urls = re.findall(r"^--[^\n]+--  (https?://[^\n]+)", text, re.M)
    statuses = re.findall(r"HTTP/\S+ (\d{3})", text)
    dates = re.findall(r"^  Date: (.+)$", text, re.M)
    record.update(effective_url=urls[-1] if urls else url,
                  http_status=int(statuses[-1]) if statuses else None,
                  retrieved_at_utc=parsedate_to_datetime(dates[-1]).isoformat() if dates else None,
                  http_log=str(log.relative_to(ROOT)))
    print(f'{record["validation"]}: {relative}', flush=True)
    return record


def main():
    specs = [(PAGE, "archive/pages/index.html", "User-supplied URL")]
    specs += [(urljoin(BASE, name + ".class"), f"archive/classes/{name}.class", source)
              for name, source in [("game1", "archive/pages/index.html: applet CODE/CODEBASE"),
                                   ("game1panel", "game1.class: constant pool"),
                                   ("IdlePanel3", "game1panel.class: superclass")]]
    specs += [(urljoin(BASE, "aunotes4/" + name), "archive/assets/aunotes4/" + name,
               "game1panel.loadsnds: 12 a + 8 b + 13 x notes") for name in NOTES]
    specs += [(urljoin(BASE, "aunotes4/" + name), "archive/assets/aunotes4/" + name,
               "evidence/audio-directory.html: additional notes, used as reconstruction references")
              for name in ("9b.au", "10b.au", "11b.au")]
    manifest = ROOT / "archive/manifest.jsonl"
    prior = {r["local_path"]: r for r in map(json.loads, manifest.read_text().splitlines())} if manifest.exists() else {}
    # Revalidation is local on subsequent runs; preserve the acquisition metadata.
    def recover_once(spec):
        previous = prior.get(spec[1])
        # No repeated 404 requests. Remove the failed manifest entry explicitly to retry.
        if previous and previous.get("validation") == "failed":
            return previous
        return retrieve(spec)
    with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
        records = list(pool.map(recover_once, specs))
    with manifest.open("w") as out:
        for record in records:
            if record.get("sha256") and record.get("sha256") == prior.get(record["local_path"], {}).get("sha256"):
                record = prior[record["local_path"]]
            out.write(json.dumps(record, ensure_ascii=False) + "\n")
    return int(any(r["validation"] == "failed" for r in records))


if __name__ == "__main__":
    raise SystemExit(main())
