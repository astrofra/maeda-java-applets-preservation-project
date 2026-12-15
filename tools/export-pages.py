#!/usr/bin/env python3
"""Copy the built WebAssembly gallery to the GitHub Pages source folder."""

from pathlib import Path
import shutil

ROOT = Path(__file__).resolve().parents[1]
SITE = ROOT / 'dist' / 'wasm' / 'site'
DOCS = ROOT / 'docs'


def main():
    if not (SITE / 'index.html').is_file() or not (SITE / 'SHA256SUMS').is_file():
        raise SystemExit('Build the gallery first with ./tools/build-wasm.sh.')

    shutil.copytree(SITE, DOCS, dirs_exist_ok=True)
    (DOCS / '.nojekyll').touch(exist_ok=True)
    print(f'GitHub Pages export available at {DOCS / "index.html"}')


if __name__ == '__main__':
    main()
