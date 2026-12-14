# Recovery and behavior reference

The archived `.class` files are the original recovered artifacts. Files under `source/cfr/` and `source/procyon/` are unedited decompiler outputs, **not original Java source**. The desktop adaptation is derived from CFR and checked against Procyon and disassembled bytecode.

## Identity and provenance

The [retrieved page](../archive/pages/page.html) declares `shisgame4.class` at `http://www.maedastudio.com/1998/shisgame4/`, with a 500 × 250 surface. That host redirects to `maedastudio.com`. The 1998 URL, 2005 page copyright, and 2017 server modification timestamps describe different evidence; compilation date is unknown.

See [manifest](../archive/manifest.jsonl), [HTML inventory](../evidence/applet.json), [class inventory](../evidence/classes.json), and the `*.javap.txt` files for source evidence. The dependency graph is `shisgame4 → game4panel → IdlePanel5 → twod`; the latter classes also contain type references back to the host/helper.

## Preserved behavior

- Logical geometry: 500 × 250, 16 layers, radii `42 + 14*i`, starting layer 1. The maze center moves to keep the player's marker near the display center.
- Current-ring speed per simulation frame uses integer arithmetic: `(mouseX - 250) * (35 * (16 - layer) / 16) / 500`, clamped to the surface's horizontal bounds. Other rings use a 100 ms interpolation interval and their randomized direction/speed.
- Ring openings are `60 - level*2` degrees. A click tests the original signed-triangle intersection; successful clicks advance, misses retreat. Holding the button counts once until release.
- START leads to the 1,500 ms countdown and 60-second round. WIN credits remaining seconds, then NEXT. Three timeouts lead to GAME OVER. The HTML's external new-game button requests restart.
- J/L adjust the angle by five degrees; I advances one layer. These original keyboard shortcuts are retained, although the page only describes the mouse.
- Preserve integer divisions, float rounding, alternating gray rings, white/light-gray openings, orange curved numerals, and embedded logos and pixel text. The nominal 10 ms worker interval now supplies a fixed simulation step shared in policy across all three ports.
- `ticket` is effectively 0 despite the HTML value because of the original initialization order. No `topgamers` list is supplied. High-color mode is enabled.

## Resource closure

No image or font file is fetched by the original. `jmarr`, `shischars`, `ffchars`, and `acs` hold the logo, pixel font and curved numeral data. The System font is used only by the absent high-score list and unused palette demo.

`loadsnds`, `loadsndsubset`, `myloadsnd`, and `sndplay2` form dormant audio utilities. There are no calls from initialization, input, or rendering into these utilities. Their constructed `aunotes4/` and `aunotes4sm/` paths are recorded in the reconstructions, but are not runtime dependencies of this work as presented by the page. No replacement audio or neighboring artwork's media is introduced.

## Cross-decompilation review

CFR 0.152 and Procyon 0.6.0 agree on constructor parameters, the late ticket assignment, random float draws, the asymmetric `(int)(value + 0.5)` rounding, triangle orientation tests, click latch, timing, state transitions, and embedded data. CFR preserves original local names more directly. The original `IdlePanel5.run` loop and unsafe `Thread.stop()` are replaced rather than recompiled unchanged.

## Desktop changes and limits

- `game4panel` retains the recovered drawing, graphic tables, geometry, state machine and scoring. `IdlePanel5` is a new Swing host, and `RapidRouletteApp` replaces the browser/applet container. The original unused `twod` vector helper stays in the archive and is not a runtime dependency of the desktop host.
- Mutable state, input and the 10 ms timer run on the event dispatch thread. A fixed-step clock catches up due simulation ticks using their scheduled timestamps, then Swing paint displays the last RGB buffer. Original immediate press/release steps are retained. No worker thread or deprecated Applet API remains in production code.
- Durations use a monotonic clock anchored to startup wall time. The displayed clock uses local civil time. Initial timestamps are set consistently, avoiding the original first-frame calculation from timestamp zero. A deterministic random source and clock can be supplied by tests; defaults remain live/random.
- The surface is fixed at 500 × 250 logical pixels, with normal OS HiDPI mapping and no extra game scaling or antialiasing. New game is a Swing button outside the game surface.
- Minimize stops updates and restore restarts them. Time spent minimized still counts toward a running round, consistent with the original use of elapsed time. Focus loss clears held input to prevent a stuck click. Closing disposes the timer and graphics, allowing normal JVM exit.
- The I shortcut could place the original at its final ring before a click checked `klev + 1`, indexing beyond the arrays. The adaptation guards this final-layer boundary. The test suite covers the formerly unsafe click.
- Applet audio and high-score parameter plumbing are omitted because the supplied page never activates them. The original code is retained in the archive and decompilations. Unused palette/score drawing helpers remain for traceability.
- Actual browser-era frame pacing cannot be established without a historical runtime recording. The initial restoration used a nominal timer only; the later user-requested [timing unification](timing.md) makes simulation independent of ordinary callback delays across Java, native C++ and WASM. This intentional normalization is not a claim of historical browser cadence equivalence.

## Reproduce recovery and analysis

```sh
python3 tools/recover.py
python3 tools/inspect_applet_page.py archive/pages/page.html --url 'https://maedastudio.com/1998/shisgame4/index.php?category=all&next=exists&prev=exists&this=rapid_roulette'
python3 tools/inspect_classes.py archive/classes
./tools/decompile.sh
```

`decompile.sh` requires CFR 0.152, Procyon 0.6.0, and `javap` on PATH, or explicit `CFR_JAR` / `PROCYON_JAR` paths. It writes fresh results under `desktop/build/decompilation` by default, preserving the checked-in outputs.
