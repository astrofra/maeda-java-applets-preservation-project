# Restoration journal

## About this record

Date: **1 October 2026**, Europe/Paris. This is a retrospective reconstruction of the conversation and work up to the first functional Java milestone, followed by the user's documentation request. Sequence is preserved without inventing exact times. User requests are paraphrased in English; implementation choices are attributed separately.

## 1. Initial request and working scope

The user asked to begin restoring John Maeda's Java game at the [do re mi-chi page](https://maedastudio.com/1998/shisgame1/index.php?category=all&next=exists&prev=exists&this=do_re_mi-chi), explicitly using the dedicated `reactivate-maeda-java` skill.

The project directory was already a Git repository, based on `a9e63de`, with a template README and no restored application. The skill's recovery and Java desktop instructions were read. The implementation approach was to recover and identify the actual files, preserve their provenance, understand the bytecode, and produce a Java reference version before considering any other port.

The web browsing tool could not retrieve the supplied page. A direct `wget` download succeeded. The HTML and HTTP response log were retained rather than treating the browsing failure as evidence that the site was gone.

## 2. Identification and dependency recovery

The HTML declares `game1.class`, an HTTP codebase under `www.maedastudio.com/1998/shisgame1/`, and a **500 × 250** applet. It also supplies `ticket=12157` and two external JavaScript buttons for sound and restarting. No `sounds` or `topgamers` parameter is present.

Three dates were kept distinct: 1998 in the URL, 2005 in the page's copyright footer, and 2017 in the files' Last-Modified headers. None establishes the original compilation date.

Class inspection closed the application dependency chain:

```text
game1 → game1panel → IdlePanel3
```

All three files were recovered and structurally inspected. They use class format 45.3. Their SourceFile attributes name `game1.java`, but no original Java source file was recovered. The other class references belong to the Java platform; no unresolved application dependencies remained. Graphics, the small bitmap font and signatures are embedded in the code rather than loaded from separate image files.

CFR 0.152 and Procyon 0.6.0 produced separate, unmodified reconstructions. `javap` disassembly supplied another reading of the bytecode. CFR output became the basis for the adaptation, with the originals and both decompilations retained independently.

Evidence: [HTML](../archive/pages/index.html), [applet inspection](../evidence/applet.json), [class inventory](../evidence/classes.json), [CFR output](../source/cfr/game1panel.java), [Procyon output](../source/procyon/game1panel.java).

## 3. Audio becomes an explicit requirement

The user confirmed that the game would need an audio API. The implementation choice was **`javax.sound.sampled`**, replacing `java.applet.AudioClip` while retaining the original event-to-sound mapping.

The loading loops construct 33 AU filenames: 12 in the `a` series, 8 in `b`, and 13 in `x`. Initially, **23 files were recovered and 10 returned HTTP 404**. AU headers identify mono, 8 kHz, mu-law samples of approximately half a second.

The ten absent files are:

```text
3a.au  6a.au  9a.au  11a.au  2b.au  5b.au
x1.au  x4.au  x7.au  x12.au
```

The live audio directory listing also omits these names. It exposes three additional recordings, `9b.au`, `10b.au` and `11b.au`, which were subsequently preserved as reference material. Two became sources for reconstruction; `10b.au` was not used by the current recipes. This brings the archive to 26 AU files while the game's recovered original bank remains 23 of its required 33.

An HTTPS check of a missing file also returned 404. A Wayback CDX request timed out, and the availability endpoint reported no snapshot for the exact `3a.au` URL queried. This did not exhaust other captures, aliases or backups, so the conclusion was “not recovered from the sources checked,” not “lost everywhere.”

The early recovery workflow needed two corrections: a shell variable name collided with zsh's read-only `status`, and manifest handling mistakenly treated absent checksums as matching records. Both were fixed. The final recovery script records failures and avoids repeatedly retrying known 404s.

Evidence: [archive manifest](../archive/manifest.jsonl), [directory listing](../evidence/audio-directory.html), [recovery limitations](../evidence/recovery-limitations.txt), [recovery script](../scripts/recover.py).

## 4. Java desktop adaptation

The applet host and unsafe legacy thread lifecycle were replaced by a Swing window, a nominal 10 ms EDT timer, modern mouse listeners, and buffered rendering. The original geometry, drawing tables, integer arithmetic, random path generation, scoring, difficulty progression and audio sequence mapping were retained.

Each simulation tick still performs the original combined update-and-draw operation, but window repaint/exposure merely copies the resulting buffer. Repeated paint requests therefore cannot accelerate gameplay. Optional integer scaling uses nearest-neighbor display and converts pointer positions back to logical coordinates.

The adaptation uses monotonic elapsed time for gameplay and civil time for the displayed clock. Focus loss releases a held mouse button. Audio clips are prepared on a dedicated worker and closed on shutdown. Resources are embedded in the JAR, without a launch-time dependency on the original website or repository location. Browser buttons became desktop controls.

The first compilation exposed a leftover applet call in the adapted sound loader; it was replaced with the local audio boundary. Gradle was configured for executable Java verification harnesses rather than an external unit-test framework. Its initial “no discovered tests” failure was resolved by making `test` depend on the actual verification harness and allowing no framework-discovered tests.

The original `ticket` handling was also examined. The applet constructs the game panel before reading the HTML ticket, then never passes the parsed value to that panel. The adaptation retains the resulting value of zero. No online scoreboard was introduced.

Evidence: [desktop sources](../desktop/src/main/java/MaedaDesktopApp.java), [game adaptation](../desktop/src/main/java/game1panel.java), [build configuration](../desktop/build.gradle).

## 5. The user's unused-sound hypothesis and runtime investigation

The user questioned whether the 404 files might be unused and proposed evaluating this by letting the game run long enough. The assistant adopted runtime observation, refining it into an **active, deterministic gameplay replay**: remaining on the idle screen would not exercise the path, level changes and failure sequences.

The replay traversed all 21 difficulty levels, scrolled the course, wrapped the difficulty cycle, lost three lives, reached game over, restarted, and checked muting. It ran against both the adapted Java code and the unmodified original `.class` files in a test host. The host replaces browser context, image creation, clock inputs and audio output with controlled equivalents. An initially missing AppletContext stub was fixed in this host; it was not a missing game dependency.

The replay covered **29,722 ticks and 297.22 seconds of simulated time**, producing **1,335 playback requests for all 33 resources**. **422 requests referenced the ten missing files**. The hypothesis that those files were unused was therefore rejected for this exercised gameplay path.

This is a controlled execution result, not a wall-clock endurance run. The trace records requested filenames, not whether an unavailable recording could actually play. The traces from the original bytecode and desktop version match exactly. Four rendered states also match byte for byte: waiting, playing, level clear and game over.

Evidence: [runtime usage](../evidence/audio-runtime-usage.json), [original trace](../evidence/runtime-bytecode/audio-trace.csv), [desktop trace](../evidence/runtime-desktop/audio-trace.csv), [shared replay](../desktop/src/test/java/RuntimeProbe.java), [original-bytecode host](../scripts/original-harness/ProbePanel.java).

## 6. Historical first-GO defect

Runtime testing exposed another issue: the first GO can immediately consume a life because `t_playstart` is still zero when the next tick checks the 60-second timeout. Testing the original bytecode with a modern epoch reproduced state 4 with two lives remaining.

The adaptation initializes the play clock when GO first starts the game. This is a deliberate bug fix, not a decompiler correction. A regression check uses a modern epoch. The comparison replay starts its controlled clock at 1,000 ms so that the unchanged original can pass its first-start defect; this limitation is documented rather than hidden.

Evidence: [original failure log](../evidence/original-first-start.log), [reproducer](../scripts/original-harness/FirstStartProbe.java), [desktop regression checks](../desktop/src/test/java/RestorationTest.java).

## 7. The user's pitch-reconstruction proposal

The user proposed generating missing notes by pitch-shifting recovered sounds, preferably using notes whose frequencies are multiples of the required ones. The assistant adopted the proposal after runtime usage was established and analyzed the available samples.

The spectra suggest chromatic `a` and `b` series separated by an octave, plus major chords in the `x` series. This is a musical interpretation supported by the recovered data, not recovered composition metadata. Existing tuning differences were retained instead of forcing a new exact tuning standard.

Seven reconstructions use octave counterparts. Three missing chords lack recovered octave counterparts and use a whole-chord transposition of one semitone. The [decision record](decisions.md) lists every source and ratio. Derived WAV files are kept under `reconstruction/`, while original AU files remain unchanged. The default game enables these fallbacks; `--original-audio` leaves them silent for comparison.

FFmpeg's Rubber Band filter was selected to shift pitch while retaining duration. Initial default settings split a short note's expected spectral peak. A long window with smooth/soft settings corrected that result. Subsequent checks found clipping; a fixed gain reduction still clipped one chord. The final pipeline preserves floating-point samples until it can apply a measured per-file gain, limited to a peak of 0.95, before conversion to PCM16. It also applies a 10 ms end fade.

All ten recipes passed the final spectral checks. The largest measured error for the tracked transposed peak was approximately **0.575 cents**. This is a check of the requested frequency ratio, not proof of historical pitch, timbre, articulation or perceptual equivalence.

Evidence: [recipes and hashes](../reconstruction/manifest.json), [generation script](../scripts/reconstruct_audio.py), [spectral analysis](../evidence/audio-spectrum.json).

## 8. Validation and agreed stopping point

The user explicitly asked to stop once the Java game was functional so that a review could follow. Work was limited to completing the Java milestone and its final checks.

The final Gradle checks passed. All 33 sounds in restored mode decoded, while original-only mode retained 23 originals and ten absent resources. A real macOS arm64 window was exercised with local synthetic inputs, timer animation, minimize/restore and closure. Audio output lines were opened and a note was submitted; all lines then closed. The installed launcher also ran from `/tmp`. No human listening comparison was claimed.

Archive and reconstruction hashes were checked, as were the matching replay traces and four PNG pairs. The initial French README, technical report and reference index were written. The user was given a JAR launch command.

The delivered scope is a Java application requiring an installed JVM. No bundled JVM, installer, C++/SDL port or web port was produced. Windows and Linux remain untested. Remaining questions are listed in the [documentation overview](README.md).

Evidence: [check log](../evidence/check.log), [GUI log](../evidence/gui-smoke.log), [audio output log](../evidence/audio-device.log), [outside-repository launch](../evidence/outside-repo.log), [validation inventory](../evidence/validation-manifest.json).

## 9. Documentation and commit policy

After the functional milestone, the user requested English Markdown documentation in `documentation/` covering progress, findings, decisions and shared choices from the beginning of the conversation. The user also requested two additions to the Maeda restoration skill: document the process continuously, and commit each key milestone locally through the command line under the user's configured identity whenever the working directory is already versioned. Pushing was explicitly excluded.

The `skill-creator` instructions were used for this focused update. The skill now requires dated, evidence-linked documentation that distinguishes user choices from implementation decisions, plus reviewed local milestone commits in existing Git repositories. It preserves unrelated changes and existing identity configuration, and does not initialize a repository merely to meet the commit rule.

The user then closed Visual Studio Code and asked whether the work had finished. At that point only inspection had been completed: these documents and the skill changes had not yet been written. Work resumed from that state.

This English journal and the decision record were then created, linked from the project README, and prepared together with the validated restoration as the first retrospective checkpoint. Earlier restoration steps had not been committed separately; no artificial historical sequence is claimed. The installed skill is outside the project repository and its directory has no Git repository, so its edit is a local skill update rather than part of the game commit.

## 10. English project README

The user then requested an English translation of the main README. The README was translated while preserving its technical scope, links, build and launch instructions, validation results, and stated limitations. The example JDK path was translated to `/path/to/jdk-21`. The actual French UI labels were retained with English explanations so that the instructions still match the application. The earlier French technical report and reference index remain linked and are explicitly identified as French. This documentation change does not alter the game.

The preceding restoration and documentation checkpoint is local commit `ab4872b`, authored with the user's configured Git identity. This README translation is recorded as a separate local documentation checkpoint, with no push.

## 11. Root desktop launcher

The user requested a shell script at the repository root to launch the Java desktop game. Added executable `run-java.sh`. The script resolves the repository from its own location, runs Gradle's incremental `installDist` task, and uses `exec` to launch the generated desktop command with all arguments preserved. It requires JDK 25 for the build and inherits the user's `JAVA_HOME` setting. The choice to let Gradle determine whether rebuilding is necessary avoids hard-coding the JAR version or launching stale build output.

The launcher passed shell syntax validation and ran successfully on macOS arm64 both from the repository and from `/tmp`. Snapshot-mode checks exercised the default reconstructed audio bank, `--scale=2`, original-only audio, and output paths containing spaces. Both resulting PNGs had the expected 500 × 250 logical dimensions. These checks exercised the launcher without opening another interactive window; the earlier GUI checks remain the evidence for window interaction. Both READMEs now document the launcher. This milestone is committed locally without a push.
