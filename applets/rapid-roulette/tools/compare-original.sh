#!/bin/sh
# The legacy probe requires java.applet (tested with JDK 25) and a graphical session.
# The restored application itself has no java.applet dependency.
set -eu
cd "$(dirname "$0")/.."
ROULETTE_COMPARE="$PWD/desktop/build/comparison"
mkdir -p "$ROULETTE_COMPARE/original-classes" "$ROULETTE_COMPARE/restored-classes"
javac --release 17 -encoding UTF-8 -cp archive/classes -d "$ROULETTE_COMPARE/original-classes" \
    tools/validation/GameFieldScenario.java tools/validation/OriginalProbe.java
java -Djava.awt.headless=false -cp "$ROULETTE_COMPARE/original-classes:archive/classes" \
    OriginalProbe "$ROULETTE_COMPARE/original"
javac --release 17 -encoding UTF-8 -d "$ROULETTE_COMPARE/restored-classes" \
    desktop/src/main/java/*.java tools/validation/GameFieldScenario.java tools/validation/RestoredProbe.java
java -Djava.awt.headless=true -cp "$ROULETTE_COMPARE/restored-classes" \
    RestoredProbe "$ROULETTE_COMPARE/restored"
cmp "$ROULETTE_COMPARE/original/frames.txt" "$ROULETTE_COMPARE/restored/frames.txt"
echo 'PASS: all 800 original/restored frame hashes and recorded ring states match exactly.'
