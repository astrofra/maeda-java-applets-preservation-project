#!/usr/bin/env python3
"""Recover only page dependencies explicitly referenced by the preserved HTML."""
import hashlib
import json
from pathlib import Path
from recover import ROOT, fetch

records = []
for name, remote, kind in [('main.css', '/main.css', 'css'),
                           ('bannerb.gif', '/common/bannerb.gif', 'gif'),
                           ('black.gif', '/black.gif', 'gif')]:
    local = 'archive/assets/page/' + name
    url = 'https://maedastudio.com' + remote
    try:
        fetch(url, local, 'archive/pages/index.html stylesheet/image reference', kind)
        data = (ROOT / local).read_bytes()
        if kind == 'css' and (b'<html' in data.lower() or b'{' not in data):
            raise ValueError('Unexpected stylesheet contents')
        records.append(dict(url=url, local_path=local, recovered=True,
                            sha256=hashlib.sha256(data).hexdigest()))
        print('Recovered:', local)
    except RuntimeError as error:
        if name != 'black.gif':
            raise
        records.append(dict(url=url, recovered=False, error=str(error),
                            evidence='evidence/black.gif.http.log',
                            replacement='125 by 1 logical pixel CSS spacer, not an original image'))
        print('Decorative spacer unavailable; retain failed response and reproduce its size in CSS.')
(ROOT / 'evidence/page-recovery.json').write_text(json.dumps(records, indent=2) + '\n')
