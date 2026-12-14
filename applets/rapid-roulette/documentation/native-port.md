# Rapid Roulette — C++11 / SDL2 port

## Scope and source

Requested on 2026-10-01 after the Java-only restoration was completed. `run-cpp.sh` at the repository root builds and launches the native version; `run.sh` continues to launch Java. No Java runtime, embedded JVM, web adapter, network service or online asset request is used by the native application.

The port derives from the validated `desktop/src/main/java/game4panel.java`, checked against the unchanged archived classes. Names such as `shgat`, `klev`, and `statecht` remain recognizable across languages. Original third-party artwork rights remain unchanged; stb_image carries its own preserved MIT/public-domain license.

## Implementation

- `game.cpp`: original ring layout, signed-triangle crossing test, current-ring integer speed, interpolated ring movement, countdown, state machine, score/lives and keyboard shortcuts. The Java restoration's final-ring bounds fix is retained. Absent online high-score parameters and dormant sound utilities remain outside the runtime.
- `JavaRandom`: the same 48-bit linear congruential generator and 24-bit `nextFloat` as `java.util.Random`, with exact comparison under seed 1998. Default runs choose a fresh seed.
- Java-width time is `std::int64_t`. Angle additions use explicit 32-bit wrapping and float-to-int saturation where long-running state could exceed its range. Compiler floating-point contraction is disabled for the model; integer division/truncation and float/double evaluation order are preserved.
- `raster.cpp`: a 500 × 250 software framebuffer of numeric ARGB values, uploaded using `SDL_PIXELFORMAT_ARGB8888` and a 2,000-byte pitch. Rectangle and bitmap text drawing preserve integer coverage; independently implemented ellipse/arc rasterization has the measured tolerance below. No new smoothing is applied.
- `main.cpp`: SDL2 event loop using `game_loop.hpp` and `fixed_step_clock.hpp`, shared with WASM. Fixed 10 ms simulation steps catch up ordinary delays; press/release still performs the original immediate extra step after settling earlier ticks. Durations use `steady_clock`, while the displayed clock uses local civil time. Minimize suspends updates, while elapsed round time continues; restore resynchronizes without replaying stale clicks. Focus loss releases held input. SDL texture, renderer and window ownership uses RAII, in that destruction order, before `SDL_Quit`. See the [common timing policy](timing.md).
- The game area is 500 × 250 logical pixels, with a separate 36-pixel New game bar. [SDL_RenderSetLogicalSize](https://wiki.libsdl.org/SDL2/SDL_RenderSetLogicalSize) maps rendering and pointer events consistently for HiDPI. J/L and I are original controls; R and Escape are native restart/quit conveniences.
- Resources are loaded relative to the executable using [SDL_GetBasePath](https://wiki.libsdl.org/SDL2/SDL_GetBasePath). `--assets` is an explicit override. Missing or malformed resources produce an error instead of substituted graphics.

## External resources

The original class embeds the media data. `tools/export-native-assets.sh` uses the existing Java decoder to produce separate PNGs for Shiseido, the John Maeda signature and the 215 × 7 font atlas, plus a text file containing the original ten curved-numeral command rows. Each PNG was decoded again and compared pixel-for-pixel before acceptance. No image bytes or pixel arrays are compiled into the C++ executable.

See [asset provenance](../evidence/native-assets.json), [format notes](../native-sdl2/assets/README.md) and [STB provenance/license](../native-sdl2/vendor/stb/README.md). Assets are checked in, so ordinary C++ builds need neither Java nor a conversion step. stb_image is vendored at revision `2c980bb59875b0d32144a71867fbdebb2f77cd20`, with its PNG implementation compiled once in `assets.cpp`.

## Validation performed

Environment: macOS arm64, Apple Clang 15.0.0, CMake 3.31.3, SDL2 API 2.32.70 supplied by the installed Homebrew `sdl2-compat` library. The program calls SDL2 APIs only. Java oracle: OpenJDK 25.0.2. Release and Debug compile in actual `-std=c++11` mode.

| Check | Result |
| --- | --- |
| Native model tests | Countdown boundary, pointer speeds, original keys, crossing/latch behavior, final ring, WIN/NEXT, score, three lives, GAME OVER and restart passed |
| Java state comparison | 800/800 maze-state rows and 46/46 timeline rows match exactly, including arrays, timestamps, flags, score and lives |
| Unified timing | 32 Java/native checkpoints match across 30/60/144 Hz, irregular delays, timed input, gap boundaries, suspension/resume and restart; both tested browsers reproduce them |
| Maze crossings | Both versions produce 8 successful and 11 failed crossings in the shared 800-frame scenario |
| Visual comparison | 27/27 frames pass: maximum 0.8152% differing pixels; at most 123 of 125,000 pixels fail the bidirectional 3 × 3 neighborhood color check |
| Sanitizers | AddressSanitizer and UndefinedBehaviorSanitizer model tests passed, including angle wrap and a very long suspension |
| Real SDL window | START/countdown, live rotation, synthetic queued click/drag/release, focus-loss handler, native minimize/restore, New game and close passed |
| Offline root launcher | Built and ran the visible smoke test from `/tmp` with macOS sandbox network access denied |
| Relocation and resource errors | Binary plus assets launched from a temporary path containing spaces, offline; removing the font produced an explicit failure |
| Resource conversion | Three PNGs round-trip exactly; ten numeral command rows preserved |

The automated pixel thresholds are at most **1.2% changed pixels** and **0.1% pixels failing the bidirectional 3 × 3 neighborhood color test**. The tighter observed values are recorded in [the report](../evidence/native-comparison.json). These residual differences are primarily ellipse/arc edges and small curved-number strokes; this port is not claimed to be pixel-identical to AWT or to a historical browser. Current captures were visually inspected. No human playtest or historical screen capture is implied by the automated window checks.

The comparison fixture starts at elapsed 10,000 ms with seed 1998 and wall time 10:15:30. `NativeReference.java` runs the Java code independently; `test_game.cpp` runs C++. The full input sequence is [timeline.txt](../native-sdl2/tests/timeline.txt). Output is written to ignored build directories, leaving selected reference images unchanged.

The initial half-pixel ellipse sampling differed from Java by roughly 3.4% of pixels. Integer-coordinate sampling reduced the measured maximum below 0.82%. The Debug/sanitizer build also exposed missing out-of-class definitions for C++11 static constants; those definitions were added before final validation.

## Reproduce

```sh
./run-cpp.sh
./tools/compare-native.sh
./tools/compare-timing.sh
cmake -S native-sdl2 -B native-sdl2/build-sanitize -DCMAKE_BUILD_TYPE=Debug \
  '-DCMAKE_CXX_FLAGS=-fsanitize=address,undefined -fno-omit-frame-pointer' \
  '-DCMAKE_EXE_LINKER_FLAGS=-fsanitize=address,undefined'
cmake --build native-sdl2/build-sanitize --parallel
ctest --test-dir native-sdl2/build-sanitize --output-on-failure
```

For an offline macOS check, from another directory:

```sh
cd /tmp
sandbox-exec -p '(version 1) (allow default) (deny network*)' \
  /absolute/path/to/repository/run-cpp.sh --smoke-test
```

## Platforms and distribution limits

The delivered launcher is a source-build launcher; it requires CMake, a compiler and installed SDL2 development/runtime files. The executable plus `assets/` can be relocated on a machine with compatible SDL2 installed. A bundled `.app`, installer and bundled SDL libraries were not requested and are not supplied.

The CMake configuration is prepared for macOS, Linux and Windows, but only macOS arm64 was tested. On another platform, supply an SDL2 CMake package (using `SDL2_DIR` or `CMAKE_PREFIX_PATH` when necessary), build with `cmake --build ... --config Release`, and run `ctest --test-dir ... -C Release --output-on-failure`. Multi-configuration Windows builds put the executable and copied assets under `Release/`; the build also copies the SDL2 target library. Windows dependencies and runtime behavior still need validation on Windows. No cross-platform success is claimed.
