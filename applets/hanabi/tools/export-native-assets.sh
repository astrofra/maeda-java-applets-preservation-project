#!/bin/sh
set -eu
HANABI_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
mkdir -p "$HANABI_ROOT/desktop/build/asset-export" "$HANABI_ROOT/native-sdl2/assets/ims"
cp "$HANABI_ROOT"/archive/assets/ims/*.gif "$HANABI_ROOT/native-sdl2/assets/ims/"
javac --release 17 -encoding UTF-8 -d "$HANABI_ROOT/desktop/build/asset-export" "$HANABI_ROOT/tools/validation/ExportNumerals.java"
java -Djava.awt.headless=true -cp "$HANABI_ROOT/desktop/build/asset-export" ExportNumerals "$HANABI_ROOT/native-sdl2/assets"
