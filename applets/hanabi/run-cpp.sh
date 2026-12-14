#!/bin/sh
# Offline native build and launch. Requires a C++11 compiler, CMake and SDL2.
set -eu
HANABI_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
HANABI_BUILD="$HANABI_ROOT/native-sdl2/build"
if ! command -v cmake >/dev/null 2>&1; then
    echo 'Hanabi C++ requires CMake, a C++11 compiler and SDL2 development files.' >&2
    exit 1
fi
cmake -S "$HANABI_ROOT/native-sdl2" -B "$HANABI_BUILD" -DCMAKE_BUILD_TYPE=Release
cmake --build "$HANABI_BUILD" --config Release --target hanabi --parallel
HANABI_PROGRAM="$HANABI_BUILD/hanabi"
if [ -x "$HANABI_BUILD/Release/hanabi" ]; then HANABI_PROGRAM="$HANABI_BUILD/Release/hanabi"; fi
exec "$HANABI_PROGRAM" "$@"
