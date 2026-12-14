# Fidelity and validation record

The preservation baseline is archived Java bytecode. CFR and Procyon outputs
record two readings of that evidence. The Java desktop ports and C++11 code are
restorations. The research text *Dans l’intimité du code*, version 4, §§ 3.2–5,
explains the requirement to preserve the construction steps expressed in the
code. In Flora this applies to `addval()`, both `mvector()` calls, and the
sequence of curve operations in `petal2()`.

## Prior restorations checked in this round

| Work | Evidence and result |
| --- | --- |
| Flora | The [faithful C++ implementation](../applets/flora/native-cpp-faithful/src/) is the build source. The validation checked 64 recovered methods, 1,228 arithmetic inputs and 119 frames. The largest measured Java/C++ difference was 0.636% of pixels in a frame. Chrome matched all 18 deterministic canvas frames from the native reference and exercised mouse, touch and resource errors. |
| Chasing Sakura | Java passed 90 checks. The Chrome validator matched 814 states, six canvas frames and seven PCM decodes against Java and native evidence. It also checked the scheduler across 30, 60 and 144 Hz, jitter and long stalls. [Restoration](../applets/chasing-sakura/documentation/) |
| Hanabi | The Java reference matched 924 frames against archived `hanabi.class`. Chrome matched 303 states and 59 canvas frames against the previous Java/native comparison. [Restoration](../applets/hanabi/documentation/) |
| Rapid Roulette | The Java and native rule checks passed. Chrome checked 846 states, 27 canvas frames and 32 timing checkpoints against Java and native evidence. [Restoration](../applets/rapid-roulette/documentation/) |
| Line | The Java desktop reference matched 1,202 `magicfun` inputs, 57 state comparisons and 41 renders against archived `cal1.class`. The live Java window test exercised zoom, drag, focus loss and worker exit. The new C++ port has separate browser checks described below. [Desktop correspondence](../applets/line/documentation/fidelity.md) |
| do re mi-chi | The Java reference checked decoding of all 33 named runtime sounds, its original-only mode, first GO, scaled input, focus loss and shutdown. Its original-bytecode replay and the reconstructed-audio recipes are retained from the earlier project. [Restoration](../applets/do-re-mi-chi/documentation/) |

## Newly ported C++11 artwork classes

The C++ ports use one source model for SDL2 and WebAssembly. Class and method
boundaries in the table are retained when they express artwork behavior. The
platform adapter supplies clocks, input, image and font services, logical-size
windows and SDL presentation. It replaces the discontinued AWT/Applet window,
media trackers and direct screen drawing. Arimo and FreeType replace the
system-selected Helvetica/System face for works that draw text. Glyph metrics,
round rectangles, arcs, polygon edges and some clip boundaries can differ from
AWT. Each originally external GIF ships as a file, with its source bytes and
checksum available for recovered assets and documented substitutes.

| Work and recovered methods | C++ correspondence and deviations |
| --- | --- |
| [Line](../applets/line/native-sdl2/src/artwork.cpp) | `cal1` preserves `cachestrlens`, `calccurvals`, `calcfeb`, `initpaints`, `magicfun`, `redraw`, `drawrefline`, `drawtick`, `drawdisp` and `handleEvent`. `init` uses the recovered `macpatch=false`, loads both GIFs and starts the SDL lifecycle. `run` preserves elapsed zoom arithmetic with the original 30 ms delay between eligible updates. SDL presentation replaces `paint`, the cached screen graphics and the immutable clip-size check. HTML metadata stays in the archive. Tests checked leap-year setup, zoom stage boundaries, maximum and release. |
| [do re mi-chi](../applets/do-re-mi-chi/native-sdl2/src/artwork.cpp) | `game1` forwards the recovered start, sound and score interface to `game1panel`. `IdlePanel3` retains the mathematical and graphics helpers and its platform methods move to the SDL host. `game1panel` retains `loadsnds`, `doinits`, `buildgame`, `pressedbut`, drawing, music service, restart and bitmap decoding methods. The archived page omits `topgamers`, and the effective ticket is zero as in the original call order. The first-GO timer correction comes from the Java restoration. The SDL and WASM scheduler use 10 ms scheduled updates, with stale catch-up capped at 250 ms and an immediate redraw after press/release. The Java Swing timer has a different callback policy. The sound button opens an SDL mixer that uses archived AU files plus ten explicitly labelled prior WAV reconstructions. The browser test checked 33 loaded notes, first GO, elapsed seconds, restart and audio submissions. Full native/Java game replay and listening comparisons are pending. |
| [Jeans](../applets/jeans/native-sdl2/src/artwork.cpp) | `levi` retains `blend`, `myb`, `dop`, `dop2`, `paint`, `mouseDown` and the input behavior of `handleEvent`. Original unused image fields are retained and AWT component/layout state is supplied by the SDL host. Java's 48-bit RNG and Gaussian cache reproduce the weave shade sequence for a supplied seed. Both sampled textures were pixel-identical to archived `levi.class` in Chrome and Firefox, including a press at (100, 120). |
| [Cosmos / Orbit](../applets/orbit/native-sdl2/src/artwork.cpp) | `Cal0` owns `UniverseCal` with its recovered clock strip, credit animation and event routes. `orbit`, `efloatsin` and `eint` retain their individual easing, clock reads, formulas and method names. SDL replaces the retained AWT graphics context and repaints on the original 50 ms cadence. Optional fontsize metadata stays in the archive, and the live page uses its default size. The order of month length and year assignment is retained. Tests exercised creating a new orbit, changing its axes, and resetting using the Shiseido logo. |
| [Umi/Aki](../applets/umiaki/native-sdl2/src/artwork.cpp) | `cal5` and `IdlePanel` retain the panel boundary and event loop. `cal5panel` retains `updatedate`, `buildfonts`, `calccanyonposcols`, `drawascanyon`, `transit`, `calckitepos`, `calckitejustcols`, `calckiteposcols`, `drawaskite`, `mouseDown`, `drawdecals` and `redraw`. `copyArea` uses an offscreen surface copy to retain the canyon accumulation. The browser draws at eligible updates with the original 20 ms delay and 500 ms elapsed transition. Its test checked the leap-day date and both mode transitions. |
| [Sony Online](../applets/sony3/native-sdl2/src/artwork.cpp) | `sony3`, `IdlePanel4`, `sony3panel` and this work's distinct `Ctm` are retained. The authored RLE and path arrays remain where the Java defines them. `decodejmrle1`, `rendervec`, `drawtag2`, `drawball`, `redraw`, the bitmap decoders, matrix operations and `BCurve` keep their recovered operation order. AWT `MemoryImageSource`, polygon rasterization and the worker lifecycle have SDL counterparts. The recovered pause and status helpers have no corresponding controls on the archived page and remain in the Java decompilation. The browser test pulled the tag and observed the transition into the next state. Later animation stages still need a deterministic Java comparison. |
| [Symmetry](../applets/symmetry/native-sdl2/src/artwork.cpp) | `TrivialApplet` selects `ssymmetrypanel`, which retains `ggg99panel`, `IdlePanel3`, `clockable`, `extd`, `ctm2` and `lbuf`. The eight transformations, shared trace buffers, matrix copies, draw-before-clock order, and eight external arrow GIFs are retained. SDL handles the 10 ms trace updates and the press/release step before the legacy component click hooks. The eight paths keep their per-update drawing order. The browser test exercised trajectory recording, dragging and release. The other artworks and engine modules shipped in the same JAR stay archived. |
| [Snowflake](../applets/snow/native-sdl2/src/artwork.cpp) | `cal6` selects `cal6panel` with the original two offscreen surfaces and `IdlePanel` routes the pointer events. `updatedate`, `redraw`, `blend`, `mouseEnter`, `mouseExit` and the key-to-erase path retain their original roles. The 8 ms schedule caps stale work at 240 ms. The nested angle assignments from CFR are sequenced explicitly. Eight archived month images match Umi/Aki byte for byte. Four unrecovered months and the unrecovered Shiseido logo load files from that sibling calendar with [recorded provenance](../applets/snow/reconstruction/manifest.json). The archived Java and the port both changed from six- to sevenfold symmetry on the circular pointer sequence. |
| [Graphic for IMDA](../applets/imda/native-sdl2/src/artwork.cpp) | `imda` owns `imdapanel`, which retains `animateinit`, `dostep`, `animate`, `drawtang`, `transit2`, the layout and the signature construction. `tpack` retains each shape's scalar state, and `fatom`, `Ctm` and `IdlePanel` retain their own method boundaries. The source overrides the HTML text parameter with the same string before building the animation. SDL replaces the AWT images, window and clock. The archived Java and port start with 31 positions, enter the same first arrangement, and enlarge the selected tangram while pressed. |
| [Number Racer](../applets/number-racer/native-sdl2/src/artwork.cpp) | `game3`, `game3panel` and `IdlePanel3` retain the panel structure, bitmap decoders, road projection, state machine, score packing, timing and restart. Missing AU clips are represented by their original lookup names. The published page starts silent and exposes only `new game`. The ticket is effectively zero because Java reads the HTML value after constructing the panel. SDL schedules 10 ms updates with a stale-work cap. The translated `getpoints2` checks the segment index before reading the next element. Archived Java and the port agree on the start button location, state transition, opening life count, cycle stop and reset. Optional leaderboard parameters and full race replay are unverified. |
| [FontPark Water](../applets/moriwater/native-sdl2/src/artwork.cpp) | `moriwater`, `droplet`, `perlinnoise`, `aim`, `aimcluster` and `pxg8` keep the original drawing order, clipping, six-bit blend lookup, four sprite-sheet sizes, seed-zero noise and falling and floating phases. The `elementAt(i)` lookup inside the original inner `j` loop is retained. The renderer publishes the `MemoryImageSource` pixels through an indexed SDL buffer. The original 10 ms eligible redraw interval and 40 ms elapsed drop update are preserved. The Java and port checks exercise the first drop, target water level and floating phase. |
| [FontPark Tree](../applets/moritree/native-sdl2/src/artwork.cpp) | `moritree`, `node`, `plop`, `jpt` and `threedbuf2` retain the separate branch growth, depth coordinates, cleanup and flying glyph routines. The unused `zsort` follows Procyon where CFR could not structure the original loop. Owned and borrowed references preserve the Java tree and current growth nodes. The temporary transform stack has a C++ bounds guard. A key arriving before the first tree redraw is ignored until the growth node exists. The first 45 glyphs, four attachments on the first growth call and space-triggered atlas change are covered by the browser and archived-Java checks. |
| [Mori Golf](../applets/morigolf/native-sdl2/src/artwork.cpp) | `morigolf`, `player`, `twrap`, `tqu`, `tpod`, `tpodblend` and `tpodblend2` retain the stroke queue, ordered interpolation, scrolling, bitmap coverage test and per-player state. The original square-root expression is sequenced after updating both offsets. `img.rasterize(3)` preserves the course's blue-channel conversion, and the draw surface still uses the original indexed lookup. The archive has six course GIFs, six thumbnails and [the QuickTime tutorial](../applets/morigolf/archive/assets/tutorial.mov). The six static course pages use the start and target values from their original HTML. Java and browser checks cover player selection, scrolling and drag. The browser checks also cover releasing a stroke and the five alternate starting positions. |
| [CyberAsagao](../applets/cyberasagao/native-sdl2/src/artwork.cpp) | `Garden`, `Visuals`, `Ctm`, `MenuPanel`, `MainPanel`, `StatusPanel`, `MsgText`, `MsgPaint`, `Page` and `CalendarPart` retain the original drawing and component boundaries. The six menu GIF filenames come from the Java. The SDL text component replaces AWT `TextArea` and the adapter supplies pointer capture and redraw. Java and browser checks exercise the leaves, flowers, freehand drawing and preview. Browser checks also cover typing and editing the message. |
| [CyberOrchid](../applets/cyberorchid/native-sdl2/src/artwork.cpp) | `Orchid` retains the seven style variations, the growth formulas and the draw order. `GraphicsCards`, `TitleCard`, `MyCmdBar`, `OrPanel`, `StylePanel`, `ShowOrc` and the slider classes retain separate draw, input and layout functions. The control positions follow the measured archived Java layouts. Java and browser checks cover drawing and style changes. The browser checks also exercise sliders, greetings and freehand input. |
| [CyberPoinsettia](../applets/cyberpoinsettia/native-sdl2/src/artwork.cpp) | `PoinsettiaPanel` retains the page order and its event and rendering functions. `tg3`, `tgo2`, `tgpage`, `Ctm`, `threed`, `my3`, `mycube`, `mytriangle`, `myenvelope`, `CalendarPart`, `TextField3`, `PoinsettiaPlant` and `EdelNode` preserve the scene graph, transforms, growing plant, palette preview and offscreen composition. `IdlePanel2` retains the 10 ms redraw interval and its two-pixel horizontal center offset. The recovered `shissmall.GIF` is included. `shissmallg.GIF`, used by the message editor, returned HTTP 404 and the editor skips that image. |
| [CyberPoinsettia Pickup](../applets/cyberpoinsettia-pickup/native-sdl2/src/artwork.cpp) | The separate `PoinsettiaPickupPanel` retains its login animation and reuses the shared Java-derived plant and scene classes. `CyberIOPoinsettia` retains the archived card byte format, including its UTF-16 message. Java defaults an absent `hexdata` parameter to `:)` and tries its decode branch. The port selects that branch for valid card data and displays the login scene otherwise. Login displays local service status. The historical demo card was unrecovered. The browser test uses a three-node card fixture with known bytes. |

Each FontPark JAR selects one type-9 `tgo2custom` in `fparkpanel.redraw`.
The shared C++ `tg2` and `tgpage` keep this page's slot, birth clock, draw
dispatch and indexed refresh. Unselected menus, transitions and applications
in the bundled toolkit remain in the archived JARs. The 30 ms scroll and tree
redraw cadence comes from their `IdlePanel3` classes. Water retains its separate
8-bit blitter rule, which includes source runs at level 63.

The three card composers retain composition, preview and date controls in the
static build. The archived work pages describe sending as disabled. Pickup
accepts an archived hexadecimal card at `cyberpoinsettia-pickup/#hexdata=<hex>`
over HTTP or in `assets/pickup.hex` beside the native executable. The decoder
validates the archived tree and string before rendering. The historical CGI
transport stays in the Java archive.

## Package checks and limits

The output ZIP was extracted outside the repository and served under an HTTP
subdirectory with spaces and a non-ASCII character. Google Chrome 159 and
Playwright Firefox 155 exercised all 21 canvases and their interactions,
checked logical sizes, verified relative requests to the local package and
validated package file hashes. The deterministic browser run used
`Pacific/Auckland`. It exercised the new SDL artwork models through their
compiled browser entry points. Native tests used SDL2 on macOS arm64.

The fixed-seed Jeans comparison uses the raw canvas data. A browser screenshot
of a centered canvas can include a one-pixel CSS placement offset, and the raw
comparison confirms the internal 283 × 190 image. Reproduce the original
images with JDK 25 using `tools/reference/JeansReference.java` and the archived
class, using the command in `tools/reference/verify-jeans.py`.

Run `MAEDA_JAVA_HOME=/path/to/jdk-21 python3 tools/reference/verify-round2.py`
on a desktop with AWT to exercise the three added applets directly from the
archived classes using a minimal local host. The Java captures use the real
system clock and the browser state checks use imposed timestamps. The captures
support a visual comparison of geometry, controls and layer ordering.
Use `tools/reference/verify-fontpark.py` with the same JDK variable for the
three FontPark JARs and `tools/reference/verify-cards.py` for the recovered
Cyber artwork classes.

Historical JVM/display matching is unverified. Modern standalone Java sources
are imported for the six existing projects. The additional finds retain their
bytecode and independent decompilations, with executable C++11 ports where
listed. New ports other than Jeans still need an end-to-end comparison against
original Java frames across their complete interactions. Physical mobile devices,
Safari, Windows and Linux remain unverified in this round. The Playwright
WebKit process exited with a bus error before loading a page. The outstanding
archive recovery and unclassified pages are tracked in the [catalogue](catalogue.md).
