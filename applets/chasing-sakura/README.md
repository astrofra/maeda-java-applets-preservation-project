# Chasing Sakura — Java, C++ and WebAssembly restoration

A working restoration of John Maeda's **Chasing Sakura / Oikake zakura**,
from the [1998 artwork page](https://maedastudio.com/1998/shisgame2/index.php?category=all&next=exists&prev=exists&this=chasing_sakura).

## Web package: preview and upload

The ready-to-upload archive is **`dist/wasm/chasing-sakura.zip`**. Extract its
contents into a directory on a static HTTP(S) host, or upload the contents of
**`dist/wasm/chasing-sakura/`**. Open `index.html`. Keep all subdirectories with it.
No PHP, Java, server application or external CDN is needed.

For a local preview:

```sh
./preview-wasm.sh
# Open http://127.0.0.1:8000/ ; Ctrl-C stops the server.
```

The page preserves the original HTML layout, title, CSS, banner, gameplay text
and copyright. Its applet is replaced by a 300 × 400 WASM canvas. An unchanged
copy is included as `original-page.html`; `provenance.json` records the adaptations.
The seven original sounds and three exported graphics remain external files.

Click **START**, then move over the petals. On a touch screen, tap START and
sweep with one finger. **sound** enables audio; **new game** restarts. Hiding the
tab or leaving the browser window pauses play and clears held input.

Rebuild the package with CMake 3.21+, Python 3 and Emscripten **4.0.23**:

```sh
./build-wasm.sh
```

The script uses an active matching SDK or installs its pinned SDK locally under
`wasm/build-tools/`. Set `SAKURA_EMSDK=/path/to/emsdk` to use an existing SDK.
Build and preview launchers work from any current directory. Open the package
through HTTP, not `file://`. Hosting instructions are in `wasm/UPLOAD.txt`;
implementation, validation and limits are in [the WASM report](documentation/wasm-restoration.md).

## Run the C++ version

```sh
./run-cpp.sh
```

This builds and launches the **C++11 / SDL2** game. It requires CMake 3.21+, a C++
compiler and SDL2 development files (already available on the tested Mac). It
uses no JVM, downloads nothing, and can be called from any current directory.
The binary loads the same original audio and extracted graphics as Java.

The game canvas is 300 × 400, with **SOUND** and **NEW GAME** buttons below it.
Click **START** and collect the petals by moving the mouse. **S** toggles sound,
**N** starts a new game, and **Escape** closes the window. Focus loss or minimizing
pauses the game and releases held input. For a larger window:

```sh
./run-cpp.sh --scale 2
```

Build without launching and run native checks:

```sh
./run-cpp.sh --build-only
ctest --test-dir native-sdl2/build --output-on-failure
```

The native build is validated on macOS arm64. It links the installed SDL2 library;
this delivery is source plus launcher, rather than a bundle of platform libraries.
See [C++ implementation and validation](documentation/cpp-restoration.md).

![Native game during play](reference/cpp/live-mouse.png)

## Run the Java version

Install **JDK 21 or newer**, then run:

```sh
./run-java.sh
```

The script compiles and opens the game. It works from any current directory and
needs no network connection or Gradle download. Set `JAVA_HOME` if the desired
JDK is not on your `PATH`. The original 300 × 400 canvas is preserved.

Click **START**, then move the mouse over the petals; no dragging is necessary.
Collect all 120 cells within 60 seconds. **CONT** starts the next attempt or level.
The **sound** button enables the original audio; **new game** restarts. Losing
focus or minimizing pauses the game; closing the window stops it completely.

![Restored game window](reference/java/live-window.png)

## Build and check

The root launcher can compile without opening a window:

```sh
./run-java.sh --build-only
```

A complete Gradle 9.4.0 wrapper is also supplied (its first use may download Gradle):

```sh
./desktop/gradlew -p desktop check installDist
./desktop/build/install/chasing-sakura/bin/chasing-sakura
```

`check` runs behavioral, media, rendering and scheduling checks without external
test dependencies. The distribution keeps `assets/` separate from the JAR: copy
the **whole** `desktop/build/install/chasing-sakura/` directory when moving it.
A Java runtime 21+ is required; this stage does not bundle a JVM.

Verified on **macOS arm64** with OpenJDK 25.0.2; the original-bytecode comparison
also runs the adapted code on JDK 21. Linux and Windows have not been tested.
The controlled comparison produced **812 pixel-identical frames** against the
unchanged original classes, covering gameplay and transitions. This verifies the
restored rendering and rules at imposed timestamps, not historical browser speed.
See [validation commands and limits](documentation/validation.md).

## Analytical figures

Generate six French-captioned study sheets explaining the flower's construction,
motion, capture-triggered melody, persistent imprints, palettes and dot typography:

```sh
python3 -m venv .venv-analysis
.venv-analysis/bin/python -m pip install -r tools/requirements-analysis.txt
.venv-analysis/bin/python tools/generate_analysis_figures.py
```

The [six-page PDF](dist/analysis/chasing_sakura_figures.pdf), six 2400 × 1600 PNGs
and source/provenance manifest are written to `dist/analysis/`. Optional SVG output,
resolution, random seed and destination are configurable. The generator also works
from another working directory and does not require Java.

These are source-derived analytical illustrations, with constructed examples
identified in the captions. See [figure methods and validation](documentation/analysis-figures.md)
for the correspondence to the supplied artistic analysis and the independent
comparison against archived Java bytecode.

## Preservation layout

- `archive/`: unchanged HTML, page CSS/banner, three original classes and seven AU files, with URLs,
  response logs and SHA-256 hashes in `archive/manifest.jsonl`.
- `source/cfr/`, `source/procyon/`: independent reconstructions, **not original Java source**.
- `desktop/src/`: adapted Java implementation and behavioral checks.
- `native-sdl2/`: C++11 model, SDL2 host, vendored image decoder, CMake and tests.
- `wasm/`: browser adapter, pinned build, HTML adaptation, packaging and browser checks.
- `dist/wasm/`: generated complete static site, upload ZIP and ZIP checksum.
- `desktop/assets/`: original sounds and lossless PNG exports of the embedded artwork.
- `tools/`: recovery, bitmap extraction and original-bytecode/live-window checks.
- `evidence/`: bytecode inspection, inventory and validation reports.
- `reference/java/`, `reference/cpp/`, `reference/wasm/`: restoration captures, with [provenance](reference/index.md).
- `documentation/`: [restoration log](documentation/restoration-log.md),
  [recovered behavior and decisions](documentation/analysis.md), validation.

The page's misspelled color parameter and ineffective ticket value are documented;
their resulting defaults are retained. The game uses a documented 10 ms simulation
step independent of window repainting. A long stall catches up at most 250 ms.
Original restart behavior, including its retained petal-size setting, is preserved.

The initial Java restoration has been extended to C++ and WASM at the user's request.
Original artwork and media remain attributed
to John Maeda / Shiseido; no new license is inferred for recovered materials.
