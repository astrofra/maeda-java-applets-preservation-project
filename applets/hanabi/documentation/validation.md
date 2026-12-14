# Java validation — 2026-10-01

Test platform: macOS 14.1, arm64, Homebrew OpenJDK 25.0.2, Gradle 9.4.0.
Build target: Java 17 class format. Only the installed JDK 25 was executed.

**Subsequent timing audit:** the rendering and lifecycle checks below remain
valid, but do not validate equivalent execution speed. The callback-based
scheduler has no fixed-step catch-up, and elapsed animation time continues while
minimized. See [timing-audit.md](timing-audit.md) for controlled and live measurements.

## Commands and results

- `./run.sh --help`: compiles the six desktop source files and builds an
  executable JAR using only JDK tools. No Gradle download is required.
- `/absolute/path/to/run.sh --date 2026-10-01 --seed 1997`, with `/tmp` as the
  working directory: a real window opened successfully. This first exploratory
  launch was terminated explicitly; normal closure was tested separately below.
- `./desktop/gradlew -p desktop --offline --no-daemon check installDist`: passed.
  See `evidence/java-validation.txt`. There are no JUnit tests; `check` runs the
  dependency-free executable `RestorationTest` through `verifyRestoration`.
- `./desktop/gradlew -p desktop --offline --no-daemon guiSmoke`: passed in a
  real graphical session. The same GUI harness also passed against a copy of the
  standalone JAR in a temporary directory containing spaces, outside the repository.
  See `evidence/java-gui-validation.txt`. The process exited with status 0 without
  calling `System.exit` on success, demonstrating no surviving animation worker.
- `jdeps --multi-release 17 --print-module-deps desktop/build/launcher/hanabi-calendar.jar`:
  only `java.base,java.desktop`. No Applet runtime dependency.
- Every archive SHA-256 and size matches the manifest. All fourteen GIFs inside
  the launcher JAR are byte-identical to their archived originals.

## Behavioral and fidelity checks

The executable tests cover the Sunday-based calendar week across month/year
boundaries, leap day and date refresh; the 500 ms hover fuse; short press/release
between ticks; drag coordinates; complete animation/recovery; repaint without
simulation advancement; timer start/stop and input reset.

For each of seven firework types and four random seeds, 33 sampled times include
phase boundaries, fades, recovery and return to idle: **924 frames match pixel
for pixel against the actual recovered `hanabi.class`** on the same JVM and
rasterizer. A separate class loader executes that original rendering class with
the desktop context, without running the old applet or its worker thread. The
original recovery timestamp is normalized to the same supplied frame time,
reflecting the documented monotonic-clock adaptation. This test confirms the
rendering reconstruction, including the two decompiler corrections; it does not
claim equivalence to historical browser font rasterization or timing.

The GUI test opens an actual 400 × 420 content surface, verifies live animation,
dispatches press/drag/release and focus-loss AWT events, minimizes/restores the
native window and sends normal window-close. Input is programmatically dispatched,
not a claim of a manual mouse play session. A Robot screen capture restricted to
the application's content was inspected: artwork, calendar, flame and animated
number are visible. Selected screenshots are indexed in `reference/index.md`.

## Corrections found during validation

- The first Gradle setup put executable checks in the conventional test source
  set, whose default test task could not discover them. A dedicated `validation`
  source set and JavaExec task now make execution explicit, without test libraries.
- The first GUI check allowed only 250 ms for minimizing. macOS delivered the
  iconify event after its Dock animation; allowing a bounded 3-second wait
  resolved the harness failure. The application lifecycle code required no change.
- Wget applies HTTP `Last-Modified` to downloaded file mtimes. The initial
  provenance script incorrectly treated those 2017 timestamps as retrieval times.
  The manifest now takes retrieval time from the saved HTTP response Date (2026-10-01),
  records that basis explicitly, and preserves Last-Modified as a separate field.

## Scope and limits

Normal build and execution contain no network operations or website URLs, and all
resources are local. Gradle checks were run in offline mode with a cached Wrapper.
Networking was not disabled system-wide. The Java runtime is installed locally,
not bundled. No Windows/Linux run, alternate CPU/JVM validation, native port or
historical browser screenshot comparison was performed.
