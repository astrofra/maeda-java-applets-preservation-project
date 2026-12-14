#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
ROULETTE_EXPORT=desktop/build/asset-export
mkdir -p "$ROULETTE_EXPORT"
javac --release 17 -encoding UTF-8 -d "$ROULETTE_EXPORT" \
    desktop/src/main/java/*.java tools/validation/ExportNativeAssets.java
java -Djava.awt.headless=true -cp "$ROULETTE_EXPORT" ExportNativeAssets "${1:-native-sdl2/assets}"
