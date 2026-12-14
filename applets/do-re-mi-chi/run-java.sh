#!/bin/sh
# Build incrementally, then launch the desktop game from any working directory.
# Requires JDK 25 for the Gradle build; JAVA_HOME is honored by both launchers.
set -eu

game_root=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)

"$game_root/desktop/gradlew" --quiet --console=plain \
    -p "$game_root/desktop" installDist

exec "$game_root/desktop/build/install/do-re-mi-chi/bin/do-re-mi-chi" "$@"
