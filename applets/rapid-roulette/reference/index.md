# Visual reference provenance

All images here were produced on **2026-10-01 on macOS arm64 / OpenJDK 25.0.2**. They are outputs of this restoration session, not screenshots recovered from 1998 or 2005. The generation sources and images are included in the functional-Java milestone commit (identify it with `git log -- reference`). Logical size is 500 × 250, with 1:1 pixels in buffer exports.

| Files | Origin and conditions |
| --- | --- |
| `java/start.png` | Restored BufferedImage; deterministic seed 1998, time 10,000 ms, wall display 10:15:30, pointer (250,125), idle START |
| `java/playing.png` | Same deterministic test; 12 seconds into play after crossing/retreat checks; ring speeds frozen by test; pointer (250,125) |
| `java/win.png` | Same test; WIN at 12 seconds, level 2, score 48 |
| `java/game-over.png` | Same test after three simulated timeouts |
| `java/live-window-content.png` | Buffered image exported from an actual visible desktop session; live time/random seed; pointer (450,125), active first round |
| `java/live-screen.png` | Robot capture of only the application surface from the same visible session; OS HiDPI screen mapped to 500 × 250 output. Animation can advance between buffer export and screen capture. |
| `original-bytecode/field-100.png`, `field-600.png` | Unmodified original game bytecode rendered by the isolated reference harness using a modern BufferedImage backend; not historical screenshots |
| `java/field-100.png`, `field-600.png` | Restoration outputs at the corresponding controlled frames; pixel-identical to the original-bytecode outputs |

Reproduce deterministic captures with `verifyRestoration`, native captures with `guiSmoke`, and paired bytecode renders with `tools/compare-original.sh`. Generation writes into ignored `desktop/build/` subdirectories so it does not overwrite these selected references. The scripted comparison's full input conditions are in `tools/validation/GameFieldScenario.java`.

## C++ port references — 2026-10-01

`cpp/` contains the C++11 software framebuffer exports on macOS arm64 / Apple Clang 15 / SDL2 API 2.32.70. These are 500 × 250, at 1:1 pixel scale, from the native-port milestone (`git log -- reference/cpp`). They are not historical captures.

- `cpp/start.png`, `win.png`, `game-over.png`: the scripted native timeline, seed 1998, elapsed origin 10,000 ms, fixed wall display 10:15:30; exact inputs are in `native-sdl2/tests/timeline.txt`.
- `cpp/field-100.png` and `field-600.png`: controlled maze frames from the 800-frame comparison, at 11,000 and 16,000 ms. Pointer x is `frame % 501`, y is 125; button is held on these frames. Frame 600 uses level 11.
- `java/native-port/` contains the corresponding fresh Java oracle images from the same inputs, keeping earlier Java references intact.
- `cpp/live.png`: native framebuffer exported during the visible offline SDL smoke test, live clock/random seed, shortly after START/countdown with pointer (450,125). It excludes the external New game bar and is not an OS screen capture.

Comparison source files are written as binary PPM; these selected references are losslessly converted to PNG with Pillow. Reproduce model outputs with `tools/compare-native.sh`, and live output with `./run-cpp.sh --smoke-test --screenshot FILE.ppm`. Measured differences and tolerances are in `evidence/native-comparison.json` and `documentation/native-port.md`.

## Browser restoration captures — 2026-10-01

- `wasm/chromium-page.png`: adapted historical HTML with the restored game just
  after the 1.5-second countdown; Chrome 154.0.8037.58 on macOS arm64, headless
  Playwright 1.63.0, 900 × 800 viewport, device scale 1, 500 × 250 logical game.
- `wasm/chromium-playing.png`: lossless 500 × 250 canvas-element screenshot of
  that same state (including any CSS focus outline within the element bounds).
- `wasm/firefox-page.png`: the corresponding full page in Firefox 155.0, same
  viewport and scale.

These are modern restoration captures, not historical references. Generated
from the extracted upload ZIP by `wasm/validate.mjs`: seed 1998, initial time
10,000 ms; real browser START press/release at (250,114), then deterministic
step to 11,500 ms, wall 10:15:30, browser zone Pacific/Honolulu. The focus outline
is the browser adapter's addition. Version identity and ZIP hash are recorded
in `evidence/wasm-validation-initial.json` (the report preserved from commit
`5442b32`) and that initial package's `build-info.json`. The C++ engine
was unchanged from commit `6b21c12`; page resources were recovered in `721231d`.


## Browser captures after timing unification — 2026-10-01

`wasm/timing-unified-chromium-page.png` and
`wasm/timing-unified-firefox-page.png` were captured from the updated extracted
ZIP after integrating the shared native/WASM scheduler and equivalent Java clock.
They use the same Chrome/Firefox versions, macOS arm64, 900 × 800 viewport,
device scale 1 and 500 × 250 canvas as the initial captures above.

The validator resets seed 1998 at 10,000 ms, issues real browser START input and
steps to 11,500 ms with wall time 10:15:30. The unified input path now settles
due ticks before applying the press. These are modern restoration captures;
the earlier images remain unchanged. Current package identity is in
`evidence/wasm-validation.json` and packaged `build-info.json`.
