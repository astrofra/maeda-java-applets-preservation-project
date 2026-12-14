# Visual reference index

The images under `java/` are **captures of the restored Java application**, produced on
2026-10-01 on macOS 14.1 arm64 / OpenJDK 25.0.2. None is a historical capture or
promotional image. Implementation: the Java restoration milestone recorded in
Git alongside this index; original inputs are identified by `archive/manifest.jsonl`.

Logical surface: 400 × 420. Saved images: 400 × 420, one image pixel per logical
pixel. Native GUI used the platform's default HiDPI scale; Robot's screen capture
is returned at logical resolution. No resizing or image editing was applied.

| File under `java/` | Capture conditions |
| --- | --- |
| `2026-10-01-idle.png` | Offscreen renderer, calendar 2026-10-01, seed 1997, first frame at t=1000 ms, pointer (0,0), no button |
| `2026-10-01-fireworks.png` | Offscreen renderer, same date/seed; Sunday hover at (104,372) from t=1100, ignition t=1600; Monday quick click, ignition t=1605; then pointer cleared; 5 ms ticks through t=4900 |
| `2026-10-01-live-window-content.png` | Live native window, same date/seed, Saturday press then drag/release to (250,300); saved framebuffer at roughly 750 ms after opening; timing not deterministic |
| `2026-10-01-live-screen.png` | Robot screen capture restricted to that live window's content, immediately after the preceding frame capture; animation may advance between them |

Re-running checks writes new captures to `desktop/build/validation/` and
`desktop/build/gui-smoke/`. These selected preservation references are not
overwritten by the tests.

## C++ references

Files under `cpp/` were generated on 2026-10-01 using the native restoration
milestone committed with this section, on macOS 14.1 arm64, AppleClang 15 and
SDL2 2.32.70 (compatibility library). They are modern restoration captures,
not historical screenshots. PNGs are lossless conversions of the 400 × 420
software framebuffer PPM files, with one image pixel per logical pixel.

| File under `cpp/` | Conditions |
| --- | --- |
| `2026-10-01-idle.png` | Date 2026-10-01, seed 1997, first step t=1000, pointer (0,0), no button; Java/C++ comparison fixture |
| `2026-10-01-fireworks.png` | Same date, seed 0, all seven types ignited at t=1000; 5 ms steps through t=3500, pointer (0,0); visually inspected beside the Java frame |
| `2026-10-01-live-content.png` | Real Cocoa SDL window with date 2026-10-01 and seed 1997; synthetic Saturday click, focus clearing, OS minimize/restore; framebuffer saved on smoke-test close, nondeterministic wall time |

The native live capture records the framebuffer, not the OS compositor. HiDPI
presentation uses SDL logical sizing. New test runs write into
`native-sdl2/build/` without overwriting these references. Font provenance is
in `native-sdl2/assets/numerals-provenance.txt`.

## WebAssembly references

Files under `wasm/` were captured on 2026-10-01 from the extracted static upload
ZIP, served outside the repository under `/gallery/Hanabi été/`. They belong to
the web restoration milestone committed with this index. The exact tested ZIP
hash, browser versions and checks are in `evidence/wasm-validation.json`.
These are modern restoration screenshots, not historical browser evidence.

| File under `wasm/` | Capture conditions |
| --- | --- |
| `2026-10-01-chrome-page.png` | Chrome 154.0.8037.58, macOS arm64, viewport 1000x1000, DPR 1; full original-layout page adaptation |
| `2026-10-01-chrome-fireworks.png` | Same browser, actual 400x420 canvas at DPR 1 |
| `2026-10-01-firefox-page.png` | Firefox 155.0, same viewport/DPR; full original-layout page adaptation |
| `2026-10-01-firefox-fireworks.png` | Firefox actual 400x420 canvas at DPR 1 |

All four captures use calendar date 2026-10-01, seed 0, all seven types ignited
at t=1000 ms, 5 ms steps through t=3500 ms and pointer (0,0). Screenshots were
not resized or retouched. The full Chrome page was visually inspected. The
validator writes fresh screenshots and DPR 2 touch captures under ignored
`wasm/build/validation/`; it does not overwrite these selected references.
