#!/bin/sh
set -eu
ROULETTE_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
if [ ! -f "$ROULETTE_ROOT/dist/wasm/rapid-roulette/index.html" ]; then
    "$ROULETTE_ROOT/build-wasm.sh"
fi
ROULETTE_PORT=${1:-8000}
printf 'Rapid Roulette: http://127.0.0.1:%s/ (Ctrl+C to stop)\n' "$ROULETTE_PORT"
exec python3 -m http.server "$ROULETTE_PORT" --bind 127.0.0.1 --directory "$ROULETTE_ROOT/dist/wasm/rapid-roulette"
