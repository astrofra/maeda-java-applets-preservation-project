# WebAssembly restoration and upload package

The user requested a browser port with a copy of the original HTML and a package
ready for uploading. The complete static site is `dist/wasm/chasing-sakura/` and
the ZIP is `dist/wasm/chasing-sakura.zip`. The ZIP has `index.html` at its root:
extract/upload all of its contents together. No remote deployment was performed.

## Build, preview and hosting

```sh
./build-wasm.sh
./preview-wasm.sh 8000
# Visit http://127.0.0.1:8000/ ; Ctrl-C stops the local server.
```

Prerequisites: CMake 3.21+, Python 3 and Emscripten 4.0.23. If a matching `emcc`
is not active, the build script uses `SAKURA_EMSDK`, defaulting to
`wasm/build-tools/emsdk`, and installs/activates the pinned version there if
needed. It does not edit shell startup files. The restoration host used the
existing 4.0.23 SDK selected explicitly from the adjacent Flora project. No
absolute development paths appear in the playable site's resource URLs.

Generated objects are in `wasm/build/`. Packaging verifies original/resource
hashes and assembles a complete replacement site through a temporary directory.
The original HTML, library notices, provenance, exact input hashes and package
checksums are included. ZIP timestamps are fixed; source/build identity changes
are intentionally reflected in `build-info.json` and the checksum.

A static HTTP(S) server is sufficient. Serve `.wasm` as `application/wasm` and
`.js` as `text/javascript` or `application/javascript`. No PHP, JVM, SDL install,
CDN, WebGL, threads, Asyncify, COOP or COEP headers are required. Loading through
`file://` is unsupported; the launch page explains the HTTP requirement.
See the package's [upload instructions](../wasm/UPLOAD.txt).

## Historical page and assets

`wasm/package.py` reads `archive/pages/page.html` without changing it. The playable
copy retains its title **oikake zakura**, tables, CSS, banner, game description,
300 × 400 artwork dimensions and **Copyright 2005, John Maeda**. Changes are:

- Replace the applet with a canvas, loading/error message and no-JavaScript note.
- Connect the existing sound/new-game controls to the browser adapter.
- Replace obsolete Java/browser advice with current mouse/touch/audio instructions.
- Resolve stylesheet/banner locally; make historical navigation links absolute.
- Replace two unavailable 125 × 1 `white.gif` spacers with CSS spans.
- Add a local loader/style file and an empty favicon declaration.

`original-page.html` is the byte-identical archival page. It retains original
Java code and historical paths; it is not another playable entry point. Page
CSS and banner are unchanged. Failed spacer recovery and successful file hashes
are recorded in `archive/manifest.jsonl` and copied into `provenance.json`.

The three PNG graphics are documented lossless exports from the original class.
The seven original mu-law AU sounds remain unchanged. Each resource is fetched
from a module-relative URL, then written to MEMFS before C++ initialization.
Media are not compiled into arrays, headers, JS or a `.data` pack. Errors identify
the missing/corrupt filename. Historic links can intentionally leave the site;
gameplay itself has no original-site or CDN dependency.

## Runtime and fidelity

Emscripten **4.0.23**, revision `7a5d93b50f6a3a35e85a0d2fc9e667b8498e6aed`,
selects SDL2 **2.32.8**. Source is actual C++11. The browser compiles the existing
native game, rasterizer, image/AU decoders and `Runtime`. The SDL software renderer
presents its ARGB image through Canvas 2D. STB 2.30 and runtime-library notices
are included; they do not grant additional rights to Maeda's artwork.

The shared accumulator processes 10 ms steps independent of RAF rate. A callback
can catch up at most 250 ms; excess elapsed time is discarded. Press and release
retain the original immediate extra step, after older due steps. Blur/hidden
pauses simulated time, stops sounds and clears held input. Resume resets the
monotonic origin without advancing hidden time. The artwork's civil clock uses
browser-local time separately. Native Java/C++ retain the same policy.

SDL browser input is bound to `#canvas`. The host tracks press ownership so a
release outside the canvas completes a gesture, while clicking HTML controls
does not create an extra game release. Touch uses SDL's single synthesized mouse
stream. Logical coordinates remain 300 × 400 at fractional CSS scales and HiDPI.

Audio uses the same original decoding/mixer. Its SDL output buffer is configurable:
the native default remains 128 samples, while the browser requests 1024 because
WebAudio's ScriptProcessor backend rejects 128. Sound opens on a user gesture.
This adjusts output buffering, not samples, pitch, melody or model timing.

Packaging/bootstrap and test infrastructure were adapted from the neighboring
Rapid Roulette restoration at `799d79a0c9c4d7519d79ab45a23814e80aa49a93`. The game
and timing behavior come from Chasing Sakura's validated model, not that game.

## Reproduce validation

```sh
./run-java.sh --build-only
./run-cpp.sh --build-only
./build-wasm.sh
npm ci --prefix wasm
# Install matching Playwright Firefox if needed:
(cd wasm && npx playwright install firefox)
npm test --prefix wasm
```

Playwright is pinned to 1.63.0. The default runner uses installed Google Chrome
and Playwright Firefox; `SAKURA_BROWSERS=chromium,firefox` selects engines.
`SAKURA_CHROMIUM_CHANNEL` can override the Chrome channel. Python Pillow and a
JDK are needed to regenerate the independent Java/native comparison references.
No npm dependency is included in the uploaded site.

`wasm/validate.mjs` extracts the ZIP into a temporary directory outside the
repository, serves it under `/gallery/Sakura été/`, validates its hashes and
loads the actual package. It compares full model states, Canvas 2D pixels,
decoded PCM, MEMFS bytes and actual shared scheduler outputs. Browser timeouts
are explicit. Live RAF, pointer/button ownership, touch, CSS scaling, audio,
local clock and missing/corrupt resources are tested separately from imposed
timestamp comparisons. Test-only mutation exports require `?test=1`; normal play
uses RAF and current time. Reports and captures identify these two modes.

Validated on macOS arm64 with headless **Google Chrome 154.0.8037.58** and
**Firefox 155.0**. Both reproduce 814 full selected model states, six actual
canvas frames identical to native C++, all seven decoded PCM buffers, and all ten
resource files in MEMFS. The five clock scenarios compare 1,431 event states per
browser: 30/60/144 Hz, jitter and long stalls, including input and suspension.
Live RAF measurements produce 200–202 simulation ticks in approximately two seconds.
Browser audio callbacks contain nonzero samples during actual interactive play.
The time-zone check uses Nepal (UTC+05:45), avoiding a 12-hour display ambiguity
with the host. Browser lifecycle events and touch are controlled simulations.

The root preview launcher was exercised from `/tmp` and served the correct JS,
WASM and audio MIME types. The native C++ build and live audio/input/minimize/
restore/close check also pass after making its audio buffer parameter configurable.

Validation results are recorded in [the machine-readable report](../evidence/wasm-validation.json)
and [reference provenance](../reference/index.md). The browser's Canvas 2D output
can be identical to C++ while differing from Java AWT edge coverage: the measured
Java/native raster difference remains 0.7975–1.5417% for these six frames.
See [the C++ report](cpp-restoration.md). No historical browser speed, real mobile
hardware, Safari application or physical speaker listening test is claimed.

Implementation references: [Emscripten Module and preRun](https://emscripten.org/docs/api_reference/module.html),
[runtime loop](https://emscripten.org/docs/porting/emscripten-runtime-environment.html),
[static deployment](https://emscripten.org/docs/compiling/Deploying-Pages.html).
