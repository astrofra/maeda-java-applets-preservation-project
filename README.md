# John Maeda Java Applet Preservation

This repository archives the Java applets linked from Maeda Studio and prepares
the restorations for modern browsers. The first delivery contains **11 works**
in C++11/SDL2 and WebAssembly. The [catalogue inventory](documentation/catalogue.md)
records all 21 identified applet entries, the separately advertised Oneline.com
panorama, and the remaining recovery and porting work.

## Web delivery

The complete static collection is generated at `dist/wasm/site/`. The matching
upload archive is `dist/wasm/maeda-studio-wasm.zip`. It includes a collection
index, independent artwork directories, original page snapshots, external
media, library notices, and SHA-256 checksums. See the [hosting instructions](documentation/UPLOAD.txt).

Build using CMake, Python 3 and Emscripten 4.0.23. Activate the SDK or set
`MAEDA_EMSDK` to its directory. Then run the build and serve the output locally.

```sh
./tools/build-wasm.sh
python3 -m http.server 8000 --directory dist/wasm/site
```

Open `http://localhost:8000/`. For the ZIP verification, install Playwright
1.63.0 where Node can resolve it. The script tests the extracted archive under a
nested HTTP URL, checks asset hashes and exercises the artwork canvases.

```sh
MAEDA_BROWSERS=chromium,firefox node tools/verify-delivery.cjs
```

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
