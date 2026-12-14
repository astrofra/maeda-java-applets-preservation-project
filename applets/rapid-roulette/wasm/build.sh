#!/bin/sh
set -eu
ROULETTE_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
ROULETTE_EMSDK=${ROULETTE_EMSDK:-"$ROULETTE_ROOT/wasm/build-tools/emsdk"}
if ! command -v emcc >/dev/null 2>&1 || ! emcc --version | head -1 | grep -q ' 4.0.23 '; then
    if [ ! -f "$ROULETTE_EMSDK/emsdk_env.sh" ]; then
        mkdir -p "$(dirname -- "$ROULETTE_EMSDK")"
        git clone --depth 1 --branch 4.0.23 https://github.com/emscripten-core/emsdk.git "$ROULETTE_EMSDK"
    fi
    if [ ! -f "$ROULETTE_EMSDK/.emscripten" ]; then
        "$ROULETTE_EMSDK/emsdk" install 4.0.23
        "$ROULETTE_EMSDK/emsdk" activate 4.0.23
    fi
    set +u
    . "$ROULETTE_EMSDK/emsdk_env.sh" >/dev/null
    set -u
fi
if ! emcc --version | head -1 | grep -q ' 4.0.23 '; then
    printf 'Activate Emscripten 4.0.23 in ROULETTE_EMSDK.\n' >&2
    exit 1
fi
emcc --version
emcmake cmake -S "$ROULETTE_ROOT/wasm" -B "$ROULETTE_ROOT/wasm/build" -DCMAKE_BUILD_TYPE=Release
cmake --build "$ROULETTE_ROOT/wasm/build" --parallel
python3 "$ROULETTE_ROOT/wasm/package.py"
