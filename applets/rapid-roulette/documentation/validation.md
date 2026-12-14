# Java validation — 2026-10-01

Environment: macOS arm64, Homebrew OpenJDK 25.0.2, Gradle 9.4.0. Production compilation uses `--release 17` (class version 61). Tests have no external framework dependency.

| Check | Result |
| --- | --- |
| Original HTML and four classes | SHA-256 matches manifest; dependency inventory has no unresolved application classes |
| Build / distribution | `./desktop/gradlew -p desktop --offline check installDist` passed |
| Rules / graphics | `verifyRestoration` passed: countdown, control speeds, crossings, click latch, wins, scores, lives, restart, embedded data, final-layer guard |
| Paint isolation | Repeated Swing painting leaves simulation angles unchanged |
| Native window | `./desktop/gradlew -p desktop --offline guiSmoke` passed with a visible 500 × 250 game surface |
| GUI lifecycle | START, live countdown/rotation, synthetic AWT press/drag/release, focus loss, actual minimize/restore, New game and normal close passed |
| Unified simulation timing | 32 production-host checkpoints match native C++ and WASM at 30/60/144 Hz and with jitter, timed input, stall boundaries, short suspension/resume, timeout, restart and blur |
| Original comparison | `./tools/compare-original.sh`: 800/800 exact pixel hashes and recorded ring states; 8 successful and 11 missed crossings in each run |
| Offline launcher | `run.sh --help` compiled and executed from `/tmp` with network access denied |
| Offline packaged game | GUI smoke test loaded the root launcher's JAR from `/tmp` under network denial and passed |
| Runtime dependencies | `jdeps --print-module-deps`: `java.base,java.desktop`; no production Applet or network API |
| Gradle integrity | Included Wrapper JAR and pinned distribution checksum match official Gradle SHA-256 values |

## Original bytecode comparison

`tools/validation/OriginalProbe.java` is compiled against `archive/classes`. It supplies a local Applet that returns no optional parameters, overrides `createImage` with a software RGB buffer, and never starts the original worker. The original game methods and embedded data remain in the unmodified `.class` files.

`GameFieldScenario.java` is compiled twice, once against the original and once against the restoration, and run in separate JVMs. It fixes random seed 1998, starts elapsed time at 10,000 ms, advances 10 ms per frame, varies horizontal input and pressed state, and exercises levels 1 and 11. It records SHA-256 of every ARGB pixel and the layer, click latch, ring angles and interpolated positions. The two resulting `frames.txt` files compare equal; their digests are preserved in [frame-comparison.sha256](../evidence/frame-comparison.sha256).

The comparison covers maze rendering and movement under controlled conditions. State-machine checks separately exercise countdown, score and life transitions using the restored game. Neither result proves historical browser/JVM rasterization or exact historical frame cadence.

After the user requested consistent speed across ports, the Swing timer was
changed to drive the same fixed-step policy as native C++ and WASM. The full
Java rules/window tests were rerun successfully. `./tools/compare-timing.sh`
exercises the production Java scheduler and listeners with controlled time;
`npm --prefix wasm test` compares the browser runtime against the same traces.
See [timing policy and scope](timing.md) and [the report](../evidence/timing-comparison.json).

## Reproduce the offline native-window check (macOS)

Replace `/absolute/path/to/repository` with this repository location:

```sh
cd /tmp
sandbox-exec -p '(version 1) (allow default) (deny network*)' \
  /absolute/path/to/repository/run.sh --help
sandbox-exec -p '(version 1) (allow default) (deny network*)' \
  java -cp '/absolute/path/to/repository/desktop/build/launcher/rapid-roulette.jar:/absolute/path/to/repository/desktop/build/classes/java/validation' \
  GuiSmokeTest /absolute/path/to/repository/desktop/build/gui-offline
```

Compile the validation classes through Gradle first. The smoke test uses synthetic events delivered through the real listeners, plus native window lifecycle events; it is not a report of human playtesting. The packaged classes supply the game, window and graphics. No JVM was bundled or claimed to be bundled.

The first offline smoke run exposed a test-harness issue: AWT can discard a synthetic focus-loss event if the background test window never acquired native focus. The test now invokes the window's registered focus-loss callback explicitly; it verifies that handler's input cleanup without claiming a native focus-transfer test. Production focus listeners did not need modification.

The root launcher supports `JAVA_HOME` or PATH. The Gradle build selects JDK 25. Other runtime versions, Linux, Windows and macOS x86_64 are not validated in this session.
