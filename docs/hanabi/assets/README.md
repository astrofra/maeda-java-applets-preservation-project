# Hanabi native resources

`ims/*.gif` are unchanged originals from `archive/assets/ims/`: twelve month
labels, Shiseido and the Maeda signature. All are single-frame images; their
SHA-256 provenance remains in the archive manifest.

`numerals.png` captures strings 1–31 at the five font sizes used by the modern
Java restoration (Helvetica bold, 9/12/15/18/21). It is **not a recovered historical
font**. `numeral-widths.txt` records AWT string widths. The PNG stores white RGB
with grayscale coverage in alpha, including the reference JVM's antialiasing.
Each 40 × 40 cell has baseline 28, number at column `day`, size at row `sizeIndex`.
The 1280 × 200 image therefore keeps column zero empty.

Regenerate with `./tools/export-native-assets.sh` from the root. The exact JVM,
platform and resolved font names are in `numerals-provenance.txt`. Regeneration
on a different font installation may change rasterization and should be reviewed.
The native application needs no JVM or installed font. STB decodes these external
resource files at runtime; copying the executable requires copying `assets/` too.
