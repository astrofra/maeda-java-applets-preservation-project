# John Maeda Java Applet Preservation

This repository archives the Java applets linked from Maeda Studio and prepares
the restorations for modern browsers. The **21 applet entries recovered from the
surviving catalogue and its linked pages** have C++11/SDL2 and WebAssembly builds.
The [catalogue inventory](documentation/catalogue.md) also records Concentrics,
the Oneline.com panorama, and the outstanding archive and media recoveries.

## Web delivery

The complete static collection is generated at `dist/wasm/site/`. The matching
upload archive is `dist/wasm/maeda-studio-wasm.zip`. It includes a collection
gallery with a screenshot for each work, independent artwork directories, original page snapshots, external
media, library notices, and SHA-256 checksums. See the [hosting instructions](documentation/UPLOAD.txt).

Build using CMake, Python 3 and Emscripten 4.0.23. Activate the SDK or set
`MAEDA_EMSDK` to its directory. Build the package once, then launch the local
Python server and open the gallery.

```sh
./tools/build-wasm.sh
./run-gallery.sh
```

The launcher serves the gallery at `http://127.0.0.1:8000/` and opens it in your
default browser. Use `./run-gallery.sh --port 0` to select a free port, or
`python3 tools/serve-gallery.py --no-browser` to start only the server.
[Gallery screenshot provenance](gallery/README.md).

For ZIP verification, install Playwright 1.63.0 where Node can resolve it.
The script tests the extracted archive under a nested HTTP URL, checks asset
hashes and exercises the artwork canvases.

```sh
MAEDA_BROWSERS=chromium,firefox node tools/verify-delivery.cjs
```

### GitHub Pages

After building the gallery, run `python3 tools/export-pages.py` to copy the
static site from `dist/wasm/site/` to `docs/`. The script updates matching
paths and adds `.nojekyll` so GitHub Pages serves the static files directly.
Commit the exported files on the branch configured to publish `/docs`.
[GitHub Pages publishing source](https://docs.github.com/en/pages/getting-started-with-github-pages/configuring-a-publishing-source-for-your-github-pages-site).

## Source and verification

- `applets/` keeps each work's archived page, class files or JAR, decompilations,
  prior reconstructions, artwork sources and verification evidence together.
- `ports/sdl2/` contains the platform replacements for the new C++11 ports.
- `catalogue/` preserves the inventoried pages and linked resource metadata.
- [Import provenance](documentation/imports.tsv) identifies the seven local
  repository snapshots. The older `calendar2` snapshot belongs to Flora.
- [Fidelity and validation](documentation/fidelity.md) traces the artwork
  methods and distinguishes bytecode checks, Java reference checks and browser
  checks.

For the new native ports, install SDL2 and FreeType. The CMake build copies each
work's runtime media next to its executable.

```sh
cmake -S ports/sdl2 -B .build/sdl2 -DCMAKE_BUILD_TYPE=Release
cmake --build .build/sdl2 --parallel
.build/sdl2/line/line
```

Flora, Hanabi, Chasing Sakura and Rapid Roulette retain their original project
build entry points under `applets/`. Their project READMEs describe their Java
and native comparisons and the web packaging workflow.

The artwork and historic site are by John Maeda. The [restoration log](documentation/restoration-log.md)
records the restoration choices and the use of François Gutherz's research text.
