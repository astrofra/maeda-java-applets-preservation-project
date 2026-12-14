# Restoration log

## 2026-10-02 — Request and initial inspection

The user requested recovery of John Maeda's calendar from
<https://maedastudio.com/1997/cal2/index.php?category=all&next=exists&prev=exists&this=line_calendar>,
decompilation and a Java desktop restoration, stopping after a launchable `.sh`
is written. Fidelity to the recovered programming style is the primary constraint.
The user then explicitly emphasized that the desktop version must work; compilation,
rendering and interaction checks are therefore part of the requested restoration.
No native port, browser port, bundled runtime or publishing is requested.

The existing Git repository contained only the default English GitLab README,
with no staged or unstaged changes. No applicable AGENTS.md was found.
The installed tools are OpenJDK/Javac 25.0.2, CFR 0.152 and Procyon 0.6.0.
The macOS system Java locator does not detect this Homebrew JDK, although the
Java executables are available on PATH; the launcher must account for that.

The URL could not be fetched by the web reading tool. Direct HTTPS recovery
with wget succeeded. The downloaded HTML is being inspected before archiving.

Implementation decisions: preserve downloaded bytes and both decompilations;
adapt only a separate desktop copy; keep external media; maintain a method-level
correspondence and deviation record. Verification must distinguish static,
headless and live GUI evidence. Milestone commits remain local.

## 2026-10-02 — Recovery and decompilation milestone

Verified the page title, `cal1.class` (not `cal2`), dimensions and HTML parameter.
Recovered the single application class and both GIFs from that same directory.
The static class dependency graph is closed; inspection of `init()` identifies
only those two asset loads and no reflection or dynamically constructed paths.
The original assets decode successfully with Pillow, with one frame each.

Recorded four successful downloads with HTTP responses and SHA-256 hashes in
`archive/manifest.jsonl`. Preserved CFR 0.152 and Procyon 0.6.0 outputs and full
`javap -c -p -verbose` output. Checked significant decompiler differences against
bytecode; findings and preserved algorithmic oddities are in `source-findings.md`.
The original class format is 45.3. No original `.java` source is claimed.

Decision: use CFR as baseline and provide a small AWT desktop compatibility
container. Keep the time-based 30 ms sleep loop, marshal updates to the event
thread, replace forced thread termination and cached screen graphics, and keep
all graphical calculations unchanged. A comparison against the original class
on this JVM will test state and pixels, in addition to a live desktop smoke test.

## 2026-10-02 — Desktop restoration and verification

Created a CFR-derived `cal1` and two separate desktop support classes. Kept all
16 recovered methods and every field; a structural comparison verifies that
10 methods are textually unchanged. The six modified methods concern thread
termination, update ownership, transient graphics and presentation. All changes
are listed in `fidelity.md`. The root README documents the final launcher
interface, to be implemented as the last deliverable.

The existing cached Gradle 9.4.0 Wrapper from a neighboring project was reused,
with its pinned distribution SHA-256. Build JDK: Homebrew 25.0.2; bytecode target:
21. The runtime depends only on `java.base` and `java.desktop`. The launcher will
use plain JDK tools so a first-time Gradle download is not needed to launch.

`verifyRestoration` loads the archived binary in a separate classloader and
compares it with the restoration. All 1,202 tested `magicfun` inputs, 57 complete
primitive/array/string state comparisons and 41 frames passed. Calendar math,
zoom boundaries, drag, release, edge coordinates and exposure repaint are covered.
Original GIFs and all archive manifest hashes were rechecked unchanged.

`verifyWindow` opened a live AWT window and exercised its actual engine using
synthetic AWT events: zoom advances and returns, drag is forwarded, focus/minimize
notifications release held input, and close terminates the engine. The test does
not claim manual/physical mouse input or OS minimize-animation coverage.

A copy of the JAR and GIFs was launched from a temporary path containing spaces
with `/` as working directory. It initialized successfully; that startup process
was then terminated by the check. Normal close was separately checked above.
Reports are preserved in `evidence/`. The overview and three magnification
exports were visually inspected; their provenance is recorded in `reference/`.
No historical screenshot, standalone runtime or other platform validation is
claimed. No original Java source was recovered; all source status remains explicit.

## 2026-10-02 — Launch script and stopping point

Created executable `run.sh` as the final deliverable. It discovers a local JDK
21 or later (including the Homebrew installation missed by macOS java_home),
compiles the three production sources with `--release 21`, copies the unchanged
GIFs beside its JAR, and launches from an installation-relative asset directory.
`--build-only` permits compilation without opening the window. No download,
Gradle installation, native port or bundled runtime is needed by this script.

`bash -n run.sh` passed and `./run.sh --build-only` successfully produced the JAR
and external assets using the local JDK. The environment emitted a pre-existing
C.UTF-8 locale warning and expected Java deprecation notes; neither prevented
the successful build. The launcher was not used to open another window after
its creation. All live window checks were completed before this final step.

Milestones are stored in local Git commits with the user's configured identity;
no push was performed. Work stops at the verified Java desktop launch script,
as requested. Broader packaging and additional ports remain outside scope.
