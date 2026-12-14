#!/usr/bin/env python3
"""Compare extracted Java/SDL Jeans canvases after running verify-delivery.cjs."""

from pathlib import Path
import os
import subprocess
import sys

from PIL import Image, ImageChops

ROOT = Path(__file__).resolve().parents[2]
FIXTURE = ROOT / '.build/java-reference/jeans-original'
FIXTURE.mkdir(parents=True, exist_ok=True)
subprocess.run(['javac', '--release', '21', '-d', str(FIXTURE),
                str(Path(__file__).with_name('JeansReference.java'))], check=True)
archive = ROOT / 'applets/jeans/archive/classes'
classpath = str(FIXTURE) + os.pathsep + str(archive)
subprocess.run(['java', '-Djava.awt.headless=false', '-cp', classpath,
                'JeansReference', str(FIXTURE)], check=True)

for browser in sys.argv[1:] or ['chromium']:
    for phase in ('initial', 'pressed'):
        name = f'jeans-seeded-{phase}.png'
        with Image.open(FIXTURE / name) as reference, Image.open(ROOT / '.build/browser' / browser / name) as port:
            if reference.size != port.size or ImageChops.difference(reference.convert('RGB'), port.convert('RGB')).getbbox():
                raise SystemExit(f'{browser}: {phase} differs from archived bytecode')
        print(f'{browser}: {phase} is pixel-identical to archived levi.class')
