# Chasing Sakura — reproducible analytical figures

The user requested a Python program demonstrating the mechanisms described in
[`chasing_sakura_artistic_code_analysis_en.md`](chasing_sakura_artistic_code_analysis_en.md).
The generator produces one French-captioned sheet for each of its six sections.
These are analytical reconstructions and controlled experiments, not historical
screenshots, an interactive port, or evidence of the artist's intentions.
The supplied analysis remains unchanged.

## Generate the sheets

Python 3.11+ is required with the pinned dependencies. The delivered exports use Python 3.14.7, Matplotlib
3.10.8 and NumPy 2.3.5; the latter two versions are pinned in
[`tools/requirements-analysis.txt`](../tools/requirements-analysis.txt).

```sh
python3 -m venv .venv-analysis
.venv-analysis/bin/python -m pip install -r tools/requirements-analysis.txt
.venv-analysis/bin/python tools/generate_analysis_figures.py
```

The default destination is `dist/analysis/`, resolved from the script rather
than the current directory. It contains:

- `chasing_sakura_figures.pdf`: six pages, 12 × 8 inches, vector text and polygons.
- `01_fleur.png`, `02_mouvement.png`, `03_musique.png`, `04_empreintes.png`,
  `05_couleurs.png`, `06_typographie.png`: 2400 × 1600 pixels at 200 dpi.
- `provenance.json`: source and output SHA-256 hashes, versions, seeds, constants,
  rendering choices, constructed examples and invariant-check results.

Higher resolution, editable SVGs, another destination, or another seed:

```sh
python3 tools/generate_analysis_figures.py --dpi 300 --formats png pdf svg \
  --output-dir dist/analysis-300 --seed 1234
python3 tools/generate_analysis_figures.py --check-only
```

`--formats pdf` produces just the collected PDF and provenance; SVG and PNG are
individual sheets. Existing matching output names are replaced; unrelated files
in the destination are retained. `--output-dir` supplied by the caller is relative
to their working directory. All source and asset inputs are repository-relative.
Normal generation requires no Java, network, or game build. PDF dates and SVG
dates are omitted, and SVG IDs have a fixed salt, to avoid run-time metadata
differences. Reproducibility is assessed within the recorded dependency environment.

## What the figures establish

| Sheet / analysis section | Source methods and data | Experiment and result | Controlled or omitted context |
| --- | --- | --- | --- |
| [01 — Flower](../dist/analysis/01_fleur.png) / §1 | `sakurarr`, `dogameinits`, `buildpetalrot`, `buildpetalpositions`, `drawrotrect` | Index the 24 active cells, construct five rotations 72° apart, repeat the 24-color strip across 120 identities. | Limited-palette colors; `sz=9`, center `(150,200)`, `radoff=0`; angle labels are relative to the first petal, whose actual rotation is 45°. Integer vertices retain slight quantization asymmetry. |
| [02 — Motion](../dist/analysis/02_mouvement.png) / §2 | `warppetals`, `buildpetalpositions`, `drawpets` | Four snapshots share the same 120 indices, with element 0 outlined; a quadratic progress curve explains deceleration. A separate path demonstrates rotation and wrapping. | Scatter positions and orientations are constructed with seed + 1. Return target uses the recovered TIMEOUT formula with `statecht=0`, duration 1000 ms. Movement example uses velocity `(9,5)`, starting at `(270,110,0°)`, one call every 100 ms. |
| [03 — Music](../dist/analysis/03_musique.png) / §3 | `sakura`, `parsesong`, `drawpets`, `sndplay2` | Plot all 53 notes plus the wrapped 54th event; give the same first 12 notes two different time schedules. | Schedules are constructed, not gameplay recordings. Vertical values are sample indices and recovered note tokens, not measured frequencies. Audio must be enabled for playback. |
| [04 — Imprints](../dist/analysis/04_empreintes.png) / §4 | `drawpets`, `blend`, `buildbackimsetup`, `renderbackim` | Compare mobile squares, stabilized marks and restored rings at identical positions. Show cursor-to-imprint colors over 500 ms. One mark disappears into a ring of the same blue. | Eight constructed capture locations; crop `(52.5…247.5,85…280)` in logical pixels. Limited-palette mode. No signature, logo, UI, or full frame compositing. |
| [05 — Colors](../dist/analysis/05_couleurs.png) / §5 | `webcolhexarr`, `webpinks`, `webblues`, `dogameinits`, `buildbackimsetup`, `blend` | Compare 216 literal colors and the 14/4 selections with the bounded mixtures and 24 seeded random pinks. Show moving/cursor/imprint colors in mixture mode. | Palette matrix is an analytical 18-column arrangement, not `drawwebcols`' 16-column display. Random pinks use Java's PRNG reseeded immediately before the 24 calls. Gradient endpoints include limiting reference values. |
| [06 — Typography](../dist/analysis/06_typographie.png) / §6 | `ffchars`, `zdrawc`, `zdrawcV`, `buildtimestr`, `drawpets` | Isolate a 5 × 7 glyph; compare spacings 1/2/4 at the same logical scale; juxtapose the vertical civil clock and 60/30/0 countdown. | Chosen civil time `12:34:56`; game samples at 0/30/60 seconds. Spatial placement is explanatory, not the game layout. `zdrawc2`'s one-pixel variant is also implemented and checked against AWT. |

## Evidence and arithmetic

The baseline is the **CFR reconstruction**,
[`source/cfr/game2panel.java`](../source/cfr/game2panel.java) and
[`source/cfr/IdlePanel3.java`](../source/cfr/IdlePanel3.java).
Independent Procyon decompilation supports the transition and blend formulas.
The generator parses literal integer tables, the score string and compressed
font bytes with narrow, checked parsers. It does not interpret arbitrary Java.
Unexpected table syntax or dimensions fail visibly. Other formulas and constants
are explicitly translated in named Python functions.

The following details are retained rather than replaced with idealized versions:

- Float32 steps when constructing petal positions and blending channels.
- Java casts and signed integer division, which truncate toward zero.
- The original 360-angle polygon table, including its asymmetric `+0.5` casts.
- The strict wrap conditions (`x > width`, not `x >= width`), one wrap per update,
  and the strict axis-aligned cursor capture test.
- Rotation by four degrees per `drawpets` call. The example does not claim this
  is four degrees per 100 ms in all application schedules.
- The order and repetition of note and color tables.
- Inclusive line endpoints: `zdrawc` emits 2 × 1 logical pixels, `zdrawc2` 1 × 1,
  and `zdrawcV` 1 × 2. Increasing spacing does not thicken these marks.

`warppetals` uses misleading array names: at elapsed time zero it draws the
`postarg` coordinates; it finishes at `posarr`. For each position or raw angle,
the calculation is `end + trunc((start - end) * (T - t)^2 / T^2)`.
Thus continuous progress is `1 - (1 - t/T)^2`. The comparison line is a constructed
linear reference. The endpoint at `t=T` is shown explicitly; normal game control
flow uses `drawpetals` at that boundary. Angles are interpolated as stored, without
shortest-path normalization.

`blend(A,B,u)` weights **A** by `u`, not B. After capture, the fade consequently
runs from cursor color toward imprint color. The capture call itself first writes
the final imprint into `backimg` and still draws the pink square in the foreground.
Later updates write the intermediate fade into the background, then settle on
the imprint at 500 ms. Since `redraw` copies the background before `drawpets`
updates it, its presentation can lag that write by one redraw. Sheet 04 studies
background contents, not an exact timestamped composite frame. No jump at 500 ms
is asserted; an initial contrary hypothesis was rejected on inspecting `blend`.

The rings are continuous vector circles with source-derived radii and colors;
the squares use source-derived integer polygon vertices. Matplotlib antialiasing
is enabled. Neither these circles nor the polygons claim identical AWT pixel
coverage. Dot marks are logical pixel footprints rendered as vector rectangles.
High-resolution exports preserve these geometric choices. Color swatch arrays
remain raster images inside the PDF.

## Verification

Generation runs ten model checks covering cell counts, rotation steps, warp
endpoints, truncation, song samples, strict capture and wrap boundaries, blend
endpoints, and equality with the preserved lossless font PNG.

An optional independent harness executes **unchanged archived bytecode**, without
building or depending on the desktop restoration:

```sh
python3 tools/validation/check_analysis_figures.py \
  --java-home /path/to/jdk-21
# Alternatively set JDK21_HOME, then omit --java-home.
```

JDK 21 retains the archived classes' `java.applet.Applet` dependency. The harness
supplies a null-parameter applet host, scratch BufferedImages, fixed states and
timestamps, and suppresses audio. `drawrotrect` records arguments only during the
warp comparison; it executes the original method for polygon comparisons.
The report records these substitutions and hashes of the classes and test code.

The delivered comparison passes **14 groups, 11,954 integer values**: six flower
configurations, all 360 polygon orientations at two sizes, six warp times,
fade samples, ring colors/radii, seeded pinks, the full song and font, movement
and capture boundaries, and all three glyph methods. Glyph comparisons derive
the Python pixels from the actual Matplotlib artists and compare them with AWT
raster output. The retained report is
[`evidence/analysis-figures-validation.json`](../evidence/analysis-figures-validation.json).

The PNG and PDF exports were inspected for legibility and clipping. The delivered
PDF contains six pages; each PNG is 2400 × 1600 at 200 dpi. These checks establish
the particular computations above, not an entire Python game simulation,
historical animation speed, acoustic sample pitches or authorial intent.

Regeneration from `/tmp` produces byte-identical PNGs and PDF. Six optional SVGs
were also generated and parsed successfully. Source/output hashes and text bounds
were verified, and every final PDF page was rendered with Poppler for inspection.

Generated exports and their manifests stay under the existing ignored `dist/`
directory. Source, instructions and the concise independent validation report
are retained in Git. See the [work log](restoration-log.md) for decisions and the
supplied analysis's unchanged status.
