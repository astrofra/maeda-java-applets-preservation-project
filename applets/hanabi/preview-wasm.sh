#!/bin/sh
set -eu
HANABI_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
HANABI_SITE="$HANABI_ROOT/dist/wasm/hanabi"
if [ ! -f "$HANABI_SITE/index.html" ]; then
    echo 'Build the upload package first: ./build-wasm.sh' >&2
    exit 1
fi
HANABI_PORT=${1:-8000}
printf 'Open http://127.0.0.1:%s/ (Ctrl-C to stop)\n' "$HANABI_PORT"
exec python3 -m http.server "$HANABI_PORT" --bind 127.0.0.1 --directory "$HANABI_SITE"
