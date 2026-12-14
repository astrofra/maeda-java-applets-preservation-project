# Rapid Roulette resources

These files are faithful exports of the embedded data in John Maeda's recovered `game4panel.class`. They are conversions, not separately recovered historical media files.

Regenerate with `./tools/export-native-assets.sh` from the repository root (JDK 17+). The unchanged Java restoration decodes the embedded data, exports the PNGs, and checks that decoding each PNG reproduces every pixel exactly. Provenance and checksums are in `evidence/native-assets.json`.

- `shiseido.png`: original decoded 65 × 12 logo, opaque original background.
- `john-maeda.png`: original decoded 10 × 52 vertical signature, including its original positioning and background.
- `font.png`: 215 × 7 atlas of 43 five-column glyphs (`0` through `Z`), white foreground and transparent background. The port uses its alpha mask with the original text color and block/dotted drawing modes.
- `curved-numerals.txt`: ten rows, one per digit; five groups of `(angular offset, angular length)` pairs, each terminated by `-1`. Values are the original procedural arc commands, not raster replacements.

Copy the complete assets directory alongside the native binary. Assets remain separate from code and executables.
