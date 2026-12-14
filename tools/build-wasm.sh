#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
if [ -n "${MAEDA_EMSDK:-}" ]; then
    . "$MAEDA_EMSDK/emsdk_env.sh" >/dev/null
fi
if ! command -v emcc >/dev/null || ! emcc --version | head -n 1 | grep -q '4\.0\.23'; then
    echo 'Activate Emscripten 4.0.23 or set MAEDA_EMSDK to its SDK directory.' >&2
    exit 1
fi
for artwork in chasing-sakura flora hanabi rapid-roulette; do
    "applets/$artwork/build-wasm.sh"
done
emcmake cmake -S ports/sdl2 -B .build/sdl2-wasm -DCMAKE_BUILD_TYPE=Release
cmake --build .build/sdl2-wasm --parallel
python3 tools/package-delivery.py
