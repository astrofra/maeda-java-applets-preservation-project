# Hanabi Calendar restoration journal

## 2026-10-01 — Scope and initial inspection

**User request:** recover John Maeda's Java work from
<https://maedastudio.com/1997/cal4/index.php?category=all&next=exists&prev=exists&this=hanabi_calendar>,
and stop when the Java desktop version works, with a launch `.sh` at the repository root.
No native port is requested.

**Initial evidence:** the repository contains only the default GitLab README and
commit `3b84f55`; the working tree and index are clean. No applicable `AGENTS.md`
was found. The host is macOS arm64, with Homebrew `java`, `javac`, `wget` and Python.

**Agent implementation decisions:** follow the `reactivate-maeda-java` skill;
preserve original downloads and provenance separately from decompiled and adapted
sources; create local commits for verified milestones using the configured Git
identity. Do not push. Record actual validation and distinguish historical evidence
from screenshots of the restored application.

Recovery, identity verification, dependency analysis and Java adaptation are in
progress. A browser fetch of the supplied URL failed; the next step is direct
HTTP retrieval with `wget` as specified by the skill.

## 2026-10-01 — Recovery milestone

The saved HTML identifies **Calendar #4 "Hanabi"**, `calhanabi.class`, a
400 × 420 surface, and codebase `http://www.maedastudio.com/1997/cal4/`.
The directory suggests 1997; the page copyright is 2005. Neither proves the
class compilation date (class format 45.3). No original Java source was recovered.

Recovered five valid classes: `calhanabi`, `cal3panel`, `IdlePanel`, `hanabi`,
`Ctm`. Static class/descriptor closure has no unresolved application references.
The media-loading constructor names `ims/m0.gif` through `ims/m11.gif`,
`ims/maeda.gif` and `ims/shiseido.gif`. All fourteen were recovered from this
work's own codebase; Pillow decoded all as single-frame, opaque GIFs.
No audio, reflection or additional dynamic resource loading was found.

Evidence: `archive/manifest.jsonl`, `evidence/classes.json`, `evidence/assets.json`,
`evidence/applet.json`, saved HTTP responses and `javap -c -p -verbose` listings.
Downloads retain original bytes. `tools/recover.py` repeats the discovered fetch
sequence; the two inspection helpers were copied from the dedicated skill.
The first provenance import needed the initial class HTTP log renamed to match
the script's filename convention; no downloaded bytes changed.

Validation: five class structures parsed, all five accepted by `javap`, all fourteen
GIFs decoded, twenty archive files hashed. Recovery is complete.

## 2026-10-01 — Decompilation and analysis milestone

CFR 0.152 and Procyon 0.6.0 independently decompiled all five classes. Both raw
outputs are preserved. Cross-checking found an unstructured switch in CFR's
`draw6` and an incorrect conversion order in Procyon's `draw1`; the bytecode
resolves both. See `documentation/analysis.md` for exact decisions, original
interactions, rendering constants and planned desktop changes.

No runtime application has been validated yet. The adaptation will retain the
CFR rendering code with Procyon's bytecode-confirmed `draw6`, and replace only
the applet shell, unsafe threading, resource loading and date/time integration.
No JVM bundle or native port is needed to meet this request.

## 2026-10-01 — Functional Java restoration and validation

Implemented the desktop copy with unchanged GIFs embedded in the JAR, a fixed
400 × 420 Swing surface, EDT-owned animation and modern input/lifecycle handling.
The root `run.sh` builds and launches offline using JDK tools, regardless of
working directory. Optional date/seed arguments support reproducible study.
Gradle 9.4.0 Wrapper was copied from the neighboring Maeda project and checked
against both official Wrapper and distribution SHA-256 values. Gradle uses the
installed JDK 25; both build routes target Java 17.

The executable preservation checks pass: 924 sampled frames of all seven types
and four seeds exactly match original `hanabi.class` pixels, after normalizing
the intentionally changed recovery clock. Calendar boundaries, hover, quick click,
drag, recovery and paint/timer separation pass. The real native window test passes
animation, AWT input, focus loss, minimize/restore and normal close. The process
exits naturally. A copied JAR also passes outside the repository in a directory
with spaces; all fourteen JAR assets match archive bytes.

Validation corrected two harness issues (Gradle test discovery and asynchronous
macOS Dock timing), and a provenance issue: wget's restored Last-Modified mtimes
are not download dates. Retrieval timestamps now come from saved HTTP Date
headers, with their basis and the separate Last-Modified field recorded. Original
file contents and hashes did not change. Full evidence and limits are in
`documentation/validation.md`; selected Java screenshots are indexed separately.

The README now documents launch instructions, controls, layout and the distinction
between original files, reconstructed source and desktop adaptation. User scope
is complete at the functional Java stage. No native port, bundled JVM or push
was performed.

## 2026-10-01 — Timing audit requested by the user

**User request:** check timing/execution speed of this Java restoration against
the current Maeda skill. The repository and index are clean at `26b3de5`.

The skill now explicitly distinguishes elapsed-time motion from per-update
effects, requires callback-rate/jitter/stall validation, and warns that imposed
timestamp image comparisons do not validate execution speed. Initial inspection
finds `Timer(5)` calling one `advance(now())` per callback, no accumulator or
bounded catch-up, and an animation clock that continues while minimized.

**Agent audit scope:** measure and document the existing implementation using
controlled callback replays and the live Swing scheduler. Do not change runtime
behavior as part of this verification. Keep historical-speed claims separate
from current-host measurements. Update the root README to English as required
by the user's previously added standing rule, retaining its content and commands.

The completed audit confirms rate-dependent random/flame updates and a missing
catch-up policy. Controlled 30/60/144/200 Hz scenarios preserve the approximate
six-second type 0 duration but produce different random streams/images. A one-second
stall also changes its stored explosion center. The live nominal 5 ms timer
measured 161.81 updates/s (151.17 with a deliberate 120 ms EDT blockage), on this
host only. A stop/resume interval advances phase time by 1807 ms despite no updates;
a controlled return to the same hover target can retain its old fuse.

Recorded reproducible diagnostics in `TimingAudit.java`, exposed as Gradle
`timingAudit`, and retained its output in `evidence/java-timing-audit.txt`.
`documentation/timing-audit.md` distinguishes measurements from historical claims,
explains the limits of the earlier 924 image comparisons, and describes the
recommended correction. No production Java source or scheduler was changed.

## 2026-10-01 — User correction: prepare the Hanabi C++ port

The user clarified that the requested C++ version and root shell launcher concern
**Hanabi**, not Rapid Roulette. Work resumes in this repository at clean commit
`e483167`. The earlier Rapid Roulette revalidation did not implement this request.

Implementation decisions: create a C++11/SDL2 application under `native-sdl2/`,
load the fourteen original GIFs as external files with vendored stb_image, and
provide root `run-cpp.sh`. Preserve the Java formulas, random stream and drawing
order. Export the modern Java reference's calendar numerals as a reproducible
PNG atlas with metrics, explicitly distinct from historical artwork. Align both
Java and C++ schedulers on Hanabi's nominal 5 ms step, bounded catch-up and an
explicit minimize/resume policy; compare actual scheduled states and rendering.

Native resources prepared: fourteen original GIF copies verified byte-identical;
STB header/license hashes match the recorded upstream revision. Exported the
155 modern AWT numeral strings and widths to a PNG alpha atlas and text metrics.
The export initially assumed binary glyph coverage; the local AWT renderer uses
grayscale antialiasing, so coverage is preserved in alpha instead. Provenance
explicitly identifies these as modern reference rasterizations, not recovered
historical font assets. Ordinary C++ builds will not require Java.

Native implementation and validation completed. The seven firework types preserve
Java's random generator, float/integer stages and call ordering; resource loading,
software rasterizer, local calendar, SDL lifecycle and root `run-cpp.sh` are in
place. The native launcher also works from `/tmp` with networking denied and
from a relocated directory containing spaces. No JVM is used by the native app.

Both Java and C++ now run scheduled 5 ms steps with catch-up through a 250 ms gap,
then clear input and rebase for longer stalls. Minimize clears input/fuses and
suspends updates; elapsed time continues, and resume rebases without hidden ticks.
New input follows all older due ticks. These are explicit restoration decisions,
not claims about historical hardware cadence. See `documentation/timing.md`.

Validation passes: 303 identical Java/C++ state snapshots; 59 paired images;
actual scheduler scenarios at 30/60/144 Hz and with jitter (1,202 identical steps),
input/suspension/stall boundaries; native CTest including 200 Hz and pixel-state
invariance; ASan/UBSan; original Java 924 bytecode frame comparisons; Java GUI and
live timing; real Cocoa SDL window, synthetic input/focus events and OS minimize/
restore. Original GIF hashes still match. Selected C++ captures were saved and
indexed separately. All results concern this macOS arm64 host.

Two validation findings informed the final checks. A first raster comparison
counted one-level antialiasing color rounding as a geometry error. Inspection
showed that almost all differences were +/-1 channel levels, so the comparison
now explicitly allows at most two channel levels before applying a bidirectional
3x3 edge check, with strict total/unmatched pixel bounds. A native recovery test
initially left the flame over Saturday, which correctly ignited it again after
recovery; the fixture now moves the flame away when checking return to idle.
Neither finding required changing the recovered animation formulas.

Observed live rates: Swing 301 steps/1.501 s normally and with a deliberate
120 ms blockage; SDL 380 steps/1.900 s, with 200 presented frames. A real native
minimize transition caused one bounded rebase, covered by the documented policy.
The earlier timing audit and original captures remain preserved and clearly
labelled as historical restoration evidence. The root README remains English.

Delivery is the C++ source/build launcher with external assets and installed SDL2
as a dependency. No additional browser port or distributable app bundle was
requested. Documentation, current reports and reproducible commands are in
`documentation/native-port.md`, `evidence/native-comparison.json` and
`evidence/native-validation.txt`. This forms the runnable native/timing milestone;
all commits remain local.

## 2026-10-01 — User requests a ready-to-upload WASM package

The user requests a Hanabi WebAssembly port with a copy of the original HTML,
assembled for upload. Work begins from clean commit `26683bb`. The native model,
rasterizer, STB decoder and 5 ms runtime will be shared without changing desktop
behavior. The archived page already contains the original tables, title, text,
credits and 400x420 applet slot. Its CSS, banner and decorative black spacer are
additional recovery targets. The package will retain the untouched source page,
load independent asset files locally, and replace the applet in the playable copy.

Implementation decisions: pinned Emscripten/SDL2, Canvas 2D presentation, browser
requestAnimationFrame driving the existing fixed scheduler, root build/preview
shell scripts, and a complete static directory plus ZIP under `dist/wasm/`.
Validation will use the extracted ZIP outside the repository, nested URL paths,
actual browser canvas pixels/input, clock scenarios and failure paths. No upload
is performed by preparing this package.

Recovered `main.css` and `common/bannerb.gif` unchanged from the page's explicit
references, with HTTP logs and appended SHA-256 provenance. The 101x51 banner is
a single-frame GIF and the stylesheet has no further resource dependencies.
`/black.gif` returns HTTP 404; it is a decorative 125x1 spacer, so the playable
copy will use CSS of the same dimensions. Its failed recovery is recorded in
`evidence/page-recovery.json`; no replacement image is presented as historical.
The archived HTML, applet classes and artwork GIFs remain unchanged.

The browser adapter and static package are complete. Emscripten 4.0.23 with its
pinned SDL2 2.32.8 port compiles the existing native model, STB decoder, rasterizer,
`Runtime` and `FixedStepClock` unchanged. The adapter uses Canvas 2D, SDL input
and requestAnimationFrame. Browser-local civil dates remain separate from the
monotonic clock. Hidden-page suspension and focus clearing enter the shared
runtime; touch is converted once through SDL and clears its hover on release.

Generated the playable page directly from the original HTML, kept the title,
tables, text and attribution, and included the untouched page for download.
Recovered CSS/banner and fourteen artwork GIFs are copied byte-for-byte. Sixteen
runtime files are fetched independently and mounted in MEMFS before startup.
There is no media byte-array source or `.data` pack. Loading errors identify
missing/corrupt filenames. The package includes library notices checked against
the selected SDK, provenance, build input hashes, checksums and `UPLOAD.txt`.

Verified the actual ZIP extracted outside the repository under a nested path
with spaces/Unicode. Chrome 154.0.8037.58 and Firefox 155.0 both pass 303 exact
Java/native state snapshots and 59 actual canvas frames pixel-identical to native,
15 decoded RGBA images against independent Pillow decoding, all 16 mounted-file
hashes, mouse/hover/drag/focus, CSS scaling/fractional placement, touch simulation
at DPR 2 without duplicate clicks, visibility hooks, local date/midnight, and
missing/corrupt resource errors. Runtime requests stay on the local server.
Controlled 30/60/144 Hz and jitter scenarios use the shipped shared scheduler;
live samples measured approximately 198 steps/s with no rebases. Tests distinguish
those results from historical speed and physical display/mobile-device claims.

The installed Playwright WebKit process terminates with Bus error 10 before
page load. This is recorded as unavailable rather than passed; Safari remains
untested. The validation harness initially aborted before writing successful
Chrome/Firefox results when WebKit failed to launch; it now records that optional
engine's launch failure explicitly while retaining the completed results.

Root build and preview scripts both work from `/tmp`. Repackaging from the other
working directory retains the same ZIP SHA-256. The preview serves correct JS and
WASM MIME types. Native CTest and all 924 original Java bytecode comparisons still
pass. Browser captures are indexed separately under `reference/wasm/`; the Chrome
full-page image was visually inspected. See `documentation/wasm-port.md` and
`evidence/wasm-validation.json` for commands, exact package hash and limits.

The ready-to-upload delivery is `dist/wasm/hanabi/` plus `dist/wasm/hanabi.zip`.
The root README stays English and includes launch, build and upload instructions.
This completes the web restoration/package milestone. No upload or Git push was
performed; the generated distribution remains present locally and reproducible.

Final review preserves upstream license files byte-for-byte, including their
original trailing whitespace; authored files pass the whitespace check. The
rebuilt 38-file ZIP is 353,010 bytes and its hash still matches the browser-tested
artifact. Every recorded build/packaging input hash matches the delivered source.
