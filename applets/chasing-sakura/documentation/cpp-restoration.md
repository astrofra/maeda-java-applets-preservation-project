# C++11 / SDL2 restoration

The user extended the Java-only restoration on 2026-10-01 to request a native
C++ version and a root shell launcher. `run-cpp.sh` configures CMake, builds and
launches `native-sdl2/build/chasing-sakura`. No Java runtime is used by that
executable. The Java version and its launcher remain unchanged.

## Model and resources

`game.cpp` ports the reachable `game2panel` behavior, retaining names, state
transitions, numeric tables, drawing order and the restart-size quirk. Java's
48-bit random generator is reproduced using unsigned arithmetic. Random calls
are explicitly sequenced because C++11 operand evaluation order differs from
Java. Float intermediates, integer truncation and double trigonometry are
preserved; FMA contraction is disabled. An early comparison caught `std::cos`
selecting its float overload where Java promotes to double; an explicit cast
corrected that discrepancy before delivery.

The fixed 10 ms simulation and 250 ms catch-up policy mirror Java's actual
`FixedStepClock`. Mouse input first processes older due ticks. Press and release
retain the original extra simulation steps at the current simulation timestamp.
Rendering the window never advances the model. Suspension freezes game time and
releases held buttons; the civil-time clock is separate. Long stalls discard the
excess over 250 ms, matching the Java restoration.

`desktop/assets/` is the canonical shared resource directory; CMake copies it to
`assets/` beside the native executable. This avoids duplicating the preservation
archive or maintaining divergent assets. STB loads the three original-table PNG
exports. The native AU decoder reads the seven unchanged 8 kHz mono mu-law files;
its PCM output is byte-identical to Java Sound's decoder. SDL mixes the notes with
one restartable channel per note, preserving overlapping different notes.

The current HTML selects the web palette, muted startup, and no server leaderboard.
The unused full sound bank, alternative color mode and obsolete server score
integration are not native features. No data or original graphics have been
substituted. SDL initialization and RAII cleanup own audio, texture, renderer and
window lifetimes. An unavailable sound device prints a diagnostic while leaving
the game playable.

## Rendering and controls

The logical game buffer is 300 × 400 ARGB8888 pixels. SDL presents it with a 40-pixel
control strip. The bitmap font, logos, procedural petals, colors and geometry come
from this game's archived classes/assets. Scaling uses nearest-neighbor sampling;
[`SDL_RenderSetLogicalSize`](https://wiki.libsdl.org/SDL2/SDL_RenderSetLogicalSize) maps mouse coordinates to the logical surface, including
HiDPI displays. `--scale 1..4` selects the window size.

The C++ software rasterizer approximates AWT's non-antialiased edge coverage. In six
controlled sample images, 957–1850 of 120,000 pixels differ (0.7975–1.5417%). These
are mainly edges of circles and rotated squares; this is **not pixel-identical
rendering**. Exact numerical positions and angles match the Java model. The image
comparison enforces a 2% differing-pixel ceiling for those six fixtures; it is not
a guarantee about every possible frame. Controls use the recovered bitmap font
instead of the operating system's Swing button font.

Basic software raster/image-loading infrastructure was adapted from the user's
local Rapid Roulette port at commit `799d79a0c9c4d7519d79ab45a23814e80aa49a93`;
polygon scan conversion was adapted from Hanabi at
`0b3458af96c7e04d879de596b039fcffb3fdfc23`. Game code and numerical behavior derive
from Chasing Sakura. `native-sdl2/vendor/stb/README.md` records the decoder's
upstream revision, hashes and preserved license.

## Reproducible checks

```sh
./run-cpp.sh --build-only
ctest --test-dir native-sdl2/build --output-on-failure
./run-java.sh --build-only
python3 tools/compare-cpp.py
```

The comparison tool additionally requires a JDK and Python/Pillow; the game does
not. It generates a replay from the Java reference, compares 814 model states
including complete position/angle/velocity/hit arrays, checks the six raster
samples, and compares all seven decoded sounds. It also exercises the actual
Java clock and native `Runtime` across 30/60/144 Hz callback schedules, jitter,
130 ms delays, input, suspension, restart and a longer stall. The normal scenarios
end with identical model states after 400 ticks; the long-stall case agrees at
342 ticks and 575 ms discarded. See `evidence/cpp-comparison.json`.

The native CTest suite checks rules and resources without Java. Its timeout test
simulates all three 60-second rounds through individual 10 ms ticks. The suite
also passes with AddressSanitizer and UndefinedBehaviorSanitizer:

```sh
cmake -S native-sdl2 -B native-sdl2/build-sanitize -DCMAKE_BUILD_TYPE=Debug \
  '-DCMAKE_CXX_FLAGS=-fsanitize=address,undefined -fno-omit-frame-pointer' \
  '-DCMAKE_EXE_LINKER_FLAGS=-fsanitize=address,undefined'
cmake --build native-sdl2/build-sanitize --parallel
ctest --test-dir native-sdl2/build-sanitize --output-on-failure
```

## Live host and relocation

```sh
native-sdl2/build/chasing-sakura --smoke-test \
  --capture native-sdl2/build/live-window.bmp --report native-sdl2/build/live.txt
python3 tools/validation/native-launch-checks.py
```

The live smoke test uses a real Cocoa/SDL window, queued mouse events, the actual
SDL audio device/callback, OS minimization/restoration, restart and close. The
separate `NativeGuiSmoke.java` harness sends real OS mouse/keyboard events to the
separate native process. It finds the app window using the macOS-only
`native-window-bounds.swift` helper, then verifies collection, drag release beyond the game canvas and non-silent PCM
callbacks, records a cropped screen capture and exits with Escape. This harness
requires macOS, a JDK and Swift only for testing, plus screen/input permissions.
It is not part of the native game. Real mouse input was verified at both 1× and 2× window scales.

```sh
mkdir -p desktop/build/checks
javac --release 21 -d desktop/build/checks tools/validation/NativeGuiSmoke.java
java -cp desktop/build/checks NativeGuiSmoke native-sdl2/build/chasing-sakura \
  native-sdl2/build/os-input.txt native-sdl2/build/os-input.png
```

The launcher was run from `/tmp`; a CMake-installed copy was relocated into a path
with spaces and launched with the JDK removed from PATH. It resolves assets from
`SDL_GetBasePath`, never the working directory. Both checks passed. That executable
still links the host's SDL2 installation; bundling platform libraries/installers
was not requested. Source inspection and `otool -L` confirm no JVM linkage.

Tested platform: macOS arm64, Apple Clang 15, strict `-std=c++11`, SDL2 API 2.32.70
(the local installation is `sdl2-compat`, internally backed by SDL3). The source
uses only SDL2 APIs and imported CMake targets. Windows/Linux builds are prepared
by portable CMake and guarded local-time calls, but are not host-tested.

Measured live cadence and screenshots are restoration evidence, not proof of
1998 browser speed. Audio decoding and actual playback callbacks are verified;
no human listening comparison is claimed. No web/WASM port was created.
