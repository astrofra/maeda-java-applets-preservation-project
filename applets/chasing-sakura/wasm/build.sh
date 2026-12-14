#!/bin/sh
set -eu
SAKURA_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
SAKURA_EMSDK=${SAKURA_EMSDK:-"$SAKURA_ROOT/wasm/build-tools/emsdk"}
if ! command -v emcc >/dev/null 2>&1 || ! emcc --version | head -1 | grep -q ' 4.0.23 '; then
    if [ ! -f "$SAKURA_EMSDK/emsdk_env.sh" ]; then
        mkdir -p "$(dirname -- "$SAKURA_EMSDK")"
        git clone --depth 1 --branch 4.0.23 https://github.com/emscripten-core/emsdk.git "$SAKURA_EMSDK"
    fi
    if [ ! -f "$SAKURA_EMSDK/.emscripten" ]; then
        "$SAKURA_EMSDK/emsdk" install 4.0.23
        "$SAKURA_EMSDK/emsdk" activate 4.0.23
    fi
    set +u
    . "$SAKURA_EMSDK/emsdk_env.sh" >/dev/null
    set -u
fi
if ! emcc --version | head -1 | grep -q ' 4.0.23 '; then
    printf 'Activate Emscripten 4.0.23 in SAKURA_EMSDK.\n' >&2
    exit 1
fi
emcc --version
emcmake cmake -S "$SAKURA_ROOT/wasm" -B "$SAKURA_ROOT/wasm/build" -DCMAKE_BUILD_TYPE=Release
cmake --build "$SAKURA_ROOT/wasm/build" --parallel
python3 "$SAKURA_ROOT/wasm/package.py"
