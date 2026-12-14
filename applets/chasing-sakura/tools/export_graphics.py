#!/usr/bin/env python3
"""Losslessly export the recovered class's embedded bitmap tables (requires Pillow)."""
import ast
from pathlib import Path
import re
from PIL import Image

root = Path(__file__).resolve().parents[1]
text = (root / 'source/cfr/game2panel.java').read_text()
out = root / 'desktop/assets/graphics'
out.mkdir(parents=True, exist_ok=True)

def chars(name):
    data = re.search(r'char\[\] ' + name + r' = new char\[\]\{(.*?)\};', text).group(1)
    return [ord(ast.literal_eval(v)) for v in re.findall(r"'(?:\\.|[^'\\])*'", data)]

def save(name, data, size):
    assert len(data) == size[0] * size[1], (name, len(data))
    im = Image.new('L', size)
    im.putdata(data)
    im.save(out / name)
    assert list(Image.open(out / name).getdata()) == data
    print(name, size, 'lossless round trip')

font = [255 if b & (1 << bit) else 0 for b in chars('ffchars') for bit in range(7, -1, -1)][:1505]
save('font.png', font, (215, 7))
save('john-maeda.png', [255 * b for b in chars('jmarr')], (52, 10))
src = iter(chars('shischars'))
logo = []
for n in src:
    logo.extend([next(src)] if n == 1 else [0] * n)
save('shiseido.png', logo, (65, 12))
