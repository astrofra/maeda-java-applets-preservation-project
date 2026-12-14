#!/usr/bin/env python3
"""Recover an explicit evidence-backed URL with wget and record provenance."""
import argparse
import datetime
import hashlib
import json
from pathlib import Path
import re
import subprocess

p = argparse.ArgumentParser()
p.add_argument('url')
p.add_argument('path', type=Path)
p.add_argument('discovered_from')
a = p.parse_args()
a.path.parent.mkdir(parents=True, exist_ok=True)
if a.path.exists():
    raise SystemExit(f'Refusing to overwrite {a.path}')
part = a.path.with_name(a.path.name + '.part')
log = Path('evidence/http') / (a.path.name + '.log')
log.parent.mkdir(parents=True, exist_ok=True)
when = datetime.datetime.now(datetime.timezone.utc).isoformat()
with log.open('w') as stream:
    result = subprocess.run(['wget', '--server-response', '--timeout=20', '--tries=2', '-O', str(part), a.url], stderr=stream)
response = log.read_text()
statuses = re.findall(r'HTTP/\S+ (\d+)', response)
redirects = re.findall(r'^Location: (\S+)', response, re.M)
data = part.read_bytes() if part.exists() else b''
kind = subprocess.run(['file', '-b', str(part)], capture_output=True, text=True).stdout.strip()
valid = result.returncode == 0 and bool(data)
if a.path.suffix == '.class':
    valid = valid and data.startswith(bytes.fromhex('cafebabe'))
if a.path.suffix == '.gif':
    valid = valid and data[:6] in (b'GIF87a', b'GIF89a')
if a.path.suffix == '.au':
    valid = valid and data.startswith(b'.snd')
entry = dict(requested_url=a.url, effective_url=redirects[-1] if redirects else a.url,
             retrieved_at_utc=when, local_path=str(a.path) if valid else None,
             http_status=int(statuses[-1]) if statuses else None,
             detected_type=kind, discovered_from=a.discovered_from,
             validation='download and format validated; see inventory for structural validation' if valid else 'failed',
             response_log=str(log))
if valid:
    part.rename(a.path)
    entry.update(sha256=hashlib.sha256(data).hexdigest(), bytes=len(data))
else:
    part.unlink(missing_ok=True)
with Path('archive/manifest.jsonl').open('a') as stream:
    stream.write(json.dumps(entry) + '\n')
print(json.dumps(entry))
raise SystemExit(0 if valid else 1)
