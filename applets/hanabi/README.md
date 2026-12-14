# Hanabi Calendar — John Maeda

Java desktop restoration, C++11/SDL2 and WebAssembly ports of [Calendar #4 “Hanabi”](https://maedastudio.com/1997/cal4/index.php?category=all&next=exists&prev=exists&this=hanabi_calendar),
from John Maeda's calendar series for Shiseido.
The original classes and images have been recovered and preserved; the executable
versions are adapted from their decompilation.

## Browser package

The ready-to-upload site is in **`dist/wasm/hanabi/`**, also packaged as
**`dist/wasm/hanabi.zip`**. Upload the directory contents or extract the ZIP directly
into a static web directory. It includes the original page layout, an untouched
HTML archive, local CSS/banner, JavaScript, WebAssembly and external artwork files.

```sh
./preview-wasm.sh
# Open http://127.0.0.1:8000/
```

To rebuild, run `./build-wasm.sh` (CMake, Python 3, Git; pinned Emscripten 4.0.23
is installed locally if needed). Serve over HTTP(S), with `.wasm` as
`application/wasm`; no Java, PHP or external runtime service is needed.

Validated from the extracted ZIP in **Chrome 154 and Firefox 155**, including
303 matching state snapshots, 59 canvas images identical to native, interaction,
timing, scaling, touch simulation and browser-local dates. WebKit could not launch
on this host; Safari and physical mobile devices remain untested. See the
[web package report](documentation/wasm-port.md) and packaged `UPLOAD.txt`.

## Run C++

With **CMake 3.21+, a C++11 compiler and SDL2 development files** installed:

```sh
./run-cpp.sh
```

The root launcher builds and opens Hanabi without Java or network access. The
native executable loads its external GIFs and numeral atlas from the adjacent
`assets/` directory. SDL2 remains an installed system dependency.

```sh
./run-cpp.sh --date 2026-10-01 --seed 1997
./run-cpp.sh --help
```

## Run Java

With **JDK 17 or newer** (`java`, `javac`, `jar` on `PATH`, or `JAVA_HOME`):

```sh
./run.sh
```

The script at the repository root compiles and opens the calendar in a window
with **400 × 420 logical pixels**. It works from any working directory and does
not download anything. All images are embedded in the JAR; no connection to the
original website is needed.

Click a day to launch it as a firework, or hover the flame over it for half a
second. The flame sits slightly above the pointer. Numbers return after their
animation; each day can then change firework type. The calendar uses the system's
local date.

To reproduce the date and random seed of a reference scenario:

```sh
./run.sh --date 2026-10-01 --seed 1997
```

![Java restoration, week containing October 1, 2026](reference/java/2026-10-01-idle.png)

This image comes from the restoration, not a historical browser.

## Build and verify

The simple launcher only needs the JDK. The project also provides a SHA-256-verified
**Gradle 9.4.0** Wrapper, using a **JDK 25** toolchain and targeting **Java 17**
bytecode:

```sh
./desktop/gradlew -p desktop check installDist
./desktop/gradlew -p desktop guiSmoke
./desktop/gradlew -p desktop timingAudit
```

The first Wrapper invocation may download Gradle; add `--offline` once its
distribution is cached. No third-party libraries are needed. `check` runs the
preservation checks through `verifyRestoration`. `guiSmoke` requires a graphical
session and opens then closes a window. `timingAudit` reports controlled callback
replays and live measurements in temporary windows; its successful completion
means the diagnostic ran; its legacy replay bypasses the new scheduler and its
live sections measure the current implementation.

The JAR built by `run.sh` can also be launched directly:

```sh
java -jar desktop/build/launcher/hanabi-calendar.jar
```

`desktop/build/install/hanabi-calendar/` contains the Gradle distribution with
Unix/Windows launchers. It requires Java; no bundled JVM is provided.

Validated on **macOS 14.1 arm64, OpenJDK 25.0.2**: window, animation, mouse events,
focus loss, minimize/restore and normal close. Tests compare **924 images** against
the original `hanabi.class`, covering seven types and four random seeds at imposed
timestamps. The JAR was also run from a temporary directory outside the repository.
Windows, Linux and JVM 17 have not been tested. See the
[validation report](documentation/validation.md).

All three ports use a **fixed 5 ms simulation step**, catching up short delays
independently of presentation. Long stalls are bounded; minimize stops updates,
clears held input and hover, and rebases on return. Elapsed animation time
continues while minimized. See the [shared timing policy](documentation/timing.md)
and the preserved [earlier audit](documentation/timing-audit.md).

Native checks and Java/C++ comparison:

```sh
cmake -S native-sdl2 -B native-sdl2/build -DCMAKE_BUILD_TYPE=Release
cmake --build native-sdl2/build --config Release --parallel
ctest --test-dir native-sdl2/build -C Release --output-on-failure
./tools/compare-native.sh
./run-cpp.sh --date 2026-10-01 --seed 1997 --smoke-test
```

The comparison requires Python 3 and JDK 17+. It checks 303 state snapshots and
59 paired images, including the actual schedulers at 30/60/144 Hz and with jitter.
Native tests also passed AddressSanitizer/UndefinedBehaviorSanitizer, a real Cocoa
window, OS minimize/restore, and launch outside the repository with networking
blocked. Tested native platform: **macOS 14.1 arm64 / AppleClang 15 / SDL2 2.32.70
compatibility library**. Other platforms have not been tested. See the
[native report](documentation/native-port.md) for raster tolerances, provenance
and commands.

## Layout and provenance

| Directory | Contents |
| --- | --- |
| `archive/` | Original HTML, five classes and fourteen GIFs; URL and SHA-256 manifest |
| `source/cfr/`, `source/procyon/` | Two separate, unedited decompilations |
| `desktop/src/main/` | Java adaptation and unchanged copies of embedded images |
| `desktop/src/validation/` | Fidelity, functionality and timing diagnostics |
| `desktop/build/` | Regenerable builds and test captures, ignored by Git |
| `native-sdl2/` | C++11 model, SDL2 window, CMake, native tests and external assets |
| `native-sdl2/build*/` | Regenerable native builds and comparison output, ignored by Git |
| `wasm/` | Browser adapter, pinned build, page assembly, upload instructions and browser validation |
| `dist/wasm/` | Complete static upload directory and ZIP, regenerable and ignored by Git |
| `reference/java/`, `reference/cpp/`, `reference/wasm/` | Selected restoration captures; [conditions](reference/index.md) |
| `evidence/` | HTTP responses, inventories, disassembled bytecode and validation output |
| `tools/` | Recovery, inspection, numeral export and Java/C++ comparison tools |
| `documentation/` | [Journal](documentation/restoration-log.md), [analysis](documentation/analysis.md), validation and timing audit |

`python3 tools/recover.py` retrieves the discovered files using `wget`. Original
classes remain in the archive and are not required to launch the application.
They are used only for study and validation.

The page directory indicates 1997, while its copyright states 2005. No original
Java source or historical screenshot was found during this recovery. Formulas,
images, colors and interactions are preserved; midnight date updates, very short
clicks and the window lifecycle are adapted for current desktop applications.
Java font rendering may vary by platform; C++ uses the documented modern AWT
numeral atlas. Originals remain attributed to John Maeda and their respective
rights holders; no new license is assigned to those files.
