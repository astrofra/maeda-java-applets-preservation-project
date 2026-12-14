# Recovered evidence and decompilation

The recovered page identifies **Calendar #2 "Line"**, with `cal1.class`,
`codebase="."`, a 460 × 400 applet and `macpatch=false`. The URL places it
under 1997; the HTML footer says copyright 2005. Neither establishes the exact
compilation date. The class format is 45.3 and its embedded SourceFile is
`cal1.java`; no original Java source has been recovered.

The dependency graph contains one application class, `cal1`, and Java platform
classes only. Two GIFs are loaded from the same directory, without computed
paths: `shiseido.gif` (107 × 22) and `maeda.gif` (39 × 39). Both are single-frame
GIF87a files; no substituted assets or generated fonts are needed. HTML banners
are page decoration, not applet dependencies. See the [manifest](../archive/manifest.jsonl),
[HTML inventory](../evidence/applet.json) and [class inventory](../evidence/classes.json).

## Decompiler baseline

Both unedited outputs are preserved: [CFR 0.152](../source/cfr/cal1.java) and
[Procyon 0.6.0](../source/procyon/cal1.java). CFR is the adaptation baseline.
Variable names reconstructed by a decompiler are not evidence of Maeda's local
variable spelling. Recovered field and method names are retained.

The [javap disassembly](../evidence/cal1.javap.txt) resolves these differences:

- CFR emits an unreachable final `break` in the infinite `run()` loop;
  bytecode loops back after the interrupted-sleep handler. The desktop loop
  requires cooperative shutdown in any case.
- Procyon emits invalid boolean array subscripts for `stsp[n >= 12]`;
  bytecode and CFR select the integer indices 1 or 0.
- Procyon restructures loops and expressions more extensively. CFR retains
  the arithmetic steps and branches used as the readable baseline.
- `handleEvent` mouse-down deliberately falls through into shared press/release
  handling. This is retained, including its clock reads.

## Mechanisms preserved

The single class builds the month/day/hour/minute text tables, measures them at
72 points, then scales their placement using integer arithmetic. The diagonal
timeline progressively exposes days, hours, minutes and seconds. Existing
`Helvetica`, black/red/gray/white colors and drawing order remain intact.

`magicfun` uses four stages of 150, 250, 350 and 450 increments with scale
boundaries 1, 72, 1728, 103680 and 6220800. Zoom uses elapsed milliseconds and
20 increments per second; the engine requests an update then sleeps 30 ms.
At the last boundary `magicfun(1200)` itself returns -70; the caller immediately
clamps to the maximum. That oddity must not be silently corrected.

The calendar uses the current local civil date. `elem_sec=60`, the date API's
deprecated accessors, leap-year formula, initialization-only year selection,
redundant margin assignment, unused fields and repeated line drawing are
documentary evidence and are preserved. The page's `macpatch=false` must be
supplied even on modern macOS; it is an old arithmetic workaround, not present-day
OS detection. Font rendering depends on the installed JVM and fonts.
