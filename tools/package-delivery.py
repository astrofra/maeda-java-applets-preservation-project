#!/usr/bin/env python3
"""Assemble upload pages only for the C++11/SDL2 ports included in the release."""

import hashlib
from html import escape
import json
from pathlib import Path
import re
import shutil
import subprocess
import tempfile
import zipfile

ROOT = Path(__file__).resolve().parents[1]
APPLETS = ROOT / 'applets'
OUTPUT = ROOT / 'dist' / 'wasm'
GALLERY = ROOT / 'gallery'
GALLERY_ORDER = (
    'orbit', 'line', 'flora-calendar', 'hanabi', 'umiaki', 'do-re-mi-chi',
    'chasing-sakura', 'rapid-roulette', 'sony3', 'jeans', 'symmetry',
    'snow', 'imda', 'number-racer',
)
ORIGINAL_PORTS = {
    'chasing-sakura': 'Chasing Sakura',
    'flora-calendar': 'Calendar #3 “Flora”',
    'hanabi': 'Calendar #4 “Hanabi”',
    'rapid-roulette': 'Rapid Roulette',
}
DO_RE_MI = APPLETS / 'do-re-mi-chi'
DO_RE_MI_RESOURCES = {
    path.relative_to(DO_RE_MI / 'archive/assets').as_posix(): path
    for path in (DO_RE_MI / 'archive/assets/aunotes4').glob('*.au')
}
DO_RE_MI_RESOURCES.update({
    'reconstructed/' + path.relative_to(DO_RE_MI / 'reconstruction/audio').as_posix(): path
    for path in (DO_RE_MI / 'reconstruction/audio/aunotes4').glob('*.wav')
})
NEW_PORTS = {
    'symmetry': ('Symmetry for Oneline.com', 400, 400, tuple(f'arrow{i}.gif' for i in range(8))),
    'sony3': ('Sony Online', 400, 400, ('Arimo.ttf',)),
    'umiaki': ('Calendar #5 “Umi/Aki”', 400, 400, ('Arimo.ttf', 'ims/maeda.gif', 'ims/shiseido.gif',
                                              *(f'ims/m{i}.gif' for i in range(12)))),
    'do-re-mi-chi': ('do re mi-chi', 500, 250, ('Arimo.ttf', *sorted(DO_RE_MI_RESOURCES))),
    'jeans': ('Jeans', 283, 190, ()),
    'orbit': ('Calendar #1 Cosmos (Orbit)', 400, 300, ('shiseido.gif', 'Arimo.ttf')),
    'line': ('Calendar #2 “Line”', 460, 400, ('shiseido.gif', 'maeda.gif', 'Arimo.ttf')),
    'snow': ('Calendar #6 “Snowflake”', 400, 400, ('Arimo.ttf', 'ims/maedaX.GIF',
                                                'ims/shiseidoX.GIF', *(f'ims/m{i}.GIF' for i in range(12)))),
    'imda': ('Graphic for IMDA', 640, 320, ('Arimo.ttf',)),
    'number-racer': ('Number Racer', 600, 320, ('Arimo.ttf',)),
}


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def files(root):
    return sorted(path for path in root.rglob('*') if path.is_file())


def checksums(folder, destination):
    destination.write_text(''.join(f'{digest(path)}  {path.relative_to(folder).as_posix()}\n'
                                   for path in files(folder) if path != destination))


def make_page(slug, title, width, height, assets, site):
    work = APPLETS / slug
    common = ROOT / 'ports' / 'sdl2'
    original = work / 'archive/pages/index.html'
    original_html = original.read_text(encoding='latin-1')
    shutil.copyfile(original, site / 'original-page.html')

    canvas = (f'<canvas id="canvas" width="{width}" height="{height}" tabindex="0" '
              f'aria-label="{escape(title)} by John Maeda" data-module="./{slug}.js" '
              f'data-assets="{escape(json.dumps(assets), quote=True)}"></canvas>\n'
              '<p id="artwork-status" role="status">Loading…</p>\n'
              '<noscript>Enable JavaScript to run this work.</noscript>')
    html, count = re.subn(r'<applet\b.*?</applet\s*>', lambda _: canvas, original_html, flags=re.I | re.S)
    if count != 1:
        raise ValueError(f'{slug}: expected one applet, found {count}')
    html = re.sub(r'<em>\s*From\s+Mac OS X,\s+Java works best.*?</em>',
                  '<em>Restored for modern browsers. <a href="original-page.html">Original page</a>.</em>',
                  html, flags=re.I | re.S)
    html = re.sub(r'(<meta[^>]+charset=)iso-8859-1', r'\1utf-8', html, flags=re.I)
    html = html.replace('href="/main.css"', 'href="page-assets/main.css"')
    html = re.sub(r'(src=")/common/(banner[wb]\.gif)', r'\1page-assets/\2', html, flags=re.I)
    html = re.sub(r'<img\s+src="/(white|black)\.gif"[^>]*>',
                  '<span class="original-spacer" aria-hidden="true"></span>', html, flags=re.I)
    if slug == 'do-re-mi-chi':
        html, replacements = re.subn(r'<input\b[^>]*onclick\s*=\s*"document\.game1\.(togglesnd|gamerestart)\(\)"[^>]*>',
            lambda match: ('<button type="button" data-command="1" aria-pressed="false">sound</button>'
                           if match[1] == 'togglesnd' else '<button type="button" data-command="2">new game</button>'),
            html, flags=re.I)
        if replacements != 2:
            raise ValueError(f'{slug}: expected both historical controls')
        shutil.copyfile(work / 'reconstruction/manifest.json', site / 'reconstructed-audio.json')
        html = html.replace('<p id="artwork-status"', '<p><a href="reconstructed-audio.json">Audio restoration record</a></p>\n<p id="artwork-status"')
    if slug == 'snow':
        shutil.copyfile(work / 'reconstruction/manifest.json', site / 'reconstructed-images.json')
        html = html.replace('<p id="artwork-status"', '<p><a href="reconstructed-images.json">Image restoration record</a></p>\n<p id="artwork-status"')
    if slug == 'number-racer':
        html, replacements = re.subn(r'<input\b[^>]*onclick\s*=\s*"document\.game3\.gamerestart\(\)"[^>]*>',
                                    '<button type="button" data-command="2">new game</button>', html, flags=re.I)
        if replacements != 1:
            raise ValueError(f'{slug}: expected the historical new game control')
    html = re.sub(r'(href=")/index\.php(\?category=all)?"', r'\1https://maedastudio.com/oldindex.php\2"',
                  html, flags=re.I)
    if slug == 'symmetry':
        html = html.replace('href="../index.php"', 'href="https://maedastudio.com/1999/oneline/index.php"')
    html = re.sub(r'(href=")(/redirect\.php[^\"]*)', r'\1https://maedastudio.com\2', html, flags=re.I)
    html = re.sub(r'</head>', '<link rel="stylesheet" href="web.css">\n'
                  '<link rel="icon" href="data:,">\n</head>', html, flags=re.I)
    html = re.sub(r'</body>', '<script type="module" src="web.mjs"></script>\n</body>', html, flags=re.I)
    (site / 'index.html').write_text(html, encoding='utf-8')

    (site / 'assets').mkdir()
    provenance = [{'file': 'original-page.html', 'origin': str(original.relative_to(ROOT)), 'sha256': digest(original)}]
    for asset in assets:
        source = common / asset if asset == 'Arimo.ttf' else work / 'archive/assets' / asset
        if slug == 'do-re-mi-chi' and asset in DO_RE_MI_RESOURCES:
            source = DO_RE_MI_RESOURCES[asset]
        if slug == 'snow' and not source.is_file():
            source = work / 'reconstruction/assets' / asset
        destination = site / 'assets' / asset
        destination.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(source, destination)
        provenance.append({'file': str(destination.relative_to(site)), 'origin': str(source.relative_to(ROOT)),
                           'sha256': digest(source)})
    (site / 'page-assets').mkdir()
    for source in files(ROOT / 'catalogue/resources'):
        if f'page-assets/{source.name}' in html:
            destination = site / 'page-assets' / source.name
            shutil.copyfile(source, destination)
            provenance.append({'file': str(destination.relative_to(site)), 'origin': str(source.relative_to(ROOT)),
                               'sha256': digest(source)})
    (site / 'provenance.json').write_text(json.dumps(provenance, indent=2) + '\n')
    for name in ('web.mjs', 'web.css'):
        shutil.copyfile(common / name, site / name)
    for name in (f'{slug}.js', f'{slug}.wasm'):
        shutil.copyfile(ROOT / '.build/sdl2-wasm' / name, site / name)
    shutil.copytree(APPLETS / 'flora/wasm/licenses', site / 'licenses')
    shutil.copyfile(common / 'licenses/FreeType.txt', site / 'licenses/FreeType.txt')
    shutil.copyfile(APPLETS / 'flora/native-sdl2/vendor/stb/LICENSE', site / 'licenses/STB.txt')
    if 'Arimo.ttf' in assets:
        shutil.copyfile(common / 'Arimo-OFL.txt', site / 'licenses/Arimo-OFL.txt')
    sources = files(common) + files(work / 'native-sdl2/src')
    (site / 'build-info.json').write_text(json.dumps({
        'language': 'C++11', 'emscripten': '4.0.23', 'SDL': '2.32.8', 'FreeType': '2.13.3',
        'logical_size': [width, height],
        'source_base_commit': subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip(),
        'sources_sha256': {path.relative_to(ROOT).as_posix(): digest(path) for path in sources},
    }, indent=2) + '\n')
    checksums(site, site / 'SHA256SUMS')


def make_gallery(site):
    titles = {**ORIGINAL_PORTS, **{slug: spec[0] for slug, spec in NEW_PORTS.items()}}
    if len(GALLERY_ORDER) != len(titles) or set(GALLERY_ORDER) != set(titles):
        raise ValueError('Gallery entries must cover each packaged artwork once')

    (site / 'screenshots').mkdir()
    tiles = []
    for slug in GALLERY_ORDER:
        name = f'{slug}.png'
        shutil.copyfile(GALLERY / 'screenshots' / name, site / 'screenshots' / name)
        tiles.append(f'''      <li>
        <a class="work" href="{slug}/">
          <span class="preview"><img src="screenshots/{name}" alt="" decoding="async"></span>
          <span class="caption">{escape(titles[slug])}<span class="arrow" aria-hidden="true">→</span></span>
        </a>
      </li>''')

    template = (GALLERY / 'index.html').read_text(encoding='utf-8')
    (site / 'index.html').write_text(template.replace('<!-- Artwork tiles -->', '\n'.join(tiles)), encoding='utf-8')
    shutil.copyfile(GALLERY / 'gallery.css', site / 'gallery.css')


def main():
    OUTPUT.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix='package-', dir=OUTPUT) as temporary:
        stage = Path(temporary)
        site = stage / 'site'
        site.mkdir()
        for slug in ORIGINAL_PORTS:
            project = 'flora' if slug == 'flora-calendar' else slug
            shutil.copytree(APPLETS / project / 'dist/wasm' / slug, site / slug)
        for slug, spec in NEW_PORTS.items():
            target = site / slug
            target.mkdir()
            make_page(slug, *spec, target)
        make_gallery(site)
        shutil.copyfile(ROOT / 'documentation/UPLOAD.txt', site / 'UPLOAD.txt')
        checksums(site, site / 'SHA256SUMS')
        archive = stage / 'maeda-studio-wasm.zip'
        with zipfile.ZipFile(archive, 'w', compression=zipfile.ZIP_DEFLATED, compresslevel=9) as output:
            for path in files(site):
                output.write(path, path.relative_to(site).as_posix())
        destination = OUTPUT / 'site'
        if destination.exists():
            shutil.rmtree(destination)
        site.replace(destination)
        archive.replace(OUTPUT / archive.name)
        (OUTPUT / (archive.name + '.sha256')).write_text(f'{digest(OUTPUT / archive.name)}  {archive.name}\n')
    print(OUTPUT / 'maeda-studio-wasm.zip')


if __name__ == '__main__':
    main()
