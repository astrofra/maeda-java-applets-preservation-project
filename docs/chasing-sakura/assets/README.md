# Runtime assets

`aunotes4sm/*.au` are byte-for-byte copies of the seven recovered original sounds
in `archive/assets/aunotes4sm/`. Provenance and SHA-256 hashes are recorded in
`archive/manifest.jsonl`. Java Sound decodes these original mu-law AU files.

`graphics/*.png` are lossless grayscale exports of bitmap tables embedded in the
original `game2panel.class`, as reconstructed by CFR:

| File | Size | Original table | Interpretation |
| --- | --- | --- | --- |
| `font.png` | 215 × 7 | `ffchars` | 1-bit font, MSB-first compressed bits; 255 is a set pixel |
| `john-maeda.png` | 52 × 10 | `jmarr` | signature mask; 255 is a set pixel |
| `shiseido.png` | 65 × 12 | `shischars` | original RLE-like grayscale intensities |

Reproduce the PNGs with `python3 tools/export_graphics.py` from the repository
root (Python and Pillow required only for this optional extraction). The renderer
uses the PNG samples in the original drawing and color-blending algorithms,
including the original signature rotation/clipping. The game compares pixel for
pixel with the original bytecode in the controlled comparison harness.

These files must remain separate from the application JAR. They are original
John Maeda / Shiseido artwork resources or documented lossless extractions;
no ownership or new license is asserted by the restoration.
