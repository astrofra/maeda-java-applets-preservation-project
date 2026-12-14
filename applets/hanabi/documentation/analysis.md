# Reconstruction and desktop adaptation

The files in `source/cfr/` and `source/procyon/` are unedited decompiler output,
not recovered original source. Tool versions: CFR 0.152 and Procyon 0.6.0.
Each was run separately on all five archived classes. Full disassemblies are
in `evidence/*.javap.txt` (OpenJDK 25.0.2).

## Cross-check findings

- CFR cannot structure the two color switches in `hanabi.draw6` (and emits
  uncompilable goto notation). Procyon reconstructs the branch correctly:
  bytecode offsets 138–302 select either fading or full-intensity RGB/yellow
  colors before drawing. Use Procyon's method in an otherwise CFR-based copy.
- Procyon misplaces the float-to-int conversions in `hanabi.draw1`:
  `nsteps *= (int)radiussc` and `hsteps *= (int)radiussc` are incorrect.
  Bytecode offsets 21–40 multiply as floats and *then* convert to int.
  CFR's `(int)((float)nsteps * radiussc)` is correct and is retained.
- `Ctm` uses fixed-point Bezier subdivision, float transformations and integer
  rounding. Retain those algorithms, rather than substituting Java2D curves.
- No external media beyond fourteen GIFs is loaded. Month labels are images;
  numbers use bold Helvetica at 9, 12, 15, 18 and 21 logical pixels.

## Behavior to preserve

400 × 420 logical pixels, black background, Shiseido at (16,16), Maeda signature
at the lower right (moves above the pointer when necessary). Seven 32-pixel day
cells represent the current Sunday-to-Saturday week, with the current month label
inside today's cell. Red Sunday and cyan Saturday outlines are retained.

The flame is drawn above the pointer. Hit testing uses `(mx, my - 16)`. A hover
starts the fuse and ignites after 500 ms; holding a mouse button accelerates this.
Seven initial firework types correspond to the seven day positions; after a
cycle each mutates randomly. Durations range from 1.5 to 6 seconds, with a
600 ms recovery fade. Keep the original random number calls, timing tables,
float arithmetic, geometry, drawing order and colors.

The old `IdlePanel` sleeps 5 ms after every draw, uses obsolete AWT events and
unsafe thread stop/suspend/resume. The initial desktop adaptation uses an EDT
timer with the same nominal 5 ms interval and renders one complete logical frame
per callback; paint events only display that frame. Actual historical performance
is unknown and machine-dependent. The subsequent [timing audit](timing-audit.md)
confirms that the callback-based update loop does not yet meet the current skill's
fixed-step/catch-up requirements.

## Deliberate desktop changes

- Replace Applet with a fixed-size Swing window; embed unchanged GIFs in the JAR.
- Replace obsolete thread lifecycle and mouse handling; clear held input on
  focus loss, stop updates on minimize, and stop the timer on close. Elapsed
  animation time continues while minimized, causing a jump on resume.
- Remember short clicks between timer ticks so a quick press/release still
  ignites the selected day. Hover timing and the 16-pixel flame offset remain.
- Use monotonic milliseconds for animation (and the supplied frame time for the
  recovery phase), separate from civil dates.
- Replace legacy `Date` arithmetic and an obsolete December bug workaround with
  `LocalDate`. Refresh once on a changed date. The old implementation repeatedly
  rebuilt the week from 23:59:31 to 23:59:59, then missed midnight itself.
- Preserve logical resolution on HiDPI screens. Font rasterization and physical
  display scale depend on the current JVM/platform; no historical screenshot
  is available to certify identical browser-era typography.

Technical references: [CFR](https://www.benf.org/other/cfr/),
[Procyon](https://github.com/mstrobel/procyon/wiki/Java-Decompiler),
[Gradle 9.4.0 compatibility](https://docs.gradle.org/9.4.0/userguide/compatibility.html).
