#!/bin/sh
set -eu
SAKURA_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
SAKURA_PORT=${1:-8000}
if [ ! -f "$SAKURA_ROOT/dist/wasm/chasing-sakura/index.html" ]; then
    "$SAKURA_ROOT/build-wasm.sh"
fi
printf 'Chasing Sakura: http://127.0.0.1:%s/ (Ctrl-C to stop)\n' "$SAKURA_PORT"
exec python3 -m http.server "$SAKURA_PORT" --bind 127.0.0.1 --directory "$SAKURA_ROOT/dist/wasm/chasing-sakura"
