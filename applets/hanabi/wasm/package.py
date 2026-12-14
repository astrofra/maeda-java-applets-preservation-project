#!/usr/bin/env python3
"""Assemble a self-contained static site from the preserved page and built WASM."""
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
    html = (ROOT / 'archive/pages/index.html').read_text(encoding='latin-1')
    html, count = re.subn(r'<APPLET\b.*?</APPLET>', '''<!-- Playable adaptation; unchanged source: original-page.html. -->
           <span class="game-surface">
             <canvas id="canvas" width="400" height="420" tabindex="0"
               aria-label="Hanabi Calendar by John Maeda. Click or tap a date to launch a firework.">
               Hanabi requires JavaScript and WebAssembly.
             </canvas>
             <span id="game-status" role="status" aria-live="polite">Loading Hanabi...</span>
           </span>
           <noscript>Enable JavaScript to play Hanabi.</noscript>''', html, flags=re.I | re.S)
    if count != 1:
        raise ValueError('Expected one archived applet')
    html = html.replace('href="/main.css"', 'href="page-assets/main.css"')
    html = html.replace('SRC="/common/bannerb.gif"', 'SRC="page-assets/bannerb.gif"')
    html, count = re.subn(r'<IMG SRC="/black.gif"[^>]*>',
                         '<span class="page-spacer" aria-hidden="true"></span>', html)
    if count != 2:
        raise ValueError('Expected two historical spacers')
    html = re.sub(r'(?i)(href=")(/(?:index|redirect)\.php[^\"]*)',
                  r'\1https://maedastudio.com\2', html)
    old_note = ('From Mac OS X, Java works best in the Safari browser. As the Java is old, '
                'you may need to kick your browser a few times to get it to work.')
    if old_note not in html:
        raise ValueError('Archived Java execution note changed')
    html = html.replace(old_note, 'Click or tap a date, or hover the flame over it for half a second. '
                        'The calendar uses your local date. '
                        '<a href="original-page.html" download>Original HTML</a>.')
    html = html.replace('</HEAD>', '<link rel="stylesheet" href="hanabi.css">\n'
                        '<link rel="icon" href="data:,">\n</HEAD>')
    html = html.replace('</BODY>', '<script type="module" src="bootstrap.js"></script>\n</BODY>')
    return html.encode('latin-1')

def main():
    OUTPUT.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix='hanabi-package-', dir=OUTPUT) as scratch:
        site = Path(scratch) / 'hanabi'
        site.mkdir()
        (site / 'index.html').write_bytes(adapted_html())
        shutil.copy2(ROOT / 'archive/pages/index.html', site / 'original-page.html')
        shutil.copytree(ROOT / 'native-sdl2/assets', site / 'assets')
        shutil.copytree(ROOT / 'archive/assets/page', site / 'page-assets')
        for name in ('hanabi.js', 'hanabi.wasm'):
            shutil.copy2(ROOT / 'wasm/build' / name, site / name)
        for name in ('bootstrap.js', 'hanabi.css'):
            shutil.copy2(ROOT / 'wasm/web' / name, site / name)
        shutil.copytree(ROOT / 'wasm/licenses', site / 'licenses')
        shutil.copy2(ROOT / 'native-sdl2/vendor/stb/LICENSE', site / 'licenses/STB.txt')
        shutil.copy2(ROOT / 'wasm/UPLOAD.txt', site / 'UPLOAD.txt')
        originals = [json.loads(line) for line in (ROOT / 'archive/manifest.jsonl').read_text().splitlines()]
        for item in originals:
            if sha(ROOT / item['local_path']) != item['sha256']:
                raise ValueError('Original hash mismatch: ' + item['local_path'])
        provenance = dict(originals=originals,
                          native_resources=json.loads((ROOT / 'evidence/native-assets.json').read_text()),
                          adaptations=['Applet replaced by 400x420 canvas with loading/error status',
                                       'Original CSS/banner unchanged; historical navigation links made absolute',
                                       'Missing black.gif decorative spacers replaced by CSS; see repository evidence/page-recovery.json',
                                       'Java execution advice replaced by current browser controls and original HTML download',
                                       'All fourteen original GIFs loaded as external files; modern AWT numeral atlas retained'])
        (site / 'provenance.json').write_text(json.dumps(provenance, indent=2) + '\n')
        build = dict(emscripten=subprocess.check_output(['emcc', '--version'], text=True).splitlines()[0],
                     language='C++11', sdl='2.32.8', stb='2.30', logical_size=[400, 420],
                     simulation_step_ms=5, maximum_catch_up_gap_ms=250,
                     renderer='SDL2 software / Canvas 2D; no WebGL context, threads, Asyncify or COOP/COEP',
                     source_base_commit=subprocess.check_output(['git', '-C', str(ROOT), 'rev-parse', 'HEAD'], text=True).strip(),
                     source_identity_note='Base commit plus exact SHA-256 of compilation and packaging inputs',
                     sources_sha256={str(p.relative_to(ROOT)): sha(p)
                        for folder, pattern in [('native-sdl2/src', '*'), ('wasm/src', '*'), ('wasm/web', '*'),
                                                ('native-sdl2/vendor/stb', '*'), ('native-sdl2/assets', '**/*'),
                                                ('wasm', 'CMakeLists.txt'), ('wasm', '*.sh'), ('wasm', '*.py'),
                                                ('wasm', 'UPLOAD.txt'), ('wasm/licenses', '*'),
                                                ('archive/pages', '*.html'), ('archive/assets/page', '*'),
                                                ('', '*-wasm.sh')]
                        for p in sorted((ROOT / folder).glob(pattern)) if p.is_file()})
        (site / 'build-info.json').write_text(json.dumps(build, indent=2) + '\n')
        (site / 'SHA256SUMS').write_text(''.join(
            f'{sha(p)}  {p.relative_to(site).as_posix()}\n'
            for p in sorted(site.rglob('*')) if p.is_file()))
        archive = Path(scratch) / 'hanabi.zip'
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
        (OUTPUT / 'hanabi.zip.sha256').write_text(f'{sha(OUTPUT / archive.name)}  {archive.name}\n')
    print(f'Upload directory: {destination}\nZIP: {OUTPUT / "hanabi.zip"}')

if __name__ == '__main__':
    main()
