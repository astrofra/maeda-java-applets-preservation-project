# Rapid Roulette restoration log

## 2026-10-01 — Scope and initial inspection

- User request: recover John Maeda's Rapid Roulette from the supplied [Maeda Studio page](https://maedastudio.com/1998/shisgame4/index.php?category=all&next=exists&prev=exists&this=rapid_roulette), apply the dedicated restoration skill, and stop when the Java version works with a launch shell script at the repository root.
- The existing Git repository contains an initial README and has a clean working tree and index. No applicable AGENTS.md was found.
- Environment: macOS arm64; Homebrew OpenJDK 25.0.2 is available on PATH. The system java_home locator does not discover this installation.
- Implementation scope: preserve the retrieved originals, inspect and cross-decompile the applet, adapt a copy to Java desktop, validate its behavior, and create local milestone commits using the configured Git identity. Native and web ports are outside the requested scope.
- The web reader could not open the supplied URL; direct retrieval with wget is the next recovery step.

## 2026-10-01 — Recovery and analysis milestone

- Recovered the page and all four application classes: `shisgame4`, `game4panel`, `IdlePanel5`, `twod`. Structural inspection reports no missing application dependencies. Originals, HTTP response logs, and SHA-256 provenance are preserved in `archive/` and `evidence/`.
- Identity: page title and applet agree on Rapid Roulette / Game #4, with a 500 × 250 logical surface. The URL groups the work under 1998; the page says Copyright 2005. The server's 2017 Last-Modified values are hosting metadata, not proven creation or compilation dates. Class version is 45.3.
- CFR 0.152 and Procyon 0.6.0 independently recover the same rules, event handling, initialization order, timing constants, and embedded graphic tables; `javap -c -p -verbose` provides the bytecode reference.
- Rules: 16 concentric layers; player starts at layer 1; successful clicks advance, missed clicks retreat; 1.5-second countdown, 60 seconds per attempt, three lives, and score based on seconds remaining. Horizontal cursor offset controls the current ring; the page's general description of cursor distance is less specific than the implementation. Original J/L angular adjustments and I advance shortcut are present.
- No external images are loaded. Shiseido and John Maeda marks and the pixel alphabet are embedded arrays. Audio loading/playback methods have no callers in the reachable game path: `sounds` is absent, and even toggling the flag never loads or triggers a sound. The Java adaptation will retain silent gameplay and omit unreachable applet audio plumbing; it will not fabricate audio assets.
- HTML provides `ticket=12157`, `hqcolorp=true`, `hqsoundp=true`. The original constructs the panel before parsing `ticket`, so its effective ticket is 0. `topgamers` is absent. Preserve these effective settings rather than silently repairing historical behavior.
- Implementation decision: preserve the CFR game logic and graphic tables in a separate desktop copy, replace the applet host and unsafe worker thread with Swing listeners and an EDT timer, and use a fixed 500 × 250 buffered image. The root launcher will compile with the local JDK without network access; Gradle will remain an alternative build path. No JVM bundle is requested.

## 2026-10-01 — Functional Java and validation milestone

- Recovery/analysis committed locally as `b941994`, using the existing configured Git identity. Original/decompiler whitespace was deliberately preserved; authored documentation and tools passed whitespace checks.
- Implemented the separate Java desktop copy, root `run.sh`, and Gradle Wrapper. The launcher needs only JDK 17+ and produces an executable JAR. Gradle uses the available JDK 25 and targets Java 17 bytecode. Wrapper JAR and distribution checksums match the values retrieved directly from Gradle.
- Retained original game formulas, pixel alphabet, curved numerals, logo data and state transitions. Replaced the unsafe thread/direct screen rendering with a Swing timer and buffered image, and moved input to listeners. Elapsed durations are monotonic; civil time remains separate.
- Corrected one adaptation build error while disposing an image graphics context (`sg`, not `g`). Subsequent compilation and checks passed. Added a final-layer guard after identifying that the original I shortcut plus a click could index beyond the ring arrays; this is covered by a regression check.
- `gradlew --offline check installDist` passed. Deterministic checks cover initialization/embedded graphics, exact countdown threshold, horizontal speeds, keyboard controls, successful and missed crossings, click latch, WIN/NEXT/scoring, all lives and GAME OVER, restart, and paint isolation.
- `gradlew --offline guiSmoke` passed on a visible macOS window: native dimensions, START and countdown, live animation, press/drag/release, focus loss, New game, minimize/restore, and normal close. The JVM exited without forcing `System.exit` on the success path.
- An isolated reference probe runs the unmodified archived bytecode with a minimal local Applet host and a BufferedImage backend. The original worker is never started. Across 800 controlled maze frames, every pixel hash and recorded ring state matches the restored code, including 8 successful and 11 missed crossings. This is a modern rendering of the original bytecode, not a historical screenshot.
- The root launcher built and ran its help command from `/tmp` with macOS sandbox network access denied. The resulting JAR then passed the full native-window smoke scenario from `/tmp` under the same network denial. `jdeps` lists only `java.base,java.desktop`; production sources contain no Applet, network or legacy-thread dependency.
- Inspected the generated START, play and live screen images. Captures, original-bytecode comparison images, conditions, and commands are documented in `reference/index.md` and `documentation/validation.md`. Verified every archived file against its recorded SHA-256.
- User-requested stopping point reached: functional Java with root shell launcher. No C++/SDL, WASM port, runtime bundle, or push performed. Only macOS arm64 / JDK 25 execution is validated; other platform/runtime combinations remain untested.

### Validation correction before commit

The first offline GUI run failed its synthetic focus-loss assertion: AWT can discard that event when the test window was not granted native focus. The harness now invokes the registered focus-loss listener explicitly (production code is unchanged). The corrected native GUI check passed, including a subsequent run from `/tmp` with network denied and normal JVM exit. This tests the actual registered cleanup handler, not an OS focus transfer.

## 2026-10-01 — C++ port requested

- New user request: prepare the C++ version of Rapid Roulette and a shell launcher. This extends the earlier Java-only stopping point. The repository and index are clean at the start (`a5ae390`).
- Re-read the updated restoration skill and C++/SDL reference. Implementation choices: actual C++11, SDL2, a software framebuffer at the original 500 × 250 size, and `run-cpp.sh` alongside the existing Java launcher.
- The updated skill records a preference for separate media files and vendored stb_image. This artwork's logos and font are embedded in the recovered class rather than separate downloaded media; export them reproducibly to PNG resources for the C++ port, retaining the archive and working Java reference unchanged. Curved numeral drawing commands will also be stored as an external data file.
- Available environment: macOS arm64, Apple Clang 15.0.0, CMake 3.31.3, SDL2 2.32.70. No other platform is assumed tested.
- Plan to compare the C++ state and frames against controlled Java runs, including the existing 800-frame scenario, and separately test the SDL event loop and launcher from another working directory.

### Native resource milestone

- Exported the two original logos and the 215 × 7 font atlas using the existing Java decoder. All three PNGs decode to precisely the exported source pixels. Exported the ten curved-numeral command rows verbatim as text. Recorded SHA-256 and provenance in `evidence/native-assets.json`.
- Added a pinned, unmodified copy of stb_image 2.30 and its license from the existing local Flora preservation project; both hashes match its recorded upstream revision. The decoder will be compiled in one translation unit; media stays outside the executable.
- Assets are a reproducible conversion of embedded original class data, not newly invented artwork or independently recovered image files. The Java version and archived originals are unchanged.

### Functional C++ milestone

- Added the C++11 model, handwritten software ellipse/arc rasterizer, external PNG/data loader, SDL2 application/event loop, CMake build and root `run-cpp.sh`. The existing Java launcher remains unchanged. Resource loading is relative to the executable; no Java or network access is required for native builds or execution.
- Preserved Java's random generator, float/int arithmetic and state transitions. Added explicit integer wrap and float-cast handling where long-running angles could otherwise trigger C++ undefined behavior. Reused the Java restoration's final-layer guard.
- Native Release tests passed. Independently executed Java and C++ traces match for all 800 maze frames and all 46 scripted timeline states, including 8 successful and 11 missed crossings. Compared 27 raster outputs; maximum differing pixels are 0.8152%, with at most 123 pixels outside the bidirectional 3 × 3 neighborhood check. This is a measured approximate raster match, not a claim of pixel identity.
- The first raster implementation sampled at half-pixel centers and differed by roughly 3.4%. Switching to integer-coordinate sampling substantially improved agreement with AWT. Original bitmapped media and text data are exported exactly; curved primitive rasterization remains independently implemented.
- Debug AddressSanitizer/UndefinedBehaviorSanitizer builds initially exposed missing out-of-class definitions for C++11 static constants. Fixed them; sanitizer model tests then passed, including explicit overflow and very-long-suspension cases.
- A real SDL window passed the automated START/countdown, live rotation, queued press/drag/release, focus handler, actual minimize/restore, external New game and close scenario. The root native launcher passed the same visible test from `/tmp` with macOS sandbox network access denied.
- Selected native/Java frames are preserved separately; all PNG reference conversions were checked lossless, and archive/native-asset hashes were reverified. Detailed scope, commands, tolerance, dependencies and tested-platform limits are in `documentation/native-port.md`.
- Relocated the executable plus assets into a temporary directory containing spaces, launched it from `/tmp` with network denied, and verified a nonempty frame export. Deliberately removing the copied font produced the expected explicit error; no placeholder was substituted.
- This is a native source-build deliverable using installed SDL2, not a bundled application package. Tested platform: macOS arm64 only. No WASM port or push was performed.

## 2026-10-01 — Browser port and upload package requested

- New user request: prepare a WASM port with a copy of the original HTML and a ready-to-upload package. Initial repository/index are clean at `6b21c12`.
- Re-read the dedicated skill and WASM workflow. Reuse the validated C++11 game, rasterizer and STB loader; isolate browser input/scheduling in `wasm/`. Keep Java and native entry points unchanged.
- The original page is already archived. Recover its CSS and decorative images with provenance, derive the playable page from that HTML, and include the untouched HTML in the package. A missing decorative spacer may be reproduced only as documented CSS layout.
- Implementation choices: pinned Emscripten 4.0.23 / SDL2 port, Canvas 2D software rendering, separate resource files fetched into MEMFS before startup, relative package URLs, a complete static directory and ZIP under `dist/wasm/`, and root build/preview shell scripts. No upload or publication is requested.
- Validate the extracted ZIP under a nested URL outside the repository, browser input including scaling/touch, civil time, missing/corrupt resources, and deterministic states/pixels against the C++ reference.

- Recovery complete: `main.css` (2,001 bytes) and `bannerw.gif` (101 × 51,
  1,614 bytes) passed text/image checks and were archived unchanged with hashes
  and HTTP evidence. The CSS has no further URL dependencies. `/white.gif`
  returns HTTP 404; its two 125 × 1 decorative spacers will be CSS spans, with
  no invented original image. See the appended archive manifest records.

- Browser implementation complete: separate C++11 adapter, pinned Emscripten
  4.0.23 / SDL2 2.32.8, software Canvas 2D, unchanged shared game/raster/loader,
  external PNG/text fetches into MEMFS, relative URLs and root build/preview
  scripts. Reused an existing pinned SDK through `ROULETTE_EMSDK`; no shell
  profiles or desktop sources were changed.
- Preserve the game's 10 ms simulation cadence with an accumulator. Controlled
  30/60/144 Hz schedules produce identical state; gaps over 250 ms release input
  and consume elapsed time without replaying old clicks. SDL handles the single
  touch-to-mouse path; all original mouse buttons and key repeat remain valid.
- The first clock assertion incorrectly expected 24-hour text with permanent
  colons. Source inspection confirmed the original 12-hour clock and blinking
  separators. Corrected the test, preserving the model. Failure-path validation
  also caught an abort overwriting the useful WASM filename; the bootstrap now
  retains the first specific error.
- Both Chrome 154.0.8037.58 and Firefox 155.0 passed extracted-ZIP tests outside
  the repository under a nested path with spaces/Unicode: 846 exact native state
  rows, 27 pixel-identical native canvas frames, independent RGBA decode checks,
  resource byte hashes, real mouse/keyboard input, scaling, touch at DPR 2,
  restart, blur, local Honolulu clock, scheduling and deliberate missing/corrupt
  resources. No external runtime requests or normal-load browser errors.
- Actual Chrome canvas frames were compared directly to the independent Java
  outputs: same 846 states and original native tolerance results, maximum
  0.8152% changed pixels and 123 outside the 3 × 3 neighborhood check. This
  remains an approximate Java raster match. Safari/WebKit and physical mobiles
  are untested. Captures were visually inspected and saved under reference/wasm.
- Package contains the historical HTML unchanged alongside its playable copy,
  original CSS/banner, all game resources, JS/WASM, runtime notices, provenance,
  build input hashes, file checksums and upload instructions. The six copied
  runtime notices match the pinned SDK/SDL bytes. Both root shell scripts were
  exercised from /tmp. Documentation: `documentation/wasm-port.md`;
  machine-readable results: `evidence/wasm-validation.json` and
  `evidence/wasm-java-comparison.json`. No upload or push performed.
- Final delivery check: rebuilding through the root script from /tmp produced
  the exact validated ZIP hash again (24 files, 324,325 bytes). The preview
  launcher served HTML, JavaScript and WASM with accepted MIME types from /tmp;
  its temporary server was then stopped. All packaged source identity hashes
  still match the final source files. The original archive's whitespace and
  HTTP log formatting remain untouched despite Git's whitespace warnings.

## 2026-10-01 — Unify timing across Java, native C++ and WebAssembly

- User asks to unify the versions after the cadence limitation was explained,
  and additionally requests recording the lesson in the dedicated SKILL.md.
  Start from clean commit `5442b32`.
- Confirmed: the selected ring advances once per simulation call; Java targets
  a 10 ms Swing timer without catch-up, native C++ waits 10 ms after its update,
  and only WASM currently has a fixed-step accumulator. Previous deterministic
  render tests alone do not establish equal speed under real callback cadences.
- Implementation decision: one shared C++ timing/runtime policy for native and
  WASM, its equivalent Java host policy, fixed 10 ms ticks, catch-up for ordinary
  delays, the same >250 ms gap handling, and explicit suspension/resume rules.
  Catch up before applying new input so recent pointer state cannot affect old
  ticks, and retain original immediate press/release behavior in all hosts.
- Add common cadence/jitter/input/suspension scenarios that compare the actual
  Java host and shared native/browser runtime. Rebuild and revalidate the upload
  ZIP and desktop launchers, preserving archived originals and prior captures.
- Core integration: native C++ and WASM now call the same `GameLoop` and
  `FixedStepClock` headers. Java's timer uses the equivalent `FixedStepClock`;
  model updates receive the scheduled timestamp, while Swing paint only shows
  the last buffer. Ordinary input first settles due ticks, then preserves the
  original immediate press/release step. Explicit resumes perform one current
  update rather than replaying minimized/hidden time, even for a short pause.
- Cross-port verification passed: 32 checkpoints from actual Java host/listener
  and native/shared runtime paths match at 30/60/144 Hz and with 2–120 ms jitter.
  Each four-second schedule performs 401 regular ticks including its origin.
  Also checked overdue thresholds 250/251 ms, short suspension, ignored paused
  input, a long stall/time-out, life decrement, restart between ticks and blur.
  Both tested WASM browsers reproduce the exact same trace hash; see
  `evidence/timing-comparison.json` and `evidence/wasm-validation.json`.
- Regression validation passed: Java offline Gradle check/installDist, Java
  visible-window smoke, native model comparison and SDL smoke, and the updated
  extracted ZIP in Chrome 154.0.8037.58 / Firefox 155.0. The existing 846 model
  states and 27 canvas/native frames still match; the Java raster tolerance is
  unchanged. These callback schedules are controlled tests, not claims of
  switching physical displays between refresh rates. Documentation now states
  the intentional normalization versus unknown historical browser pacing.
- Updated `~/.codex/skills/reactivate-maeda-java/SKILL.md` at the user's explicit
  request, following skill-creator guidance. Added the fixed-substep/accumulator
  pattern, preservation of integer calculations, separation from presentation,
  bounded catch-up, input ordering, shared port policy and meaningful timing
  tests. The skill validator passes. This skill directory is outside Git; no
  repository was initialized for it.
- Preserved earlier browser captures and their original validation report
  (`wasm-validation-initial.json` from `5442b32`). New captures use distinct
  `timing-unified-*` names. The root Java launcher JAR and complete WASM directory
  and ZIP were regenerated; no upload or push is part of this work.

## 2026-10-01 — Confirm the requested native version and shell launcher

- User requested the C++ Rapid Roulette version with a `.sh` launcher from a
  conversation whose working directory was the Hanabi repository, then asked to
  continue after an interruption. Located this separate Rapid Roulette repository
  with a clean worktree/index at `4d86dd8`. The requested C++11/SDL2 application,
  external resources and executable root `run-cpp.sh` already exist here.
- Implementation decision: reuse and verify this completed port. No duplicate
  port was created in Hanabi, and no runtime changes were needed. This entry
  summarizes the checks performed during the current continuation.
- Reconfigured and built Release with CMake; the model uses actual `-std=c++11`.
  CTest's game-rules check passed. `tools/compare-timing.sh` again produced 32
  identical Java/native checkpoints at 30/60/144 Hz and with jitter, input,
  stalls and suspension; its preserved report is unchanged.
- `tools/compare-native.sh` again matched all 800 maze and 46 timeline states.
  All 27 compared frames passed the documented tolerance: maximum 0.8152%
  changed pixels and 123 pixels outside the bidirectional 3 × 3 neighborhood
  check. Regenerated outputs remain under `native-sdl2/build/`.
- Ran `/Users/fra/dev/maeda-game-rapid-roulette/run-cpp.sh --smoke-test` from
  `/tmp` using macOS `sandbox-exec` with network access denied. The real SDL
  window passed countdown, motion, click/drag/release, focus-loss handler,
  native minimize/restore, New game and close. Inspected a fresh game-surface
  capture saved in the ignored build directory; earlier references were preserved.
- `otool -L` confirms the executable uses the installed SDL2-compatible library,
  libc++ and libSystem, with no JVM. Scope remains the source-build launcher on
  macOS arm64, requiring CMake, a compiler and SDL2; this is not a bundled app.
  No changes to Hanabi, uploads or pushes were performed.
