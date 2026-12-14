# Hanabi WebAssembly upload package

Requested on 2026-10-01: a browser port with the original HTML layout and a
ready-to-upload static package. The finished deliverables are:

- `dist/wasm/hanabi/`: complete site, with `index.html` at its root.
- `dist/wasm/hanabi.zip`: the same files, with no extra enclosing directory.
- `dist/wasm/hanabi.zip.sha256`: ZIP integrity checksum.

Upload the **contents** of that directory, or extract the ZIP directly into the
desired directory on a static HTTP(S) host. Nested hosting paths are supported.
Keep the JavaScript, WASM, assets, page images, provenance and notices together.
There is no PHP, JVM, CDN, server-side computation or special isolation header.
The delivered files were tested over HTTP; `file://` is not supported.

## Build and preview

```sh
./build-wasm.sh
./preview-wasm.sh
# Open http://127.0.0.1:8000/
```

Both root scripts work from another current directory. Preview uses Python 3
and binds only to `127.0.0.1`; an optional first argument changes the port.
An extracted ZIP can be previewed with `python3 -m http.server 8000 --bind 127.0.0.1`.

Building requires Git, CMake 3.21+, Python 3 and network access for uncached build
tools. The build selects **Emscripten 4.0.23**, compiler revision
`7a5d93b50f6a3a35e85a0d2fc9e667b8498e6aed`. If unavailable on PATH it installs a
local SDK under ignored `wasm/build-tools/emsdk`. To reuse an existing SDK:

```sh
HANABI_EMSDK=/path/to/emsdk ./build-wasm.sh
```

The existing matching SDK on this host was reused through that environment
variable; no shell startup files were changed. The SDK's SDL2 port is **2.32.8**,
with the source download SHA-512 checked by its pinned port recipe:
`e90a78e758d6da76ef1f79de4795e872887124d6a286181a9980163cde11e3b6e34f8f2e6f770dfa4a970a9324d18dab78499849226901f5974ef3342e5b748a`.

Serve `.wasm` as `application/wasm` and `.js` as `text/javascript` or
`application/javascript`. The HTML retains its original ISO-8859-1 declaration;
do not configure a conflicting charset. `wasm/UPLOAD.txt` is included in the ZIP
with independent upload, preview, controls and provenance instructions.

## Preserved page and explicit adaptations

`archive/pages/index.html` remains byte-identical. The package includes it as
`original-page.html`. The playable `index.html` is generated directly from that
archived HTML, retaining its title, black background, tables, 125-pixel left
column, 400x420 artwork, descriptive paragraphs, instructions, attribution and
2005 copyright. The page's title is restored after SDL initialization.

`main.css` and the 101x51 `common/bannerb.gif` were recovered unchanged; their
provenance is appended to `archive/manifest.jsonl`. The stylesheet references
no additional media. `/black.gif` returned 404. Its two 125x1 decorative spacer
slots use CSS, with the failure documented in `evidence/page-recovery.json`.
No new image is labelled as an original.

Changes to the playable copy are limited to:

- The applet becomes a `canvas` named `canvas`, with a loading/error overlay and
  JavaScript fallback. SDL2's browser backend targets that element.
- Stylesheet and banner paths become local package paths. Historical navigation
  links point explicitly to `https://maedastudio.com` and are not runtime requests.
- The obsolete Java/Safari troubleshooting paragraph becomes current controls
  and a download link to the untouched original HTML.
- Local CSS and a module loader are added for the canvas and startup.

## Shared runtime and external resources

Only the browser adapter is new. It compiles the **same C++11 model, rasterizer,
STB decoder and `Runtime`/`FixedStepClock`** used by the native port. The blocking
SDL loop is replaced by an Emscripten requestAnimationFrame callback. Rendering
uses SDL software presentation into Canvas 2D, without a WebGL context, threads
or Asyncify. The native and Java source implementations are unchanged by this
port. Primary runtime guidance: [Emscripten Module](https://emscripten.org/docs/api_reference/module.html)
and [deployment](https://emscripten.org/docs/compiling/Deploying-Pages.html).

The fourteen original GIFs, modern reference numeral PNG and metrics remain
**independent files** under `assets/`. The loader fetches local relative URLs,
waits for all sixteen downloads and writes their unchanged bytes to MEMFS before
`main`. STB reads ordinary file paths. No media arrays or `.data` bundle replace
the original files. A missing/corrupt file is named in the visible error message.
The reference atlas has the same modern-font limitations as the native port.

The [shared 5 ms timing policy](timing.md) also applies in the browser: scheduled
steps catch up delays through 250 ms; longer gaps clear stale input and rebase.
Old ticks run before new input. Hidden pages stop updates and clear pointer/button/
hover state; elapsed time continues and return rebases without replaying hidden
ticks. Focus loss clears input without pausing. Touch is converted once through
SDL; lifting a finger clears its hovering position. CSS coordinates are mapped
to the logical artwork surface. Civil date comes from the browser's local `Date`,
separately from the monotonic animation clock.

Optional `?date=2026-10-01&seed=1997` parameters provide a reproducible scene.
Read-only diagnostics and mutating fixture entry points support reproducible
checks; mutations are enabled only with `?test=1`, not during ordinary play.

## Validation and limits

```sh
npm ci --prefix wasm
# Chrome is used through the Playwright "chrome" channel by default.
npx --prefix wasm playwright install firefox
npm test --prefix wasm
```

Chrome and Firefox are required by the default checks. WebKit is attempted when
installed; a launch failure is recorded as unavailable, not as a passed test.
`HANABI_BROWSERS=chromium,firefox` selects just those engines. If using Playwright's
bundled Chromium, install it and set `HANABI_CHROMIUM_CHANNEL=chromium`.
Validation also uses JDK 17+, the native build tools and Python 3 with Pillow.
The validator regenerates the independent Java/native references before testing.

`wasm/validate.mjs` extracts the **actual ZIP** under a temporary directory outside
the repository, serves it below `/gallery/Hanabi été/` and checks all package
hashes. On macOS 14.1 arm64, both **Chrome 154.0.8037.58** and **Firefox 155.0** pass:

- 303 state snapshots exactly matching Java/native, including actual schedulers
  at 30/60/144 Hz and with jitter, 1,202 equal steps, stall boundaries and pause.
- 59 full frames sampled from the actual Canvas 2D surface, every RGB pixel
  identical to the native renderer. Native versus Java retains the previously
  documented small raster tolerance; browser versus native is exact.
- Fifteen decoded RGBA images matching independent Pillow decoding, and all
  sixteen MEMFS resource files matching the shipped bytes.
- Real browser mouse press/release, short click, 500 ms hover, drag, blur,
  fractional placement/CSS scaling, simulated touch at DPR 2 without duplicate
  presses, visibility hooks, and disabled test mutation during ordinary play.
- Browser-local dates in Pacific/Honolulu at a controlled UTC instant that falls
  on a different date in Paris, plus local midnight refresh with a live clock.
- Live requestAnimationFrame execution near 200 simulation steps/s, with no stall
  rebase during the measured intervals. Exact rates are in the JSON report.
- No external runtime requests or unexpected HTTP/console errors, and explicit
  errors for missing/corrupt GIFs, corrupt numeral PNG/metrics and missing WASM.

The visibility tests dispatch controlled DOM visibility events; they do not
establish behavior on every mobile operating system. The installed Playwright
WebKit process exits with **Bus error 10 before page load**, so WebKit and Safari
remain unvalidated. Physical touch devices and specific monitor refresh rates
were not tested. None of these tests measures historical 1997 hardware cadence.

Also passed: root preview from `/tmp` with correct JS/WASM MIME types, source
license equality against the selected SDK, native CTest, and all 924 original
Java bytecode frame comparisons. Selected full-page and canvas captures are
indexed under `reference/wasm/`. Machine-readable browser results and the tested
ZIP hash are in `evidence/wasm-validation.json`.

`build-info.json` records the source base commit plus exact compilation/packaging
input hashes. `provenance.json` distinguishes originals and adaptations.
`SHA256SUMS` covers every package file except itself. ZIP entries have fixed
metadata for repeatable packaging. Runtime library notices are included; they
do not assign new rights to the original artwork. No site was uploaded or
published during preparation.
