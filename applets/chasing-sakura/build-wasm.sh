#!/bin/sh
set -eu
SAKURA_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
exec "$SAKURA_ROOT/wasm/build.sh" "$@"
