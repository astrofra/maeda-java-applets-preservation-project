#!/bin/sh
# Compile and launch locally: no Gradle download, browser, or network connection.
set -eu
ROULETTE_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
if [ -n "${JAVA_HOME:-}" ]; then
    ROULETTE_JAVA="$JAVA_HOME/bin/java"
    ROULETTE_JAVAC="$JAVA_HOME/bin/javac"
    ROULETTE_JAR="$JAVA_HOME/bin/jar"
else
    ROULETTE_JAVA=$(command -v java || true)
    ROULETTE_JAVAC=$(command -v javac || true)
    ROULETTE_JAR=$(command -v jar || true)
fi
if [ ! -x "$ROULETTE_JAVA" ] || [ ! -x "$ROULETTE_JAVAC" ] || [ ! -x "$ROULETTE_JAR" ]; then
    echo 'Rapid Roulette requires JDK 17 or newer (java, javac, jar) on PATH or in JAVA_HOME.' >&2
    exit 1
fi
ROULETTE_BUILD="$ROULETTE_ROOT/desktop/build/launcher"
mkdir -p "$ROULETTE_BUILD/classes"
"$ROULETTE_JAVAC" --release 17 -encoding UTF-8 -d "$ROULETTE_BUILD/classes" "$ROULETTE_ROOT"/desktop/src/main/java/*.java
"$ROULETTE_JAR" --create --file "$ROULETTE_BUILD/rapid-roulette.jar" --main-class RapidRouletteApp \
    -C "$ROULETTE_BUILD/classes" .
exec "$ROULETTE_JAVA" -jar "$ROULETTE_BUILD/rapid-roulette.jar" "$@"
