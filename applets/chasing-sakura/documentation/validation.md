# Validation

## Automated behavioral checks

```sh
./desktop/gradlew -p desktop check installDist
```

The plain-Java `RestorationChecks` suite performs 90 assertions and fails the
Gradle build on failure. The JUnit-discovery task is disabled because no JUnit
suite or dependency is used; `test` delegates to this same regression runner.
Checks cover all ten runtime resources, the reachable melody notes, 120-cell
collection, scoring, shrinking petals, CONT, three timeouts, game over, restart,
render-only painting, input cleanup and timer shutdown.

The real `FixedStepClock` is exercised with 30/60/144 Hz callbacks, jitter and
130 ms delays, with timed input and a one-second suspension. State, positions,
angles and clocks agree after 400 ticks. A separate two-second stall is limited
to 25 ticks, explicitly discarding 1750 ms. Historical rendering cost is unknown.

## Compare against unchanged archived bytecode

A JDK retaining `java.applet.Applet` is needed **only for this research harness**;
JDK 21 was used. The application itself has no applet dependency.

```sh
./run-java.sh --build-only
mkdir -p desktop/build/oracle
"$JDK21_HOME/bin/javac" -cp archive/classes:desktop/build/standalone/classes \
  -d desktop/build/oracle tools/validation/OriginalComparison.java
"$JDK21_HOME/bin/java" \
  -cp desktop/build/oracle:archive/classes:desktop/build/standalone/classes \
  OriginalComparison
```

Set `JDK21_HOME` to the location of JDK 21. The test host subclasses the original
`game2panel.class`, overriding image allocation and clock input only. It does not
recompile or replace the original engine. Both engines receive seed 1234 and the
same timestamps and pointer events. **812 rendered frames are pixel-identical**;
selected game-state arrays and scalars also match. This includes all state
transitions used by the recovered page. This does not validate a historical
browser's actual frame cadence, obsolete leaderboard integrations or unused
full-bank sound paths.

## Live window, input and audio

```sh
javac --release 21 -cp desktop/build/standalone/classes \
  -d desktop/build/oracle tools/validation/GuiSmoke.java
java -cp desktop/build/oracle:desktop/build/standalone/classes \
  GuiSmoke reference/java/live-window.png
```

This test opens a real window and uses `Robot` to move the pointer and click.
It requires a graphical session and the OS permissions needed for input/capture.
On macOS arm64 with OpenJDK 25.0.2 it collected 46 cells and observed 100 ticks
over 1005 ms. It opened and started each of the seven original sound samples on
the actual output device, toggled sound, minimized/resumed with frozen game time,
restarted, captured the window and verified close/timer shutdown. The process
then exited naturally. Audio playback was API-verified, not assessed by a human
listener. Reports are in `evidence/gui-smoke.txt`.

## Launch and relocation

```sh
python3 tools/validation/launch_checks.py
```

After the builds above, this starts the root launcher from `/tmp`, then copies the
complete Gradle distribution into a temporary directory with spaces and starts it
there. Both expose live AWT threads with no startup exceptions. Invalid HTTP and
HTTPS proxy endpoints are supplied as an additional resource-independence check;
this is not an OS-level network sandbox. Source inspection confirms no runtime
network access. These two smoke processes are terminated after inspection;
ordinary window-close behavior is tested separately by `GuiSmoke`.

## Assets and reproducibility

`tools/export_graphics.py` exports the class's original bitmap tables to PNG
(Python/Pillow needed only for regeneration). AU files are unchanged. Hashes for
runtime assets are in `evidence/runtime-assets.json`; original acquisition hashes
and URLs are in `archive/manifest.jsonl`. The official Gradle 9.4.0 wrapper JAR
checksum is `55243ef57851f12b070ad14f7f5bb8302daceeebc5bce5ece5fa6edb23e1145c`,
verified against `https://services.gradle.org/distributions/gradle-9.4.0-wrapper.jar.sha256`.
The distribution ZIP checksum is pinned in the wrapper properties.

JDK 25.0.2 compiled with `--release 21`; `jdeps -s` reports only `java.base` and
`java.desktop`. No external Java library, original website or applet plugin is
required to launch. Bundled-runtime packaging, Windows/Linux host behavior and
other display hardware remain untested and are outside this delivery.
