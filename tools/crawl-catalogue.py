#!/usr/bin/env python3
"""Recheck the Maeda Studio catalogue and its known secondary applet pages."""

from concurrent.futures import ThreadPoolExecutor
from hashlib import sha256
from html.parser import HTMLParser
import json
from pathlib import Path
import re
from urllib.error import HTTPError
from urllib.parse import parse_qs, urljoin, urlsplit
from urllib.request import urlopen

ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / '.build' / 'catalogue'
SITE = 'https://maedastudio.com/'
CATALOGUE = urljoin(SITE, 'oldindex.php?category=all')
SEED = urljoin(SITE, '1997/cal3/index.php?category=all&next=exists&prev=exists&this=flora_calendar')


class Markup(HTMLParser):
    def __init__(self, data):
        super().__init__()
        self.tags = []
        self.feed(data.decode('latin-1'))

    def handle_starttag(self, name, attrs):
        self.tags.append((name, dict(attrs)))


def fetch(url):
    try:
        with urlopen(url, timeout=15) as response:
            return response.status, response.geturl(), response.read()
    except HTTPError as error:
        return error.code, error.geturl(), b''
    except OSError:
        return None, url, b''


def inspect(task):
    artwork, url = task
    status, effective, data = fetch(url)
    record = {'id': artwork, 'url': url, 'effective_url': effective, 'status': status}
    if status != 200:
        return record

    (OUTPUT / f'{artwork}.html').write_bytes(data)
    html = data.decode('latin-1')
    markup = Markup(data)
    title = re.search(r'<title[^>]*>\s*(.*?)\s*</title\s*>', html, re.I | re.S)
    declarations = [attrs for name, attrs in markup.tags
                    if name == 'applet' or (name in ('object', 'embed') and
                                           re.search(r'java|classid|\.jar', str(attrs), re.I))]
    links = [urljoin(effective, attrs[key]) for name, attrs in markup.tags for key in ('href', 'src')
             if attrs.get(key) and (name in ('iframe', 'frame') or
                                   re.search(r'\b(?:applets?|java|interactive|play|demo|\.jar|\.zip|\.class)\b',
                                             attrs[key], re.I))]
    record.update(sha256=sha256(data).hexdigest(), title=title[1] if title else None,
                  applets=declarations, related=links)
    return record


def main():
    OUTPUT.mkdir(parents=True, exist_ok=True)
    status, _, catalogue = fetch(CATALOGUE)
    if status != 200:
        raise SystemExit(f'Catalogue request returned {status}')
    (OUTPUT / 'catalogue.html').write_bytes(catalogue)
    items = {}
    for tag, attrs in Markup(catalogue).tags:
        if tag != 'a' or not attrs.get('href'):
            continue
        url = urljoin(CATALOGUE, attrs['href'])
        address = urlsplit(url)
        query = parse_qs(address.query)
        if address.netloc == 'maedastudio.com' and 'this' in query:
            items[query['this'][0]] = url

    items['flora-seed'] = SEED
    for direction in ('prev', 'next'):
        items[f'flora-{direction}'] = urljoin(SITE, f'redirect.php?this=flora_calendar&category=all&dir={direction}')
    items['symmetry'] = urljoin(SITE, '1999/oneline/symmetry/index.html')
    items['cyberpoinsettia-pickup'] = urljoin(SITE, '1997/javacard3/pickup.html')
    with ThreadPoolExecutor(max_workers=8) as pool:
        records = list(pool.map(inspect, items.items()))
    (OUTPUT / 'index.json').write_text(json.dumps(records, indent=2) + '\n')
    declared = [record for record in records if record['id'] != 'flora-seed' and record.get('applets')]
    print(f'{len(declared)} applet entries from {len(records)} page requests')


if __name__ == '__main__':
    main()
