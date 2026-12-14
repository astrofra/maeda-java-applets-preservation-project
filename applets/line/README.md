# Calendar #2 "Line" — John Maeda

A faithful Java desktop restoration of the calendar linked from
[Maeda Studio's 1997 archive](https://maedastudio.com/1997/cal2/index.php?category=all&next=exists&prev=exists&this=line_calendar).
The page actually loads `cal1.class` at 460 × 400 pixels.

The downloaded bytecode and media are preserved unchanged. Java sources in
`source/` are decompilations, not recovered original source. The desktop copy
retains the graphic algorithms, names, tables and integer arithmetic, with
necessary platform changes documented separately.

## Repository

- `archive/`: original HTML, class and two GIFs, with provenance and SHA-256 hashes.
- `source/cfr/`, `source/procyon/`: unedited independent decompilations.
- `evidence/`: HTTP responses, inventories, bytecode and verification reports.
- `desktop/`: Java desktop adaptation, build configuration and external assets.
- `documentation/`: [work log](documentation/restoration-log.md) and
  [source findings](documentation/source-findings.md).

## Run

Install a JDK version 21 or later, then run:

```sh
./run.sh
```

The launcher compiles the Java sources, copies the original GIFs unchanged and
opens the desktop window. It uses `JAVA_HOME`, an available JDK on PATH, or a
standard macOS JDK location. No Gradle installation or network connection is
needed by this launcher. Paths containing spaces and another working directory
are supported. `./run.sh --build-only` builds without opening a window.

Move the pointer to a point on the diagonal, hold the mouse button to zoom,
drag to shift the focus and release to float back. The calendar follows the
current local year and time. Closing the window stops the animation engine.
Its drawing area is fixed at the original 460 × 400 logical pixels.

## Fidelity and validation

All 16 decompiled methods and every recovered field are retained. Ten methods
are textually unchanged, including `drawdisp`, `magicfun`, `calcfeb`, `init` and
`calccurvals`. The six changed methods contain documented lifecycle/display
adaptations. See the [complete correspondence](documentation/fidelity.md).

Tested on macOS arm64 with OpenJDK 25.0.2: compilation targeting Java 21,
1,202 zoom-function inputs, 57 state comparisons and 41 pixel-identical frames
against the original binary on the same JVM. A live AWT window test verifies
zoom, drag, release and shutdown using synthetic events. A relocated JAR with
external GIFs starts from an unrelated working directory.

The [reference images](reference/index.md) are new comparison captures, not
historical screenshots. Historical fonts/JVM rasterization and other operating
systems have not been validated. No bundled JVM, native port or browser port
is included.

Optional reproducible Gradle build and checks (JDK 25; a display is required):

```sh
./desktop/gradlew -p desktop prepareDesktop verifyRestoration verifyWindow
```

The pinned Gradle Wrapper may download Gradle on first use. Reports are in
[`evidence/verification.log`](evidence/verification.log),
[`evidence/structural-comparison.json`](evidence/structural-comparison.json) and
[`evidence/relocation.json`](evidence/relocation.json).

Artwork and recovered materials are credited to John Maeda. The page's footer
states copyright 2005; the URL's 1997 date is recorded separately. No additional
license for these historical materials is inferred.
