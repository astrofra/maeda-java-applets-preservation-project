#!/bin/sh
set -eu
ROULETTE_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
exec "$ROULETTE_ROOT/wasm/build.sh" "$@"
