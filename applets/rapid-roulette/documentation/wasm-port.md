# Rapid Roulette: WebAssembly upload package

The browser port was requested on 2026-10-01 after the validated Java and C++
restorations. It reuses the C++11 game, software rasterizer and vendored
`stb_image` decoder unchanged. Only window/input, scheduling and packaging are
adapted. Following the timing unification request, the native/browser hosts
share `GameLoop`/`FixedStepClock`, with equivalent scheduling in the Java host.
The game model, rasterizers and media are unchanged.

## Deliverable and launch

Upload the **contents** of `dist/wasm/rapid-roulette/`, or extract
`dist/wasm/rapid-roulette.zip` into the desired hosting directory. The ZIP has
`index.html` at its root. All assets, code, library notices, provenance,
`build-info.json`, `SHA256SUMS` and upload instructions are included. The ZIP's
checksum is beside it. Generated distributions are ignored by Git and rebuilt
from tracked sources.

Any ordinary static HTTP(S) host suffices, including nested paths. Use
`application/wasm` for `.wasm` and `text/javascript` or
`application/javascript` for `.js`. No PHP, Java, installed SDL, CDN, threads,
WebGL or cross-origin isolation is needed. Historical navigation links still
lead to Maeda Studio; loading and playing do not contact that site. Opening
`index.html` through `file://` is intentionally not supported.

```sh
./run-wasm.sh           # http://127.0.0.1:8000/ ; Ctrl+C stops the local server
./run-wasm.sh 8080      # optional port
./build-wasm.sh         # rebuild the directory and ZIP
```

Preview needs Python 3; an existing package needs no compiler. Building needs
CMake 3.21+, Python 3, Git and Emscripten **4.0.23**. The build script uses an
active matching SDK, otherwise installs the pinned SDK under
`wasm/build-tools/emsdk`. Set `ROULETTE_EMSDK` to reuse an existing installation.
Activation is limited to the script process; no shell profile is changed. The
first build can download the SDK and SDL port. Both root scripts resolve the
repository from their own location and were exercised from `/tmp`.

The packaged build identity records the base Git commit and exact SHA-256 of
compilation and packaging inputs; it does not imply that the base commit alone
contains subsequent uncommitted work. Library notices were compared byte for
byte with the installed, pinned SDK/port before packaging.

## Historical page and resources

`index.html` is generated from the archived source, rather than a redesigned
page. The title `rapid roulette`, table layout, original CSS and banner, game
text, copyright and logical 500 × 250 artwork are preserved. The fixed-width
historical layout is retained. Adaptations are:

- Replace the applet with `canvas#canvas`, a discreet loading/error message and
  keyboard focus support. The canvas ID also matches SDL2's browser backend.
- Connect the original **new game** button to the browser adapter.
- Replace obsolete Java/Safari advice with current play instructions and a
  link to the untouched `original-page.html`.
- Rewrite stylesheet/banner paths to local package files and historical
  navigation to absolute Maeda Studio URLs. Add only a small local CSS file,
  bootstrap module and an empty favicon declaration.
- Reproduce two 125 × 1 decorative spacers in CSS: `/white.gif` returned 404.
  The failed retrieval is documented in the archive manifest and HTTP log;
  no fabricated GIF is presented as original.

The CSS and 101 × 51 GIF banner were recovered unchanged. The three PNG game
resources and `curved-numerals.txt` are the already validated external exports
from the recovered Java data. The bootstrap fetches them relative to its own
module URL and writes their unchanged bytes to MEMFS before C++ starts. No
media is embedded in C++/JS or a `.data` bundle. Missing/corrupt files show an
error naming the resource and keep the restart button disabled. Errors retain
the first specific diagnostic instead of replacing it with a generic abort.

Original source HTML, CSS and banner hashes, the original class provenance,
conversion evidence and adaptations are included in `provenance.json`.
Recovered Java and artwork remain attributed to John Maeda; no new license is
asserted for those works. The original program does not play audio or provide
an active remote scoreboard in the recovered page configuration.

## Timing and controls

Emscripten is **4.0.23**, commit
`7a5d93b50f6a3a35e85a0d2fc9e667b8498e6aed`; its SDL2 port is **2.32.8**. The
port archive SHA-512 is
`e90a78e758d6da76ef1f79de4795e872887124d6a286181a9980163cde11e3b6e34f8f2e6f770dfa4a970a9324d18dab78499849226901f5974ef3342e5b748a`.
The renderer uploads the existing CPU pixels through SDL's software renderer
to Canvas 2D. The external PNG decoder remains `stb_image` 2.30.

The browser loop yields through `emscripten_set_main_loop` with rAF. A 10 ms
accumulator preserves the game's nominal 100 Hz current-ring rotation instead
of advancing once per screen refresh. Absolute game time uses an epoch anchored
to a monotonic clock. When the oldest due tick is over 250 ms late, stale clicks are released
and a single step consumes current elapsed time; thousands of obsolete ticks
are not replayed. Already-started attempts continue to expire while suspended.
The original game chooses its play start when the countdown first completes,
including after a suspension; that model behavior is unchanged.

The same scheduler is now used by native C++, with an equivalent Java clock.
Due ticks run before new input is applied. Explicit resume also discards the
hidden interval, even for a short suspension; the next step uses current time.
Simulation/drawing still run together per substep because the recovered drawing
routine changes state. Only the resulting buffer is presented to the screen.
See the [shared timing specification](timing.md).

Mouse press/release edges are processed individually, even between display
frames. START/AGAIN/NEXT activate on **press**, as in Java; maze clicks keep the
original latch. Both mouse buttons remain accepted. Touch is synthesized once
by SDL, without a second JavaScript click path. Focus loss/hidden documents
release held input. The original J/L angle and I layer shortcuts and the native
R restart shortcut remain available when the canvas has focus. New game is the
historical HTML button outside the canvas.

The clock uses the browser's local time. Its original 12-hour formatting and
alternating colon/space separators are preserved. Deterministic hooks are part
of the shipped WASM so validation tests the delivered binary; state mutation
through these hooks requires the explicit `?test=1` mode, which disables the
automatic loop. Normal play does not use that mode.

## Validation

Tested on macOS arm64 with **Chrome 154.0.8037.58** and **Firefox 155.0**, driven
headlessly by Playwright **1.63.0**. Safari, WebKit and physical mobile devices
have not been tested. Touch checks use browser emulation at device scale 2.

The validator extracts the **actual upload ZIP** into a temporary directory
outside the repository and serves `/gallery/Roulette%20%C3%A9t%C3%A9/` locally.
Navigation/loading use explicit 15-second test timeouts; the application has
20-second resource fetch and 30-second startup timeouts.

| Check | Result in both browsers |
| --- | --- |
| Package and external media | All manifest hashes verified; original HTML/CSS/banner and four converted game files byte-identical |
| Decoding | All three decoded RGBA images match an independent Pillow PNG decode; MEMFS bytes match resource files |
| Game behavior | 800 field states and 46 full-game timeline states exactly match native C++ |
| Canvas pixels | All 27 actual Canvas 2D RGB frames are pixel-identical to native C++ |
| Clock | Original clock formatting matches browser-local time in Pacific/Honolulu, different from host Europe/Paris |
| Timing | 32 checkpoints match Java and native C++ exactly across 30/60/144 Hz and jitter: 401 scheduled ticks over 4 seconds including origin, timed input, gap boundaries, short suspension/resume, long stall and restart |
| Real browser input | Mouse motion/down/up, START, countdown boundary, right button, I shortcut, blur release and new game pass |
| Scaling/touch | Fractional positioning/CSS scaling preserves logical coordinates; DPR 2 touch yields exactly one press and release |
| Network and failures | No external runtime requests or normal-load browser errors; missing/corrupt font, corrupt numeral data and missing WASM show filename-specific errors |

The independent Java comparison also passed for the actual Chrome canvas
captures: 846 exact state rows, 27 frames within the existing C++ tolerances.
The maximum Java raster difference remains **0.8152%**, with at most **123**
pixels outside the bidirectional 3 × 3 color-neighborhood check. This is not a
claim of pixel identity with Java/AWT or a historical browser. Firefox's pixels
match the same native frames exactly. See
[the browser report](../evidence/wasm-validation.json),
[the Java comparison](../evidence/wasm-java-comparison.json), and
[reference provenance](../reference/index.md).

Reproduce after building the package and native reference:

```sh
./tools/compare-native.sh
npm --prefix wasm ci
# If the browser binaries are missing:
(cd wasm && npx playwright install chromium firefox)
ROULETTE_CHROMIUM_CHANNEL=chromium npm --prefix wasm test
# To use an installed Google Chrome instead (as in this validation):
npm --prefix wasm test
python3 tools/compare-native.py native-sdl2/build/comparison/java \
  wasm/build/validation/chromium --report evidence/wasm-java-comparison.json
```

Validation additionally needs Node.js, JDK 17+, a native C++/SDL build environment
and Python with Pillow. The browser validator invokes `tools/compare-timing.sh`
to regenerate the Java/native scheduling references. Use
`ROULETTE_BROWSERS=chromium` or `firefox` to choose one engine. Intermediate
frames and test output stay under `wasm/build/validation/`; selected captures
are preserved in `reference/wasm/`. Earlier captures remain unchanged and are
identified separately from captures after timing unification.

API sources: [Emscripten main loop](https://emscripten.org/docs/porting/emscripten-runtime-environment.html),
[Module/preRun](https://emscripten.org/docs/api_reference/module.html), and
[static deployment](https://emscripten.org/docs/compiling/Deploying-Pages.html).
Pinned SDL selector/input behavior was checked directly in the installed
2.32.8 port's `src/video/emscripten/SDL_emscriptenevents.c`.
