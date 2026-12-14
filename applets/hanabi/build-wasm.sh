#!/bin/sh
set -eu
HANABI_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
exec "$HANABI_ROOT/wasm/build.sh" "$@"
