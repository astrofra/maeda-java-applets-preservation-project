#!/bin/sh
# Build and run without downloading Gradle or contacting the original website.
set -eu
HANABI_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
if [ -n "${JAVA_HOME:-}" ]; then
    HANABI_JAVA="$JAVA_HOME/bin/java"
    HANABI_JAVAC="$JAVA_HOME/bin/javac"
    HANABI_JAR="$JAVA_HOME/bin/jar"
else
    HANABI_JAVA=$(command -v java || true)
    HANABI_JAVAC=$(command -v javac || true)
    HANABI_JAR=$(command -v jar || true)
fi
if [ -z "$HANABI_JAVA" ] || [ -z "$HANABI_JAVAC" ] || [ -z "$HANABI_JAR" ]; then
    echo 'Hanabi requires a JDK 17 or newer (java, javac and jar), on PATH or in JAVA_HOME.' >&2
    exit 1
fi
HANABI_BUILD="$HANABI_ROOT/desktop/build/launcher"
mkdir -p "$HANABI_BUILD/classes"
"$HANABI_JAVAC" --release 17 -encoding UTF-8 -d "$HANABI_BUILD/classes" "$HANABI_ROOT"/desktop/src/main/java/*.java
"$HANABI_JAR" --create --file "$HANABI_BUILD/hanabi-calendar.jar" --main-class HanabiApp \
    -C "$HANABI_BUILD/classes" . -C "$HANABI_ROOT/desktop/src/main/resources" .
exec "$HANABI_JAVA" -jar "$HANABI_BUILD/hanabi-calendar.jar" "$@"
