# do re mi-chi — John Maeda

An initial desktop restoration of the Java game presented in Maeda Studio's **1998** directory. The original classes are preserved, two decompilations are kept separate from the adaptation, and a first playable version runs outside the browser.

[Artwork page](https://maedastudio.com/1998/shisgame1/index.php?category=all&next=exists&prev=exists&this=do_re_mi-chi) · [Documentation and journal](documentation/README.md) · [Restoration report (French)](evidence/restoration.md) · [Screenshot provenance (French)](reference/index.md)

## Playing

Requirements for this initial version: **JDK 25 to build**, Java 21 or later to run the JAR. The Wrapper provides Gradle 9.4.0 (downloaded on the first build, with a pinned checksum). The game itself does not download anything.

On macOS or Linux, launch from the repository root with:

```sh
./run-java.sh
./run-java.sh --scale=2
./run-java.sh --original-audio
```

The script uses Gradle's incremental build to prepare the desktop distribution, then launches the game and forwards all arguments. It also works when called by its path from another directory. It requires JDK 25 and honors `JAVA_HOME` when set.

To build, check and run manually with Gradle:

```sh
cd desktop
./gradlew check installDist
./gradlew run
```

The JAR contains the graphics and all sounds needed for restored mode. Run these commands from the repository root:

```sh
java -jar desktop/build/libs/do-re-mi-chi-0.1.0.jar
java -jar desktop/build/libs/do-re-mi-chi-0.1.0.jar --scale=2
java -jar desktop/build/libs/do-re-mi-chi-0.1.0.jar --original-audio
```

The generated launcher is at `desktop/build/install/do-re-mi-chi/bin/do-re-mi-chi` relative to the repository root (`.bat` on Windows). On Windows, build with `desktop/gradlew.bat`. The JVM is not yet bundled.

Click **GO**, then follow the path with the mouse. Hold the mouse button and drag left to scroll the course; release on a legal tile. There are three lives and 21 difficulty levels. The **Son** (Sound) and **Nouvelle partie** (New game) controls replace the HTML buttons. Sound is disabled at startup, as on the recovered page.

## Audio: originals and reconstructions

The original bytecode's execution trace confirms that **all 33 referenced files are used**: 1,335 playback requests across 21 levels, including 422 requests for the ten files currently returning HTTP 404. See the [usage report](evidence/audio-runtime-usage.json).

- **23 original sounds** used by the game were recovered; three additional notes from the same directory serve as reference material.
- **10 reconstructed sounds** complete the default mode: seven octave transpositions and three chords shifted by one semitone. These are documented approximations, not recovered original recordings.
- `--original-audio` disables these substitutions; the ten missing resources remain silent.

The local audio API uses `javax.sound.sampled`, with mu-law → PCM decoding, independent voices, note retriggering, and audio line cleanup on shutdown. Reconstructed WAV files are kept separately in `reconstruction/audio/`, with sources, frequency ratios, hashes and methods recorded in [their manifest](reconstruction/manifest.json). FFmpeg is needed only to regenerate them, never to play the game.

## Project layout

| Directory | Contents |
| --- | --- |
| `documentation/` | Progress journal, decisions, shared choices and review summary in English |
| `archive/` | HTML, three original `.class` files, unchanged `.au` sounds, provenance and SHA-256 hashes; includes HTTP failure records |
| `source/cfr/`, `source/procyon/` | Raw decompilations; no original Java source was recovered |
| `desktop/src/main/java/` | Swing adaptation and audio API, without an Applet dependency |
| `desktop/build/` | JAR, classes and distribution with launchers; reproducible outputs excluded from Git |
| `reconstruction/` | Derived sounds, separate from originals |
| `evidence/` | Disassembled bytecode, traces, comparisons and verification results |
| `reference/` | Images captured during restoration and their capture conditions |
| `scripts/` | Recovery, decompilation, reconstruction and verification tools |

## Reproducing the checks

```sh
python3 scripts/recover.py
python3 scripts/inspect_classes.py archive/classes
sh scripts/decompile.sh
python3 scripts/reconstruct_audio.py
python3 scripts/analyze_audio.py
./desktop/gradlew -p desktop check installDist
```

`recover.py` requires `wget`, does not overwrite archived files, and does not retry recorded 404 responses. Its exit code remains **1 while originals are missing**: this is not a desktop build failure. To retry a URL, explicitly remove its failed entry from the manifest. The decompilers must be available on PATH: CFR 0.152 and Procyon 0.6.0 were used.

Reconstruction requires FFmpeg with the Rubber Band filter. Spectral analysis uses NumPy and SciPy; the versions used are recorded in the reports. These tools are not application dependencies.

Compare against the original classes (JDK 21 and a graphical session are required to instantiate the legacy Applet; no browser or network access is used):

```sh
ORIGINAL_JAVA_HOME=/path/to/jdk-21 sh scripts/verify_replay.sh
```

The same scenario exercises all 21 levels, dragging, three life losses, game over, restarting and muting. Four rendered images and the audio trace are identical between the bytecode running in the test host and the adaptation. Time and randomness are controlled; this comparison does not replace observation in a period browser.

## Status and next steps

Validated on **macOS arm64**, OpenJDK 25.0.2: compilation, a real window, simulated mouse input, animation, minimize/restore, shutdown, resources loaded from the JAR, and audio output initialization. Launching from `/tmp` was also tested. Submission to the audio device was verified; no human listening comparison is claimed. Windows and Linux remain untested.

A historical defect causing an immediate lost life on the first GO was reproduced in the bytecode and fixed in the adaptation. Other rules, graphics tables, geometry and sound events are preserved; timing and lifecycle adaptations are detailed in the report.

Remaining work: search for the ten original recordings, listen to and compare the reconstructed timbres, test other platforms, and eventually package the application with a bundled JVM. No C++/SDL or web port has been started.

Artwork and historical files: John Maeda. This repository distinguishes preserved originals, decompilations and restoration work; it does not present reconstructions as original sources.
