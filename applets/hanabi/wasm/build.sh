#!/bin/sh
set -eu
HANABI_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
HANABI_EMSDK=${HANABI_EMSDK:-"$HANABI_ROOT/wasm/build-tools/emsdk"}
if ! command -v emcc >/dev/null 2>&1 || ! emcc --version | head -1 | grep -q ' 4.0.23 '; then
    if [ ! -f "$HANABI_EMSDK/emsdk_env.sh" ]; then
        mkdir -p "$(dirname -- "$HANABI_EMSDK")"
        git clone --depth 1 --branch 4.0.23 https://github.com/emscripten-core/emsdk.git "$HANABI_EMSDK"
    fi
    if [ ! -f "$HANABI_EMSDK/.emscripten" ]; then
        "$HANABI_EMSDK/emsdk" install 4.0.23
        "$HANABI_EMSDK/emsdk" activate 4.0.23
    fi
    set +u
    EMSDK_QUIET=1 . "$HANABI_EMSDK/emsdk_env.sh" >/dev/null
    set -u
fi
if ! emcc --version | head -1 | grep -q ' 4.0.23 '; then
    echo 'Activate Emscripten 4.0.23 or select it with HANABI_EMSDK.' >&2
    exit 1
fi
emcc --version
emcmake cmake -S "$HANABI_ROOT/wasm" -B "$HANABI_ROOT/wasm/build" -DCMAKE_BUILD_TYPE=Release
cmake --build "$HANABI_ROOT/wasm/build" --parallel
python3 "$HANABI_ROOT/wasm/package.py"
