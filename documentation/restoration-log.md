# Restoration log

## 14 December 2026

The user asked to follow the Maeda Studio catalogue from Flora, import seven local restorations without their Git histories, and prepare native C++11/SDL2 and WebAssembly builds for delivery to John Maeda. They identified *Dans l’intimité du code*, version 4, as the research context and requested fidelity to the structure of the original code.

The initial Flora page responds over HTTPS and declares `cal2.class` at 400 × 400. The live homepage links to a surviving legacy catalogue at `/oldindex.php`. The research account, §§ 3.2–5, treats the recovered bytecode and independent decompilations as the baseline, and specifically requires preserving Flora's `addval()`, double `mvector()` and `petal2()` operation order.

The older `maeda-recreation-calendar2` project identifies its target incorrectly in its inherited README. All six of its archived classes are byte-identical to Flora's, so the snapshot belongs inside Flora as an earlier reconstruction. Line Calendar has its own `cal1.class` and stays separate. The older Flora project contains generated native packages and large presentation videos. The import comprises source, archival bytecode, original image assets and tracked still references. The untouched originals of omitted prior outputs remain in their originating repository.

The legacy `category=all` catalogue supplied 67 distinct artwork pages. The starting Flora URL and its two HTML refresh redirects are archived alongside that crawl. Nineteen distinct catalogue pages declare applets. The `oneline.com` page separately links a Java panorama ZIP that returned 404. The `reduce` and `misspell` pages returned 500 in the live crawl. The direct classes and JARs were checked for valid class structure/ZIP integrity, and both CFR and Procyon outputs were retained where produced. Dynamic image/audio names were checked separately for the calendars and Number Racer. The catalogue crawl records the concrete URL and HTTP result for each discovery.

The working tree contains snapshots of the six existing applet projects and the older Flora variant. The original project commit IDs are recorded solely as provenance. The research PDF was supplied locally and read in place.

Manual inspection of the catalogue's linked pages found two more applet entry
points. The Oneline.com Symmetry page contains a `TrivialApplet` that selects
`ssymmetrypanel`, and the CyberPoinsettia pickup page loads `PoinsettiaPickup`.
Their parent links and response hashes are in `catalogue/linked/manifest.json`.
The Symmetry JAR contains additional panels. The page selects only Symmetry.
The download advertised as `panorama.zip` still returned 404 when retried.

Existing browser ports were rebuilt using Emscripten 4.0.23. Flora uses the
structurally aligned port documented in the research account. The same browser
compiler builds the new SDL2 ports from the C++11 model sources used natively.
Line retains `cal1` and its staged zoom calculations. Orbit, Umi/Aki, Sony Online,
Jeans, Symmetry and do re mi-chi retain the recovered artwork classes and draw
order. The common adapter handles SDL windows and replaces individual AWT
primitives without owning any artwork state. See `fidelity.md` for method-level
correspondences, known divergences and outstanding comparisons.

The local import checkpoint was removed at the user's request. The archive and
all continuing work remain in the working tree. The user placed further commits and push on hold.

Marina Mihalakis's delivery note identifies `johnmaeda` as the GitHub account
with which François should share the work. John will handle publication on
his website. The note concerns repository access and the credit for the
restoration. No GitHub invitation, publication or push was sent in this round.

The final package was extracted and exercised in Chrome 159 and Playwright
Firefox 155 over local HTTP, using all eleven canvases. Jeans matched both
seeded archived-Java frames exactly in both browsers. Playwright WebKit exited
with a bus error during engine startup, including with locale `C`. The test
could not reach an artwork in that engine. The seven new native invocations
passed from outside the repository. Archive verification found 257 matching
manifest entries and passed five JAR CRC checks.

François approved committing and pushing the first delivery with John Maeda
credited in a `Co-authored-by` trailer. The trailer uses the GitHub `noreply`
address already attributed to `johnmaeda` on his public commits. The research
PDF and generated upload archive remain local.

The local preview now opens a static gallery of the eleven delivered applets.
Its screenshots come from the restored canvases at their native sizes.
The artwork links open the existing applet pages in the same tab, and the
launcher serves the generated site through Python's loopback HTTP server.
[Gallery provenance](../gallery/README.md).

The gallery was pushed in `26b0d32` with John Maeda's co-author trailer.
Snowflake, Graphic for IMDA and Number Racer then joined the local SDL2 and
WebAssembly package. The three archived Java programs were exercised in a
local AWT host. Chrome and Firefox opened and exercised all fourteen packaged
works. The Snowflake archive retains nine original external GIFs and records
the provenance of five sibling-calendar files used to complete the runtime
set. Number Racer follows the published page's silent configuration.

The FontPark pass resolved media filenames from the published applet parameters.
Four Water atlases, six Mori Golf courses, six thumbnails, five alternate
course pages, and the course tutorial HTML and QuickTime file were recovered
from Maeda Studio. Both Tree atlases were already archived. The three SDL2 and
WASM ports preserve the indexed pixel operations of `pxg8` and the selected
page path through the original applet classes. The QuickTime tutorial has a
documented MP4 conversion for the static delivery.

The final pass added CyberAsagao, CyberOrchid, CyberPoinsettia and the linked
CyberPoinsettia Pickup applet. All six dynamically named Asagao menu GIFs
were recovered from Maeda Studio. Orchid's AWT component dimensions were
measured in a local host running the original JAR. The Poinsettia ports share
the plant model and scene engine, with separate composition and Pickup entry
points. The archived Java check established the original center offset and
generated card bytes that the original Pickup decoded locally.

The archived pages describe sending as disabled. Pickup accepts historical
`hexdata` locally and falls back to its login scene when no valid card data is
supplied. The demo card data and the `shissmallg.GIF` editor logo remain
unrecovered. The port displays the editor with the remaining recovered media.
The [fidelity record](fidelity.md) describes the checks and adaptations.

The static package covers all 21 recovered Java artworks in the surviving
catalogue and its linked pages, with
original-size gallery captures, per-artwork pages and checksums. The separately
advertised Oneline.com panorama still awaits executable recovery.

After the final browser test, the Wayback Machine supplied the `reduce` and
`misspell` pages. Their archived controls post text to PHP. The Shiseido archive
index recovered through the Whitney points to the six calendars already in the
delivery. The Whitney listing also led to Concentrics, an older Maeda Studio
page. Its captured Java 1.1-compatible wrapper specifies a 400 × 300 applet
whose artwork is in `ConcentricOne`. The class replay supplies only the wrapper.
Both live host variants returned 404 for `ConcentricOne.class` and
`MsgPanel.class`, and the Wayback queries produced no captures for them.
The project preserves the recovered page and class with both decompilations.
[Concentrics recovery](../applets/concentrics/README.md).

## 15 December 2026

François requested a further Wayback search for Concentrics and the Oneline.com
panorama. The 1998 Concentrics page matches the stored 2007 page after line
ending normalization. The CDX index supplies the wrapper and a thumbnail.
Exact searches yielded no entries for `ConcentricOne.class` or `MsgPanel.class`.
[Concentrics recovery](../applets/concentrics/README.md).

The panorama ZIP index records 404 responses and a 2017 redirect whose replay
timed out. The January 2017 capture on the bare domain also records HTTP 404.
The original film and both full-size GIFs were recovered from
Wayback. All four newly recovered media files, including the Concentrics
thumbnail, match their indexed payload digests. The gallery footer records
the missing Java files and links to the original film.
[Panorama recovery](../applets/oneline/README.md).
