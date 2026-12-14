# Restoration log

## 2026-10-02 — Analytical figures: request and evidence

**User request:** write a Python program generating figures that demonstrate the
mechanisms discussed in `chasing_sakura_artistic_code_analysis_en.md`.
That supplied analysis is an existing untracked file; it will remain unchanged
and outside this work's commit. The index was empty at initial inspection.

**Implementation decisions:** generate six French-captioned Matplotlib study
sheets, one per section of the analysis, as PNGs and a collected PDF under
`dist/analysis/`. Use the CFR reconstruction as the calculation baseline,
cross-check it against Procyon and the archived classes, and record source hashes,
controlled examples and rendering limits. This is an explanatory model, not a
new port or a historical capture. Keep reproducible code and documentation in Git;
generated exports stay in the existing ignored distribution directory.

**Initial findings:** `warppetals()` starts at the misleadingly named `postarg`
arrays and approaches `posarr`, with remaining distance proportional to
`(1 - t/T)^2`. An initial hypothesis of a color jump at 500 ms was rejected on
reading `IdlePanel3.blend()`: its weight applies to the **first** color, so the
post-capture fade runs from the cursor color toward the imprint. The capture call
itself first writes the final imprint into the background and draws the moving
pink square on the foreground; following updates write the fade into the background.
These layer and weight details will be visible in the sheets without rewriting
the supplied prose.

## 2026-10-02 — Figure implementation and original-bytecode checks

Implemented `tools/generate_analysis_figures.py` with six source-derived sheets,
PDF/PNG exports, optional SVG, seed/DPI/destination options, checked literal-table
parsing and a provenance manifest. Captions distinguish constructed endpoints,
capture locations and event timelines from recovered parameters. Geometry retains
Java float32 arithmetic, truncation, and original integer square vertices; rings
use explicitly identified vector circles. The font comes from recovered bit data.

Added a small research oracle using the unchanged archived classes. The first
run passed 14 comparison groups and 11,954 integer values, including all 360
square orientations at two sizes, six flower configurations, warp endpoints and
intermediates, color/score/font tables, movement/capture boundaries and three AWT
glyph routines. Ten generator invariants also passed. No application port changed.

Inspected all six initial PNGs and checked PDF page count and PNG dimensions.
Shortened long captions, identified the tracked particle explicitly and added a
capture example that disappears into an identically colored ring. Final export
inspection, reproduction from another working directory and documentation review
remain before the local milestone commit.

## 2026-10-02 — Analytical figure milestone verified

Final generation and the original-bytecode oracle pass. Independently regenerated
all six PNGs and the collected PDF from `/tmp`; each is byte-identical to the
repository-working-directory output. Also generated and parsed all six optional
SVGs. Checked source/output SHA-256 manifests, 2400 × 1600 PNG dimensions and
200 dpi metadata. All text bounds lie within the sheet canvases. Rendered and
visually inspected every final PDF page with Poppler; no clipping or overlap
remains. The PDF has six pages. The concise oracle report is retained in
`evidence/analysis-figures-validation.json`; exports and full provenance are in
`dist/analysis/`.

Documented setup, options, each experiment, rendering choices and limits in
`documentation/analysis-figures.md` and added the generator to the English README.
The original analysis is unchanged and remains untracked. The completed generator,
validation harness/report and documentation form one local milestone commit;
no push or publication is performed.

## 2026-10-01 — Request and initial inspection

**User request:** begin restoration of John Maeda's Java game from the supplied
[Chasing Sakura URL](https://maedastudio.com/1998/shisgame2/index.php?category=all&next=exists&prev=exists&this=chasing_sakura),
use the dedicated skill, and stop at a functional Java version with a `.sh`
launcher at the repository root.

**Initial state:** existing Git repository; worktree and index clean; only the
default GitLab README present. No applicable `AGENTS.md` was found. The generic
README was replaced with an English project introduction and layout.

**Implementation decisions:** preserve downloaded artifacts before adapting any
code, cross-check two decompilers against bytecode, keep local milestone commits
as specified by the skill, and do not push. No native or browser port is planned.

The browser retrieval tool could not access the supplied URL. Direct HTTP recovery
with `wget` is the next check; this does not establish that the artwork is missing.

## 2026-10-01 — Recovery and analysis milestone

Direct HTTP retrieval succeeded. Recovered the HTML, all three application classes
and all seven reachable AU resources. Every recovered file has a URL, response log
and SHA-256 entry in `archive/manifest.jsonl`; the class inventory closes the
application dependency graph. `ffprobe` decoded all seven sound headers.

CFR 0.152 and Procyon 0.6.0 reconstructions and complete `javap` reports are saved.
Reviewed the input handlers, arithmetic, rendering, parameters and sound path
construction; findings and intended compatibility decisions are in
[`analysis.md`](analysis.md). The 1998 path, 2005 copyright notice, and 2017
server modification date are documented separately. No original Java source was
recovered. The page parameter typo and ineffective ticket parameter were verified
in both decompilations and bytecode.

Build tools available locally: OpenJDK 25.0.2 and 21, CFR 0.152, Procyon 0.6.0,
and a cached Gradle 9.4.0 distribution. Target desktop bytecode will be Java 21.

## 2026-10-01 — Desktop adaptation and verification

Implemented the Java-only desktop restoration. `GamePanel` retains the recovered
formulas and state machine; `DesktopPanel` replaces the applet thread with an
EDT-owned fixed-step timer and buffered presentation. `FixedStepClock` preserves
immediate press/release steps, processes older ticks before fresh input, bounds
catch-up to 250 ms, and freezes game time while suspended. The civil clock remains
separate. `AssetStore` and `SoundSample` load the extracted PNGs and original AU
files from the installation, with no website request at runtime.

Exported three embedded bitmap tables to grayscale PNGs using
`tools/export_graphics.py`; readback is lossless. The AU resources remain unchanged.
Added `run-java.sh`, an offline JDK-only launcher, and a complete Gradle 9.4.0
wrapper. The wrapper JAR hash matches the official published checksum; the
Gradle distribution checksum is pinned in its properties.

**Checks performed:** 90 behavioral/resource/timing assertions passed, including
30/60/144 Hz callbacks, jitter, 130 ms delays, bounded long stalls, input release,
win/timeout/game-over/restart. The test-only original-class host ran on JDK 21:
812 frames and selected state arrays matched the unchanged archived bytecode
exactly, including idle, collection, win, all lives lost, and restart. These are
controlled comparisons, not historical hardware-speed claims.

**Corrections during validation:** the first build exposed an automated adaptation
replacement that left an obsolete applet sound call; corrected to the local asset
store. Gradle's default JUnit discovery rejected the plain-main checks; `test` now
depends on the actual regression runner and its empty JUnit task is disabled.
The initial GUI smoke check sampled macOS minimization before its transition had
settled. Added explicit iconified-state handling and guarded focus-based resume;
the completed minimize/resume transition then passed with frozen game time.

The live Robot smoke test used the actual 300 × 400 game surface, collected 46
cells by mouse motion, measured 100 simulation ticks over 1005 ms, opened and
started all seven audio clips on the host output device, minimized/resumed,
restarted and closed the window. This validates audio API playback, not a human
listening comparison. See `evidence/gui-smoke.txt` and `reference/java/live-window.png`.
Screen capture and deterministic frame references are restoration outputs, not
historical screenshots. The launcher and relocated distribution were also tested
from `/tmp`, in a path with spaces and with unreachable HTTP proxy endpoints.

**Scope boundary:** no native port, browser port, remote publication, or bundled-JVM
installer was created. The root launcher requires an installed JDK 21 or newer.

**Milestone review:** recovery was committed locally as `6ce7220` under the user's
existing Git identity. Final source review confirms no applet dependency in the
desktop build; `jdeps -s` reports only `java.base` and `java.desktop`. Rechecked all
11 original artifact hashes, all 10 runtime asset hashes and unchanged AU copies.
The final Gradle `check installDist` passed after the lifecycle correction. Generated
classes, distributions and Python caches are excluded from Git. The desktop
restoration, validation evidence and documentation are committed together locally;
no push was performed.

## 2026-10-01 — C++ scope requested

**New user request:** prepare the C++ version with a `.sh` launcher. This explicitly
extends the previous Java-only stopping point. The worktree/index were clean at
`bd90773` on initial inspection. No new `AGENTS.md` applies.

**Implementation decisions:** C++11 with SDL2, using the validated Java game as the
reference. Preserve 300 × 400 coordinates, original external assets and AU audio,
Java's random sequence and arithmetic, and the same 10 ms fixed-step / 250 ms
catch-up policy. Place source and CMake files under `native-sdl2/`, add a root
`run-cpp.sh`, and keep the Java launcher operational. Browser work is outside this
request. Native screenshots and comparison evidence will be recorded separately.

The host has CMake, Apple Clang and SDL2 2.32.70. Existing neighboring Maeda ports
are being inspected for reusable software-raster and image-decoder infrastructure;
any reused code will have its source and revision recorded, and game behavior will
come from this production's recovered Java classes.

## 2026-10-01 — Native implementation and comparison milestone

Implemented the C++11 game, software rasterizer, original-AU audio decoder/mixer,
SDL2 window, root launcher and CMake build. The port uses `desktop/assets/` as its
shared asset source and distributes copies as external files beside the binary.
Vendor provenance is recorded for STB and the small raster helpers reused from
neighboring Maeda restorations. No applet or JVM is involved in native execution.

**Comparison findings:** 814 complete selected model states match the Java
reference, including collection, victory, timeouts, CONT, game over and restart.
All seven PCM sample files match Java Sound byte for byte. Six reference images
have 0.7975–1.5417% differing pixels, primarily software/AWT edge coverage. This
remaining raster difference is measured and disclosed, not called exact fidelity.
30/60/144 Hz, jitter and stalled schedules match the Java clock and game states;
see `evidence/cpp-comparison.json`.

**Corrections:** explicitly promoted the trigonometric float argument to double to
match Java's `Math.cos`; sequenced random draws to avoid C++ operand-order changes.
Supplied an explicit rectangle constructor required by C++11 aggregate rules.
The first real-input automation tried recognizing exact screen colors, which did
not locate the OS-rendered window reliably. It now obtains this process's window
bounds through CoreGraphics; this changes the test harness, not game rendering.

**Validation:** the native rules/resources suite passes, including 180 seconds of
per-tick gameplay to exercise all timeouts. The same suite passes with AddressSanitizer
and UndefinedBehaviorSanitizer. A real Cocoa window and actual audio callback
passed the live smoke sequence, including OS minimization/restoration. Separate
Java Robot input collected 40 cells, toggled sound and closed the native process
normally from `/tmp`; 751 ticks were observed over 7528 ms. This is current-host
measurement, not a claim about original browser performance.

The root shell launcher and a CMake-installed executable with assets also passed
relocation checks from `/tmp` and a directory containing spaces, with no JDK in
PATH. The binary links the host's SDL2 (locally the SDL2-compatible SDL3-backed
library); only SDL2 APIs are used. No bundled-SDL package is claimed.

The scale-2 real-input check also passed (35 cells collected, 521 ticks over
5223 ms), confirming that SDL's coordinate mapping works at a larger window size.
Final input review found that a drag begun on the game surface needed to retain
ownership when crossing into the control strip. The SDL host now routes its
outside release back to the game, preserving the extra release step and clearing
held state; a dedicated real-input check covers this boundary.

All original archive hashes and shared asset hashes remain unchanged. The C++
source is compiled in actual C++11 mode; no modern-only library facilities or
absolute repository paths are embedded in the application. The existing Java
source/build/launcher is unchanged by this milestone.

The final outside-release/scale-2 check passed with 40 collected cells, held input
cleared, and 505 ticks over 5063 ms. The OS minimize/restore/restart/close smoke
also passed after that input fix. These host-input corrections do not change the
model or scheduler that passed the state, PCM, timing and sanitizer comparisons.
The complete native restoration and its evidence are recorded as one verified
local milestone; no push is performed.

## 2026-10-01 — WebAssembly scope and page recovery

**New user request:** prepare a WASM port with a copy of the original HTML and a
ready-to-upload package. This extends the previous desktop scope. The worktree
was clean at `0a7b3f2`. Uploading to a remote server is outside this request.

**Implementation decisions:** reuse the C++11 model, rasterizer, resource decoder
and fixed-step Runtime unchanged. Use Emscripten 4.0.23 with its SDL2 2.32.8 port,
software rendering and a browser adapter. Preserve external graphics/audio,
historical layout, original title and copyright. Supply root build/preview shell
scripts and a static directory/ZIP under `dist/wasm/`.

Recovered the page's explicit `/main.css` and `/common/bannerw.gif` links using
`tools/recover.py`. The stylesheet contains no further external dependencies;
the banner is a valid 101 × 51 GIF. `/white.gif` returns HTTP 404: its two 125 × 1
decorative spacers will be represented in CSS, documented as an adaptation.
Response logs and successful SHA-256 values are in the archive manifest. The
original HTML remains unchanged. Browser infrastructure in the neighboring
Rapid Roulette restoration is used as a reference for packaging and validation.

The pinned SDK is already installed in the neighboring Flora workspace; this
build will select it through an explicit environment variable without modifying
shell startup files. The supplied build script also supports installing its own
pinned SDK. Test plans cover the extracted ZIP at a nested Unicode URL, actual
canvas pixels, shared clock/model states, original AU decoding, input and browser
audio, failure diagnostics, and local-only resource requests.

## 2026-10-01 — Browser implementation and static packaging

Added a separate SDL2 browser host that uses the existing native `Runtime`,
`Game`, rasterizer, STB image loader and original AU decoder/mixer without changes
to those sources. The browser uses Canvas 2D software presentation and a RAF
callback; elapsed monotonic time feeds the same 10 ms accumulator. Civil time is
read independently for the original local clock. Window blur/hidden events pause
simulation and stop active sounds; resuming discards the hidden interval.

SDL2 listens for mouse releases on the whole document, so the adapter records
whether a press began on the canvas. This preserves release outside the artwork
without treating the HTML sound/new-game buttons as artwork releases. SDL's
touch-to-mouse path supplies one input stream. The canvas retains its original
300 × 400 backing size with CSS scaling allowed.

All ten assets are fetched relative to the module URL and copied unchanged into
MEMFS before C++ starts. Missing/invalid files produce filename-specific errors.
Sound is initially off and its first HTML click opens audio within a user gesture.
The HTML adaptation is generated with checked replacements from the archived
page, preserving its tables and original text except obsolete Java advice.

Build/preview scripts and atomic temporary-directory packaging now produce the
site and ZIP, with original HTML, notices, source hashes, provenance and checksums.
Packaging/bootstrap/validation scaffolding was adapted from the neighboring
Rapid Roulette repository at `799d79a0c9c4d7519d79ab45a23814e80aa49a93`; game
logic comes exclusively from this production's validated model. Library notices
match the installed Emscripten revision and SDL2 port. The initial compile needed
the `emscripten/html5.h` declaration for `emscripten_date_now`; after including
that header, the release build succeeded. Browser validation is in progress.

## 2026-10-01 — Browser validation and compatibility corrections

The extracted ZIP passed model, rendering and scheduler comparisons. Actual
browser interaction then found two host-level issues. A fixed-size wrapper could
overlap the HTML controls when the canvas was enlarged by CSS; its size now
follows the canvas. The SDL WebAudio backend rejected the native 128-sample
buffer (`createScriptProcessor` requires at least 256). The shared mixer now
accepts a constructor buffer-size argument; native keeps its 128-sample default,
while WASM requests 1024. Decoding, mixing and all game sources remain unchanged.

The next complete run passed in headless Google Chrome 154.0.8037.58 and Firefox
155.0: 814 model states, six actual canvas frames, seven decoded PCM buffers and
ten unchanged MEMFS resources. All five real Runtime schedules match Java/native
at 1,431 event checkpoints per browser. Live play collects petals, enables sound,
produces nonzero audio callbacks and advances 200 ticks in roughly two seconds.
Missing/corrupt PNG, corrupt AU and missing WASM produce filename-specific errors.
All launch requests remain local under the extracted ZIP's nested Unicode URL.

Final validation strengthens local-time coverage: Honolulu differs from Paris
by 12 hours on the test date and is ambiguous in this artwork's 12-hour clock.
The check now uses Nepal, with a distinct hour and 45-minute offset. Controlled
document visibility events also exercise the actual browser suspension listener.
Full-page and deterministic canvas captures are retained with provenance.

The first native regression smoke ran concurrently with browser tests and missed
its START-state checkpoint although audio and later interaction passed. OS focus
interference is a hypothesis, not a confirmed diagnosis. Rerunning the unchanged
native smoke alone passes every checkpoint, including audio, pause/resume and
close. Its result is retained separately. No native-default behavior was changed.

The final Chrome/Firefox run also passes the strengthened visibility and Nepal
clock checks. Their time-zone names use different valid aliases (`Asia/Katmandu`
and `Asia/Kathmandu`); validation accepts both and independently compares the
rendered clock to local browser time. The final live measurements are 202 ticks
in 2004 ms (Chrome) and 200 in 2000 ms (Firefox). Full results are in
`evidence/wasm-validation.json`, console output in `evidence/wasm-validation.txt`,
and the native regression in `evidence/wasm-native-regression.txt`.

Verified the completed ZIP's 30 file checksums, all compilation/packaging source
hashes, executable root launchers and shell/Python/JavaScript syntax. The root
preview server was started from `/tmp` and checked for correct HTML/JS/WASM/AU
responses. The delivered ZIP is identified by the validation report's SHA-256;
its recorded base commit plus exact input hashes identify the source state before
this milestone commit. Generated builds/ZIPs remain outside Git. This completed
browser adaptation, documentation, references and evidence are committed locally;
no upload or push is performed.

The staged source diff passes whitespace checks; two unmodified upstream license
files retain their original trailing whitespace, confirmed byte-for-byte against
the installed SDK/SDL sources rather than reformatted.
