#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
destination="${1:-desktop/build/decompilation}"
if [ -e "$destination" ]; then
    echo "Choose a fresh output directory: $destination already exists." >&2
    exit 1
fi
mkdir -p "$destination/cfr" "$destination/procyon" "$destination/javap"
for name in shisgame4 game4panel IdlePanel5 twod; do
    if [ -n "${CFR_JAR:-}" ]; then
        java -jar "$CFR_JAR" "archive/classes/$name.class" --outputdir "$destination/cfr"
    else
        cfr-decompiler "archive/classes/$name.class" --outputdir "$destination/cfr"
    fi
    if [ -n "${PROCYON_JAR:-}" ]; then
        java -jar "$PROCYON_JAR" -o "$destination/procyon" "archive/classes/$name.class"
    else
        procyon-decompiler -o "$destination/procyon" "archive/classes/$name.class"
    fi
    javap -classpath archive/classes -c -p -verbose "$name" > "$destination/javap/$name.txt"
done
