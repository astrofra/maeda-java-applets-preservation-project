#!/bin/sh
# Build and run the native C++11/SDL2 port; no Java or network needed.
set -eu
ROULETTE_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
ROULETTE_BUILD="$ROULETTE_ROOT/native-sdl2/build"
if ! command -v cmake >/dev/null 2>&1; then
    echo 'Rapid Roulette C++ requires CMake, a C++11 compiler and SDL2 development files.' >&2
    exit 1
fi
cmake -S "$ROULETTE_ROOT/native-sdl2" -B "$ROULETTE_BUILD" -DCMAKE_BUILD_TYPE=Release
cmake --build "$ROULETTE_BUILD" --config Release --target rapid_roulette --parallel
if [ -x "$ROULETTE_BUILD/Release/rapid_roulette" ]; then
    exec "$ROULETTE_BUILD/Release/rapid_roulette" "$@"
fi
exec "$ROULETTE_BUILD/rapid_roulette" "$@"
