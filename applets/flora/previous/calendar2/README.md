# Maeda Calendar 2 Reactivation

Preservation project note, 14 December 2026. This is an earlier reconstruction
of Flora Calendar. All six archived classes in this snapshot match the Flora
archive byte for byte. Its historical README below retains the earlier
identification. The current Flora implementation is [here](../../README.md).

This repository is a 2026 preservation and reactivation effort around `cal2`, an old Java calendar applet by John Maeda.

The recovered material here is the applet code and support classes needed to study and eventually run the work again. Although this project sits in the context of Maeda's early 2005s experiments, the recovered `cal2` files align with the `Line Calendar` entry preserved in the Maeda Studio 1997 archive.

## Contents

- `applets/`: recovered `.class` files
- `source/cfr/`: archival source regenerated with CFR
- `source/procyon/`: archival source regenerated with Procyon
- `desktop/`: runnable desktop port with local assets and Gradle wrapper
- `native-sdl2/`: standalone C17 + SDL2 reimplementation
- `decompile_cal2.py`: helper script to rebuild the decompiled sources

## Regenerate

```bash
python3 decompile_cal2.py
```

## Run Desktop Port

```bash
cd desktop
./gradlew run
```

## Run Native SDL2 Port

```bash
cmake -S native-sdl2 -B native-sdl2/build
cmake --build native-sdl2/build
./native-sdl2/build/maeda_cal2
```

On Windows, use the packaging script to build the executable, copy the SDL2 runtime, and stage the runnable files under `bin/win64`:

```bat
native-sdl2\package_windows.bat
bin\win64\maeda_cal2.exe
```

## Build macOS App Bundle

```bash
./native-sdl2/package_macos_app.sh
open bin/osx.app
```

The script creates a Finder-clickable app bundle at `bin/osx.app`, embeds the SDL2 dylib, and copies the native assets into the bundle resources.

Status: the recovered `source/*` trees remain archival snapshots; runnable ports now live under `desktop/` and `native-sdl2/`.

## References

- See : https://www.linkedin.com/posts/johnmaeda_javacals-1997-wow-i-was-surprised-that-activity-7386046517641420800-fJzw
