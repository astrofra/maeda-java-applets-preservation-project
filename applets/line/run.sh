#!/usr/bin/env bash
# Build and launch with a local JDK; assets stay as original external GIF files.
set -euo pipefail

ROOT_DIR=$(CDPATH= cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
BUILD_ONLY=false
case "${1:-}" in
    '') ;;
    --build-only) BUILD_ONLY=true ;;
    *) printf 'Usage: %s [--build-only]\n' "$0" >&2; exit 2 ;;
esac
if (( $# > 1 )); then
    printf 'Usage: %s [--build-only]\n' "$0" >&2
    exit 2
fi

JDK_CANDIDATES=()
if [[ -n "${JAVA_HOME:-}" ]]; then
    JDK_CANDIDATES+=("$JAVA_HOME/bin")
fi
if JAVAC_PATH=$(command -v javac); then
    JDK_CANDIDATES+=("$(dirname -- "$JAVAC_PATH")")
fi
if [[ -x /usr/libexec/java_home ]]; then
    if MAC_JDK=$(/usr/libexec/java_home 2>/dev/null); then
        JDK_CANDIDATES+=("$MAC_JDK/bin")
    fi
fi
JDK_CANDIDATES+=(/opt/homebrew/opt/openjdk/bin /usr/local/opt/openjdk/bin)

JDK_BIN=''
for CANDIDATE in "${JDK_CANDIDATES[@]}"; do
    if [[ ! -x "$CANDIDATE/java" || ! -x "$CANDIDATE/javac" || ! -x "$CANDIDATE/jar" ]]; then
        continue
    fi
    if ! JDK_VERSION=$("$CANDIDATE/javac" -version 2>&1); then
        continue
    fi
    JDK_MAJOR=${JDK_VERSION#javac }
    JDK_MAJOR=${JDK_MAJOR%%.*}
    JDK_MAJOR=${JDK_MAJOR%%-*}
    case "$JDK_MAJOR" in ''|*[!0-9]*) continue ;; esac
    if (( JDK_MAJOR >= 21 )); then
        JDK_BIN=$CANDIDATE
        break
    fi
done
if [[ -z "$JDK_BIN" ]]; then
    printf 'A JDK version 21 or later is required. Set JAVA_HOME to its installation directory.\n' >&2
    exit 1
fi

BUILD_DIR="$ROOT_DIR/desktop/build/launcher"
mkdir -p "$BUILD_DIR/classes" "$BUILD_DIR/assets"
"$JDK_BIN/javac" --release 21 -encoding UTF-8 -d "$BUILD_DIR/classes" \
    "$ROOT_DIR"/desktop/src/main/java/*.java
cp "$ROOT_DIR/archive/assets/maeda.gif" "$ROOT_DIR/archive/assets/shiseido.gif" \
    "$BUILD_DIR/assets/"
"$JDK_BIN/jar" --create --file "$BUILD_DIR/line-calendar.jar" \
    --main-class LineCalendarDesktop -C "$BUILD_DIR/classes" .

if [[ "$BUILD_ONLY" == true ]]; then
    printf 'Built %s\n' "$BUILD_DIR/line-calendar.jar"
    exit 0
fi
exec "$JDK_BIN/java" -jar "$BUILD_DIR/line-calendar.jar"
