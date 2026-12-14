#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
: "${ORIGINAL_JAVA_HOME:?Set ORIGINAL_JAVA_HOME to a JDK 21 installation (Applet still available)}"
desktop/gradlew -p desktop --no-daemon testClasses
java -Djava.awt.headless=true -Duser.timezone=UTC \
  -cp desktop/build/classes/java/main:desktop/build/resources/main:desktop/build/classes/java/test \
  RuntimeProbe evidence/runtime-desktop
mkdir -p desktop/build/original-probe
"$ORIGINAL_JAVA_HOME/bin/javac" -cp archive/classes -d desktop/build/original-probe \
  scripts/original-harness/ProbePanel.java desktop/src/test/java/ProbeSupport.java \
  desktop/src/test/java/RuntimeProbe.java
"$ORIGINAL_JAVA_HOME/bin/java" -Djava.awt.headless=false -Duser.timezone=UTC \
  -cp desktop/build/original-probe:archive/classes RuntimeProbe evidence/runtime-bytecode
cmp evidence/runtime-desktop/audio-trace.csv evidence/runtime-bytecode/audio-trace.csv
for scene in 01-waiting 02-playing 03-level-clear 04-game-over; do
  cmp "evidence/runtime-desktop/$scene.png" "evidence/runtime-bytecode/$scene.png"
done
printf '%s\n' 'PASS: original bytecode and desktop audio traces + 4 rendered frames match byte for byte.'
