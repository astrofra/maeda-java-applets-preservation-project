#!/bin/sh
# Compile and launch the native C++11 / SDL2 version from any working directory.
set -eu
PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
if ! command -v cmake >/dev/null 2>&1; then
    echo 'CMake, a C++ compiler and SDL2 development files are required.' >&2
    exit 1
fi
cmake -S "$PROJECT_DIR/native-sdl2" -B "$PROJECT_DIR/native-sdl2/build" -DCMAKE_BUILD_TYPE=Release
cmake --build "$PROJECT_DIR/native-sdl2/build" --config Release --parallel
if [ "${1:-}" = '--build-only' ]; then exit 0; fi
exec "$PROJECT_DIR/native-sdl2/build/chasing-sakura" "$@"
