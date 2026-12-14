# do re mi-chi restoration documentation

This directory records the restoration of John Maeda's **do re mi-chi** from the beginning of the project conversation on **1 October 2026**. It covers the work performed, findings, implementation decisions, the user's contributions, and the agreed stopping point.

The initial record was written retrospectively after the Java version became functional. It is based on the conversation and the preserved project evidence, not a verbatim transcript. Future significant findings and decisions should be recorded here as they happen.

## Reading order

1. [Restoration journal](restoration-journal.md): chronological account, including unsuccessful approaches and changes of direction.
2. [Decisions and shared choices](decisions.md): who proposed each choice, why it was adopted, and its consequences.
3. [Detailed technical report](../evidence/restoration.md): the earlier French report, retained alongside this English documentation.

## Current milestone

The Java desktop version is functional on the tested macOS arm64 environment. The user explicitly asked to stop at this point and review the result. No native or web port, bundled JVM, or additional packaging has been started.

The game runs outside a browser, retains a 500 × 250 logical canvas, and uses Java Sound for local audio. Its default audio bank contains **23 recovered originals and 10 documented reconstructions**. Original-only mode remains available. The original classes, decompiled sources, adapted code, and derived audio are kept separate.

| Check | Recorded result | Evidence |
| --- | --- | --- |
| Application dependencies | Three original classes recovered; no unresolved application class references | [Class inventory](../evidence/classes.json) |
| Original resources | HTML, classes and AU files preserved with provenance and SHA-256; missing files recorded | [Archive manifest](../archive/manifest.jsonl) |
| Gameplay replay | 21 levels, 29,722 ticks, 297.22 seconds of simulated time, scrolling, life loss, restart and mute | [Replay summary](../evidence/runtime-desktop/summary.txt) |
| Missing audio usage | All 33 resources requested; 422 of 1,335 requests refer to the ten missing originals | [Audio usage report](../evidence/audio-runtime-usage.json) |
| Original versus adaptation | Identical audio traces and four byte-identical rendered PNG pairs | [Original trace](../evidence/runtime-bytecode/audio-trace.csv), [desktop trace](../evidence/runtime-desktop/audio-trace.csv), [visual provenance](../reference/index.md) |
| Reconstructed audio | Ten pitch ratios checked; durations retained and no full-scale PCM samples | [Reconstruction manifest](../reconstruction/manifest.json), [spectral analysis](../evidence/audio-spectrum.json) |
| Desktop lifecycle | Real window with synthetic input; animation, minimize/restore and shutdown exercised | [GUI test log](../evidence/gui-smoke.log) |
| Build and regressions | Gradle checks passed, including the first-GO fix and audio decoding | [Build/check log](../evidence/check.log) |
| Audio output | Device lines opened, a note submitted, and lines closed from a launch outside the repository | [Audio device log](../evidence/audio-device.log) |

These are measured results with defined limits. The replay advances a controlled clock; it is not five minutes of human play or a long wall-clock soak test. The original-bytecode host replaces browser services, image creation, time and audio output for comparison. Its images are newly generated references, not historical browser screenshots. Device playback was exercised, but no human listening comparison is claimed.

## Run the current Java version

On macOS or Linux, use the root launcher with JDK 25:

```sh
./run-java.sh
./run-java.sh --scale=2
./run-java.sh --original-audio
```

It runs an incremental Gradle build and forwards its arguments to the desktop game. Calling the script by its path also works outside the repository. `JAVA_HOME` is honored when set.

Build from the repository root with JDK 25:

```sh
./desktop/gradlew -p desktop check installDist
```

Run with Java 21 or later:

```sh
java -jar desktop/build/libs/do-re-mi-chi-0.1.0.jar
java -jar desktop/build/libs/do-re-mi-chi-0.1.0.jar --scale=2
java -jar desktop/build/libs/do-re-mi-chi-0.1.0.jar --original-audio
```

Click **GO**, follow the path with the mouse, and drag left while holding the mouse button to scroll. Release on a legal part of the path. Sound is initially disabled; enable it with the **Son** button. In original-only mode, the ten missing recordings remain silent.

## Open questions for the review

- Can the ten original AU files be recovered from another capture or backup?
- Do the reconstructed notes and chords sound convincing, especially their timbre and envelopes?
- How does the modern event loop's actual timing compare with a historical browser runtime?
- Does the application behave correctly on Windows, Linux and other Mac configurations?

These are remaining questions, not authorization to resume implementation. A future bundled-runtime application or another port requires a new scope decision.

## Documentation and local history

The initial repository contained only commit `a9e63de` and a template README. The restoration remained uncommitted until the user requested continuous documentation and local milestone commits. The first restoration checkpoint is therefore retrospective; earlier milestone commits are not being invented or backdated.

The current checkpoint includes the validated restoration and this documentation, using the user's configured Git identity through the local command line. No push is part of this workflow. The dedicated skill was also updated locally to require ongoing English Markdown documentation and commits at verified milestones in existing Git repositories. Its installation directory is outside this repository and is not itself versioned.
