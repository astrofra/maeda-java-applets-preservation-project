# Rapid Roulette — Java, C++ and WebAssembly restoration

Preservation and desktop reactivation of John Maeda’s **Game #4, Rapid Roulette**, from the [Maeda Studio page](https://maedastudio.com/1998/shisgame4/index.php?category=all&next=exists&prev=exists&this=rapid_roulette).

The Java restoration, native **C++11 / SDL2** port and **WebAssembly** browser port are functional. The original page and all four classes are preserved. The browser package includes a playable copy of the historical HTML and all resources for static hosting.

All three versions now use the same **10 ms fixed simulation steps**, independently of display callbacks. Native C++ and WASM share the scheduling code; the Java implementation is checked against it. Ordinary delays are caught up, and suspension/long stalls follow the same bounded policy. Tests at 30/60/144 Hz and with jitter, input and suspension match across all three ports. See [timing policy and validation](documentation/timing.md); reproduce the Java/native check with `./tools/compare-timing.sh` and the browser comparison with `npm --prefix wasm test`.

## Web version and upload package

The ready-to-upload ZIP is **[dist/wasm/rapid-roulette.zip](dist/wasm/rapid-roulette.zip)**. Extract its contents into the desired hosting directory, with `index.html` at the root. Alternatively, upload the contents of `dist/wasm/rapid-roulette/`. No PHP, Java, CDN or special cross-origin headers are needed; serve `.wasm` as `application/wasm` and `.js` as JavaScript.

```sh
./run-wasm.sh           # local preview: http://127.0.0.1:8000/
./build-wasm.sh         # regenerate the complete directory and ZIP
```

Preview needs Python 3 and works from any directory. Do not open the HTML through `file://`. Building needs CMake 3.21+, Python 3 and Git; the script installs Emscripten **4.0.23** locally if needed, or reuses an SDK supplied through `ROULETTE_EMSDK`.

The original tables, text, 500 × 250 artwork, stylesheet, banner and copyright are retained. The unchanged original HTML is included as `original-page.html`. Game resources remain separate files. The archive includes provenance, build identity, checksums, library notices and `UPLOAD.txt`.

The **extracted ZIP** passed tests in **Chrome 154** and **Firefox 155**: 846 exact C++ game states, 27 pixel-identical C++ canvas frames, mouse/keyboard/touch, scaling, timing and resource errors. The Java raster difference remains at most 0.8152%. Safari and physical mobile devices are untested. See [browser build and validation details](documentation/wasm-port.md).

![Rapid Roulette in the historical page](reference/wasm/timing-unified-chromium-page.png)

## Run the C++ version

With **CMake 3.21+**, a **C++11 compiler**, and **SDL2 development files** installed:

```sh
./run-cpp.sh
```

The launcher builds the native executable and copies its resources beside it. No Java, browser or network access is needed. It resolves the project location independently of the current directory. Tested on **macOS arm64**, Apple Clang 15 and the installed SDL2-compatible library (2.32.70).

The executable is `native-sdl2/build/rapid_roulette`. Keep its `assets/` directory beside it when moving it. This is a development build linked to the installed SDL2 library, not an application bundle with SDL included. In addition to the original controls below, **R** restarts and **Escape** closes the native window.

![Rapid Roulette C++ port](reference/cpp/live.png)

## Run the Java version

Install a **JDK 17 or newer**, with `java`, `javac`, and `jar` on PATH, or set `JAVA_HOME` to its installation directory. Then run:

```sh
./run.sh
```

The root launcher compiles and starts the game without downloading anything. It also works when invoked by absolute path from another directory. Tested on **macOS arm64 with OpenJDK 25.0.2**. Java 17 is the bytecode/API target; other JDKs and platforms have not been exercised here.

Click **START**, move the cursor left or right to control rotation, and click when the marker lines up with a light opening to advance outwards. A missed click moves back one layer. Escape the maze within 60 seconds; there are three lives. **New game** restarts. The original **J/L** angle controls and **I** layer-advance shortcut are retained.

The game uses the original 500 × 250 surface. The New game button sits below it, like the control outside the original applet. Audio is silent in the recovered game: its sound utilities are never called. All visible artwork and lettering are embedded in the recovered program.

![Restored Rapid Roulette](reference/java/playing.png)

## Native build and validation

```sh
cmake -S native-sdl2 -B native-sdl2/build -DCMAKE_BUILD_TYPE=Release
cmake --build native-sdl2/build --config Release --parallel
ctest --test-dir native-sdl2/build -C Release --output-on-failure
./run-cpp.sh --smoke-test
./tools/compare-native.sh
```

The last command uses the Java restoration as an independent oracle and needs JDK 17+ and Python 3. The native application does not. **800 maze states and 46 full-game timeline states match Java exactly.** On 27 compared frames, the maximum pixel difference is **0.8152%**, mainly at primitive edges; the PNG logos and font data are exact conversions. See [native implementation and validation](documentation/native-port.md) for the measured tolerance and platform limits.

Options include `--seed N`, `--frames N`, `--screenshot FILE.ppm`, `--assets DIRECTORY` and `--help`. Captures contain the 500 × 250 game surface. `--smoke-test` opens a real window, exercises SDL input and lifecycle events, and exits with a failure status if a check fails.

## Java build and validation

The launcher creates `desktop/build/launcher/rapid-roulette.jar`, which can also be run with `java -jar`. This JAR needs a JVM; it does not bundle one.

An alternative build uses the included Gradle 9.4.0 Wrapper and JDK 25:

```sh
./desktop/gradlew -p desktop check installDist
./desktop/gradlew -p desktop guiSmoke
./tools/compare-original.sh
```

Gradle's first use may download the pinned distribution; the root launcher does not use Gradle. `check` exercises game rules and graphics without a display. `guiSmoke` opens a real window and checks interaction, animation and shutdown. The comparison script runs original bytecode in an isolated JVM and requires a graphical session and a JDK supplying the legacy Applet class (tested with JDK 25).

Validation passed for countdown, ring crossings, score, lives, restart, input, window lifecycle, and execution from `/tmp` with network access denied. **All 800 controlled maze-frame pixel hashes and recorded ring states match the original bytecode exactly** under the same software renderer. This does not establish the precise appearance or pacing of a historical browser/JVM. See the [validation report](documentation/validation.md) and [reference provenance](reference/index.md).

## Repository map

- `archive/`: unchanged recovered HTML and Java classes, with SHA-256 provenance.
- `source/cfr/`, `source/procyon/`: independent decompilations, not original sources.
- `evidence/`: HTTP logs, inventories and disassembled bytecode.
- `documentation/`: [restoration journal](documentation/restoration-log.md) and [behavior analysis](documentation/analysis.md).
- `tools/`: reproducible recovery, inspection and decompilation tools.
- `desktop/src/main/java/`: Java desktop adaptation; graphic data stays embedded in the code.
- `desktop/src/validation/java/`: deterministic game checks and native-window smoke test.
- `desktop/build/`: ignored, regenerable JARs, classes, distributions and test output.
- `native-sdl2/`: C++11 model, software renderer, SDL2 window, CMake build, tests, external media and pinned stb_image decoder.
- `native-sdl2/build/`: ignored, regenerable native executable, copied assets and validation output.
- `wasm/`: browser adapter, static packaging, web bootstrap, pinned build and browser validation.
- `dist/wasm/`: ignored, regenerable ready-to-upload directory, ZIP and ZIP checksum.
- `reference/`: captured Java, C++ and browser states, plus clearly labeled renders from original bytecode.

Artwork and recovered program by John Maeda. The site’s copyright notice is preserved; no new license is asserted for the original work. The URL says 1998 and the page copyright says 2005; compilation date is unknown.
