# Hanabi C++11 / SDL2 restoration

Implemented on 2026-10-01 following the user's clarification that the requested
native version concerns **Hanabi Calendar**, with a shell launcher at the root.
The executable uses no JVM. It builds and runs offline with an installed C++11
compiler, CMake 3.21+ and SDL2 development package.

```sh
./run-cpp.sh
./run-cpp.sh --date 2026-10-01 --seed 1997
```

`run-cpp.sh` configures and builds `native-sdl2/build/hanabi`, copies the external
assets beside it, and forwards arguments. `--help` lists implemented options.
An executable moved with its `assets/` directory finds its resources independently
of the current directory. This is a source/development distribution: SDL remains
a system dependency; a standalone app bundle with bundled libraries is not supplied.

## Evidence and implementation

The archived `hanabi.class`, two decompilations and the validated Java adaptation
are the behavioral references. This C++ code is a reconstruction/adaptation, not
recovered original source. `firework.cpp` keeps all seven types, integer divisions,
float stages, phase tables, recovery, random mutations and drawing order. Random
numbers follow Java's 48-bit generator. Side-effecting random calls used in one
Java expression are explicitly sequenced because C++11 does not specify argument
evaluation order. Floating-point contraction is disabled for the model.

The 400 × 420 software framebuffer uses ARGB integers and an SDL ARGB8888 streaming
texture without blending. SDL logical sizing handles the HiDPI presentation and
input coordinates. Window, renderer and texture use RAII. The SDL entry point uses
`SDL_MAIN_HANDLED` and `SDL_SetMainReady()` consistently. The local calendar is
separate from the monotonic animation clock. The checked CLI date range is
1900–9999; leap years and year/week boundaries are covered.

All fourteen original GIFs are unchanged external files; each is a single frame.
Vendored stb_image decodes them and the numeral atlas. Its source revision and
license are recorded in `native-sdl2/vendor/stb/README.md`. Font sizes, centering,
colors and baseline follow Java. The atlas freezes the **modern macOS AWT**
Helvetica Bold rendering, documented in `native-sdl2/assets/README.md`, rather
than claiming to recover a historical font. Regeneration requires Java; normal
native builds do not. Original files and decompiler output were not changed.

The original pointer/flame hit offset, 500 ms hover fuse, quick clicks, signature
avoidance and Shiseido area are retained. Focus loss and leaving the window clear
the button and hover fuse. Real minimization suspends simulation; restoration
resumes it according to the [shared timing policy](timing.md).

## Validation

```sh
cmake -S native-sdl2 -B native-sdl2/build -DCMAKE_BUILD_TYPE=Release
cmake --build native-sdl2/build --config Release --parallel
ctest --test-dir native-sdl2/build -C Release --output-on-failure
./tools/compare-native.sh
./run-cpp.sh --date 2026-10-01 --seed 1997 --smoke-test
./desktop/gradlew -p desktop --offline check guiSmoke timingAudit
```

The comparison requires Python 3 and JDK 17+ as validation tools. It exercises
all seven types over four seeds, hover/click input, recovery, dates, and the actual
Java/C++ fixed schedulers. It compares **303 state snapshots exactly**: phases,
positions, birth/recovery/fuse times, colors, selected float bit patterns and
input. There are **59 paired frame comparisons**. The maximum difference is
320 of 168,000 pixels (0.1905%); the main cause is AWT versus alpha-atlas color
rounding. Other differences are narrow line/polygon edges. At most one pixel
per frame fails the bidirectional 3 × 3 neighborhood test after excluding
per-channel differences of at most two levels.

Acceptance limits are explicit: at most 0.3% changed pixels and at most eight
unmatched pixels after that rounding/neighborhood check. Geometry changes are
not concealed by a whole-image color similarity score. The initial calendar
frames are identical on this host. Selected comparison frames were also visually
inspected side by side. See `evidence/native-comparison.json` and
[reference conditions](../reference/index.md).

Native CTest covers Java RNG values, invalid/leap dates, all types recovering,
state and pixel independence at 30/60/144/200 Hz, hover duration, suspended input,
backwards callbacks and 250/251 ms stall boundaries. AddressSanitizer and
UndefinedBehaviorSanitizer pass the same model/runtime tests. Reproduce with:

```sh
cmake -S native-sdl2 -B native-sdl2/build-sanitized -DCMAKE_BUILD_TYPE=Debug \
  '-DCMAKE_CXX_FLAGS=-fsanitize=address,undefined -fno-omit-frame-pointer' \
  '-DCMAKE_EXE_LINKER_FLAGS=-fsanitize=address,undefined'
cmake --build native-sdl2/build-sanitized --parallel
ctest --test-dir native-sdl2/build-sanitized --output-on-failure
```

A real Cocoa window passed synthetic click/release and focus events, visible
animation, **OS minimization/restoration via SDL**, and close. The `--smoke-test`
option performs those checks and exits. `--frames N` limits presented frames;
this is deliberately different from simulation steps. `--screenshot FILE` saves
the final software framebuffer as PPM, not an OS screen capture.

Also verified: launcher from `/tmp` under a network-denying sandbox; relocated
binary/resources under a temporary path containing spaces; explicit failures for
invalid dates and missing media; no Java linkage. The existing Java checks still
pass, including **924 pixel-identical comparisons to the original bytecode**.
The original bytecode comparison is at imposed timestamps and is not evidence of
historical machine speed.

Tested: macOS 14.1 arm64, AppleClang 15, CMake 3.31, SDL2 2.32.70 compatibility
library, OpenJDK 25.0.2. The build uses actual `-std=c++11`. Windows, Linux, Intel
macOS and classic SDL2 have not been executed here. CMake uses imported SDL2
rather than a hard-coded Homebrew dependency path; packaged cross-platform
binaries are outside this delivery.
