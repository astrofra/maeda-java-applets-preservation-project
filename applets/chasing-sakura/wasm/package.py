#!/usr/bin/env python3
"""Adapt a copy of the historical HTML and assemble the self-contained upload ZIP."""
import hashlib
import json
from pathlib import Path
import re
import shutil
import subprocess
import tempfile
import zipfile

ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / 'dist/wasm'

def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()

def adapted_html():
    html = (ROOT / 'archive/pages/page.html').read_text(encoding='latin-1')
    html, count = re.subn(r'<APPLET\b.*?</APPLET>', '''<!-- Adaptation; unchanged source: original-page.html. -->
           <span class="game-surface">
             <canvas id="canvas" width="300" height="400" tabindex="0"
               aria-label="Chasing Sakura by John Maeda. Click START and move over the petals.">
               Chasing Sakura requires JavaScript and WebAssembly.
             </canvas>
             <span id="game-status" role="status" aria-live="polite">Loading Chasing Sakura...</span>
           </span>
           <noscript>Enable JavaScript to play Chasing Sakura.</noscript>''', html, flags=re.I | re.S)
    if count != 1:
        raise ValueError('Expected one original applet')
    html = html.replace('href="/main.css"', 'href="page-assets/main.css"')
    html = html.replace('SRC="/common/bannerw.gif"', 'SRC="page-assets/bannerw.gif"')
    html, count = re.subn(r'<IMG SRC="/white.gif"[^>]*>',
                         '<span class="page-spacer" aria-hidden="true"></span>', html)
    if count != 2:
        raise ValueError('Expected two unavailable decorative spacers')
    html = re.sub(r'(?i)(href=")(/(?:index|redirect)\.php[^\"]*)',
                  r'\1https://maedastudio.com\2', html)
    html = html.replace('onClick = "document.game2.togglesnd()"', 'id="sound" aria-pressed="false" disabled')
    html = html.replace('onClick="document.game2.gamerestart()"', 'id="new-game" disabled')
    html, count = re.subn(r'<h3><em>From Mac OS X, Java.*?</em></h3>',
        '<h3><em>Click START to play. On a touch screen, tap START, then sweep with one finger. '
        'Click sound to enable audio; use new game to restart. '
        'The game pauses when you leave this window or hide the tab. '
        '<a href="original-page.html">Original page</a>.</em></h3>', html, flags=re.S)
    if count != 1:
        raise ValueError('Expected historical Java advice')
    html = html.replace('</HEAD>', '<link rel="stylesheet" href="sakura.css">\n'
                        '<link rel="icon" href="data:,">\n</HEAD>')
    html = html.replace('</BODY>', '<script type="module" src="bootstrap.js"></script>\n</BODY>')
    return html.encode('latin-1')

def main():
    originals = [json.loads(line) for line in (ROOT / 'archive/manifest.jsonl').read_text().splitlines()]
    resources = json.loads((ROOT / 'evidence/runtime-assets.json').read_text())
    for item in originals:
        if item['local_path'] and sha(ROOT / item['local_path']) != item['sha256']:
            raise ValueError('Original hash mismatch: ' + item['local_path'])
    for item in resources:
        if sha(ROOT / item['path']) != item['sha256']:
            raise ValueError('Resource hash mismatch: ' + item['path'])
    OUTPUT.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix='sakura-package-', dir=OUTPUT) as scratch:
        site = Path(scratch) / 'chasing-sakura'
        site.mkdir()
        (site / 'index.html').write_bytes(adapted_html())
        shutil.copy2(ROOT / 'archive/pages/page.html', site / 'original-page.html')
        shutil.copytree(ROOT / 'desktop/assets', site / 'assets')
        (site / 'page-assets').mkdir()
        for name in ('main.css', 'bannerw.gif'):
            shutil.copy2(ROOT / 'archive/pages' / name, site / 'page-assets' / name)
        for name in ('sakura.js', 'sakura.wasm'):
            shutil.copy2(ROOT / 'wasm/build' / name, site / name)
        for name in ('bootstrap.js', 'sakura.css'):
            shutil.copy2(ROOT / 'wasm/web' / name, site / name)
        shutil.copytree(ROOT / 'wasm/licenses', site / 'licenses')
        shutil.copy2(ROOT / 'native-sdl2/vendor/stb/LICENSE', site / 'licenses/STB.txt')
        shutil.copy2(ROOT / 'wasm/UPLOAD.txt', site / 'UPLOAD.txt')
        provenance = dict(originals=originals, runtime_assets=resources,
            adaptations=['Applet replaced by a 300 x 400 canvas and loading/error message',
                         'Original CSS and banner unchanged; historical navigation made absolute',
                         'Unavailable white.gif decorative spacers replaced by CSS',
                         'Java advice replaced by browser controls; original advice retained in original-page.html',
                         'Original sound/new game buttons connected to WASM',
                         'Shared 10 ms simulation; 250 ms catch-up limit; pause on blur/hidden',
                         'PNG tables exported losslessly from the class; seven original AU files unchanged'])
        (site / 'provenance.json').write_text(json.dumps(provenance, indent=2) + '\n')
        patterns = [('native-sdl2/src', '*'), ('wasm/src', '*'), ('wasm/web', '*'),
                    ('native-sdl2/vendor/stb', '*'), ('desktop/assets', '**/*'),
                    ('archive/pages', '*'), ('archive', 'manifest.jsonl'),
                    ('evidence', 'runtime-assets.json'), ('wasm', 'CMakeLists.txt'),
                    ('wasm', '*.sh'), ('wasm', '*.py'), ('wasm', 'UPLOAD.txt'),
                    ('wasm/licenses', '*'), ('', '*-wasm.sh')]
        build = dict(emscripten=subprocess.check_output(['emcc', '--version'], text=True).splitlines()[0],
                     language='C++11', sdl='2.32.8', stb='2.30', logical_size=[300, 400],
                     renderer='SDL2 software / Canvas 2D; no WebGL, threads, Asyncify or COOP/COEP',
                     source_base_commit=subprocess.check_output(['git', '-C', str(ROOT), 'rev-parse', 'HEAD'], text=True).strip(),
                     source_identity_note='Base commit plus exact hashes of compilation and packaging inputs',
                     sources_sha256={str(p.relative_to(ROOT)): sha(p)
                        for folder, pattern in patterns
                        for p in sorted((ROOT / folder).glob(pattern)) if p.is_file()})
        (site / 'build-info.json').write_text(json.dumps(build, indent=2) + '\n')
        (site / 'SHA256SUMS').write_text(''.join(f'{sha(p)}  {p.relative_to(site).as_posix()}\n'
            for p in sorted(site.rglob('*')) if p.is_file()))
        archive = Path(scratch) / 'chasing-sakura.zip'
        with zipfile.ZipFile(archive, 'w', zipfile.ZIP_DEFLATED, compresslevel=9) as out:
            for p in sorted(site.rglob('*')):
                if p.is_file():
                    info = zipfile.ZipInfo(p.relative_to(site).as_posix(), (2026, 10, 1, 0, 0, 0))
                    info.compress_type = zipfile.ZIP_DEFLATED
                    info.external_attr = 0o100644 << 16
                    out.writestr(info, p.read_bytes())
        destination = OUTPUT / site.name
        if destination.exists():
            shutil.rmtree(destination)
        shutil.move(str(site), destination)
        archive.replace(OUTPUT / archive.name)
        (OUTPUT / 'chasing-sakura.zip.sha256').write_text(f'{sha(OUTPUT / archive.name)}  {archive.name}\n')
    print(f'Upload directory: {destination}\nZIP: {OUTPUT / "chasing-sakura.zip"}')

if __name__ == '__main__':
    main()
