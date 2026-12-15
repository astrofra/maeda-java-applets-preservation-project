# Maeda Studio applet inventory

The 14 December 2026 crawl followed 67 distinct artwork links from the legacy
`all` catalogue. Nineteen pages declare applets directly. Two linked pages add
Symmetry and CyberPoinsettia Pickup, for **21 applet entry points with recovered
artwork code**.
The archived Flora entry and the supplied URL declare the same applet. The
linked panorama download is a further Java work described by the site, with an
unrecovered executable archive. The additional historical Concentrics page has
an archived entry class and missing artwork dependencies.
[Maeda Studio catalogue](https://maedastudio.com/oldindex.php?category=all)

| Work | Entry point | Logical size | Current delivery |
| --- | --- | --- | --- |
| [Cosmos / Orbit Calendar](../applets/orbit/) | `Cal0.class` | 400 × 300 | C++11/SDL2 and WASM |
| [Line Calendar](../applets/line/) | `cal1.class` | 460 × 400 | Java reference, C++11/SDL2 and WASM |
| [Flora Calendar](../applets/flora/) | `cal2.class` | 400 × 400 | Java reference, structurally aligned C++11/SDL2 and WASM |
| [Hanabi Calendar](../applets/hanabi/) | `calhanabi.class` | 400 × 420 | Java reference, C++11/SDL2 and WASM |
| [Umi/Aki Calendar](../applets/umiaki/) | `cal5.class` | 400 × 400 | C++11/SDL2 and WASM |
| [Snowflake Calendar](../applets/snow/) | `cal6.class` | 400 × 400 | C++11/SDL2 and WASM. Five GIFs supplied from the sibling Umi/Aki calendar, with recorded provenance |
| [do re mi-chi](../applets/do-re-mi-chi/) | `game1.class` | 500 × 250 | Java reference, C++11/SDL2 and WASM. Ten prior audio reconstructions |
| [Chasing Sakura](../applets/chasing-sakura/) | `game2.class` | 300 × 400 | Java reference, C++11/SDL2 and WASM |
| [Number Racer](../applets/number-racer/) | `game3.class` | 600 × 320 | C++11/SDL2 and WASM with the original page's silent configuration. The optional AU families remain unresolved |
| [Rapid Roulette](../applets/rapid-roulette/) | `shisgame4.class` | 500 × 250 | Java reference, C++11/SDL2 and WASM |
| [Graphic for IMDA](../applets/imda/) | `imda.class` | 640 × 320 | C++11/SDL2 and WASM |
| [Sony Online](../applets/sony3/) | `sony3.class` | 400 × 400 | C++11/SDL2 and WASM |
| [Jeans](../applets/jeans/) | `levi.class` | 283 × 190 | C++11/SDL2 and WASM |
| [CyberPoinsettia](../applets/cyberpoinsettia/) | `Poinsettia.class` | 400 × 420 | C++11/SDL2 and WASM, with the original plant editor and message interface. Sending remains disabled. The green logo GIF is missing |
| [CyberPoinsettia Pickup](../applets/cyberpoinsettia-pickup/) | `PoinsettiaPickup.class` | 380 × 420 | C++11/SDL2 and WASM, with local playback of archived `hexdata` cards. The historical CGI is unavailable |
| [CyberAsagao](../applets/cyberasagao/) | `CyberAsagao.class` | 400 × 460 | C++11/SDL2 and WASM, with six recovered menu GIFs and the original editing and preview paths. Sending remains disabled |
| [CyberOrchid](../applets/cyberorchid/) | `CyberOrchid.class` in `AppletClasses.jar` | 404 × 410 | C++11/SDL2 and WASM, with seven drawing styles and the original card editing interface. Sending remains disabled |
| [Mori Golf](../applets/morigolf/) | `TrivialApplet.class` in its own JAR | 256 × 256 | C++11/SDL2 and WASM, with six original courses and a browser copy of the archived tutorial |
| [FontPark Water](../applets/moriwater/) | `TrivialApplet.class` in its own JAR | 300 × 400 | C++11/SDL2 and WASM, with four original glyph atlases selected by the page's `sizes` parameter |
| [FontPark Tree](../applets/moritree/) | `TrivialApplet.class` in its own JAR | 400 × 400 | C++11/SDL2 and WASM, with both original glyph atlases |
| [Symmetry for Oneline.com](../applets/symmetry/) | `TrivialApplet.class` in its own JAR | 400 × 400 | C++11/SDL2 and WASM |
| [Oneline.com panorama](../applets/oneline/) | Advertised `panorama.zip` | Unverified | Original preview film and full-size GIFs recovered. The viewer ZIP remains missing |
| [Concentrics](../applets/concentrics/) | `Concentrics.class` | 400 × 300 | Historical Maeda Studio page and Java wrapper recovered. `ConcentricOne.class` and `MsgPanel.class` are missing |

## Identity and provenance

`maeda-recreation-calendar2` is an earlier restoration of Flora. The six class
files match Flora's recovered classes by SHA-256. The imported project lives in
[Flora's earlier snapshot](../applets/flora/previous/calendar2/) and has no separate
launch page. Line has different bytes, a different entry class and a different
logical size. The Morisawa apps and Symmetry share the name `TrivialApplet` but
have different JARs and select different panels. Their shared class names are
preserved in their individual implementation directories.

The archived [catalogue](../catalogue/catalogue.html), [page inventory](../catalogue/index.json)
and [linked page records](../catalogue/linked/manifest.json) identify where each
work was found. Dataset entries `reduce` and `misspell` returned HTTP 500 in the
live crawl. Their archived pages show PHP forms. The archived Shiseido index
lists the six calendars already represented in the delivery. The Whitney's
historical listing points to the older Concentrics page and the DNP page for the
Oneline.com project. DNP's 2001 capture describes the project's closure at the
end of 2000 and links to the status report. [Wayback capture records](../catalogue/wayback/manifest.json)
[Whitney Idea Line database](https://artport.whitney.org/commissions/idea-line/textonly.html)

Dynamic filenames, missing media and HTTP timeouts are recorded in the
individual `archive/manifest.jsonl` files. Auxiliary classes shipped in the same
JAR can describe other artworks without being entry points of the page.
