#!/bin/sh
# Build and launch from any working directory; no network or Gradle required.
set -eu
PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
if [ -n "${JAVA_HOME:-}" ]; then
    JAVA_CMD="$JAVA_HOME/bin/java"
    JAVAC_CMD="$JAVA_HOME/bin/javac"
    JAR_CMD="$JAVA_HOME/bin/jar"
else
    JAVA_CMD=java
    JAVAC_CMD=javac
    JAR_CMD=jar
fi
if ! "$JAVAC_CMD" -version >/dev/null 2>&1; then
    echo 'Install JDK 21 or newer, or set JAVA_HOME to its directory.' >&2
    exit 1
fi
BUILD_DIR="$PROJECT_DIR/desktop/build/standalone"
rm -rf -- "$BUILD_DIR/classes"
mkdir -p "$BUILD_DIR/classes"
"$JAVAC_CMD" --release 21 -encoding UTF-8 -d "$BUILD_DIR/classes" "$PROJECT_DIR"/desktop/src/main/java/*.java
"$JAR_CMD" --create --file "$BUILD_DIR/chasing-sakura.jar" --main-class ChasingSakura -C "$BUILD_DIR/classes" .
mkdir -p "$BUILD_DIR/assets"
cp -R "$PROJECT_DIR/desktop/assets/." "$BUILD_DIR/assets/"
if [ "${1:-}" = '--build-only' ]; then
    echo "Built $BUILD_DIR/chasing-sakura.jar"
    exit 0
fi
exec "$JAVA_CMD" -jar "$BUILD_DIR/chasing-sakura.jar" "$@"
