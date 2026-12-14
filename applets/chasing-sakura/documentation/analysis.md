# Recovered behavior and restoration decisions

## Identity and recovery

The supplied `/1998/shisgame2/` page calls the work **Game #2 "Oikake zakura"**;
its URL navigation key is `chasing_sakura`. It declares `game2.class`, with a
300 × 400 logical canvas. The HTML footer says copyright 2005; this is not evidence
that the work was created in 2005. The URL associates it with 1998. Class files
are version 45.3 (Java 1.1-compatible); this does not date their compilation.
The server's 2017 Last-Modified headers likewise do not establish creation dates.

The complete application class graph is `game2 → game2panel → IdlePanel3`.
`evidence/classes.json` contains no unresolved application dependencies.

The page sets `ticket=12157`, `hqsoundp=true`, and misspells `NAME` as `NAEM`
for `hqcolorp`. Consequently the applet uses its 216-color web palette. It also
passes the ticket to the panel *before* parsing the parameter, leaving the panel
with ticket zero. There is no `sounds` parameter, so sound starts disabled.
No `topgamers` data is supplied; the dormant remote-score display is unused.

## Media

The reachable sound loader has `sndsubsetp=true` and uses precisely seven AU
files from `aunotes4sm/`: 9a, 10a, 2b, 3b, 7b, 9b, 10b. These cover both the
Sakura melody and the sound-enable jingle. All decode as mono 8 kHz mu-law,
0.500125 seconds. The unused full-bank loader refers to 37 `aunotes4/` files;
no live code or HTML option selects it. Those unused files are not claimed recovered.

No external images are requested. The class contains a 215 × 7 bitmap font,
a 52 × 10 John Maeda signature mask, and 65 × 12 compressed Shiseido lettering.
The desktop adaptation will load losslessly extracted PNG resources. Procedural
petal geometry, colors and numerical tables remain code.

## Cross-check and timing

CFR 0.152 and Procyon 0.6.0 agree on game rules, arithmetic, events, palette,
melody, and state transitions. Their sources remain unedited reconstructions.
`javap -c -p -verbose` reports are authoritative for ambiguity. The desktop copy
retains method/field names to make comparison straightforward.

`IdlePanel3.run()` calls `step()` then sleeps 10 ms. Its drawing routine also
advances the game: live petals rotate four degrees each call, while translation
is interpolated from the last 100 ms position update. Press and release each
trigger an additional step; move and drag only update input. Thus historical
speed depended on rendering cost, thread scheduling and extra mouse events.

The restoration will use scheduled 10 ms simulation ticks, independent of Swing
painting. Each tick executes the original combined update/drawing routine.
Ordinary delays catch up, with a 250 ms cap. Longer stalls discard excess elapsed
simulation time; focus loss/minimization pauses game time and clears held input.
The civil clock continues to display local time. Due ticks are processed before
new input; original immediate press/release steps are retained without moving
simulation timestamps backwards. This is an explicit desktop timing policy,
not a claim that 1998 computers sustained exactly 100 updates per second.

Rules: collect all 120 petal cells within 60 seconds by moving the mouse, without
holding a button. Success adds remaining whole seconds to the score, raises the
level and reduces petal size. Timeout spends one of three lives; CONT starts the
next attempt. A new game resets the original fields; the original code does not
reset `granularity` on restart, and that quirk is retained.

## Planned desktop boundary

Use Swing/AWT without Applet or deprecated thread control. Keep the logical
canvas fixed at 300 × 400; add the page's sound and new-game controls beneath it.
Use Java Sound for the original AU files and local, installation-relative assets.
A root shell launcher will compile with the installed JDK and run offline.
Provide the pinned Gradle wrapper as an alternate build path. Bundled-JVM
installers and further ports are beyond the user's requested stopping point.
