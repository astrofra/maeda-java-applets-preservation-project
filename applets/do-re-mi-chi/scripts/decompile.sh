#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
# CFR/Procyon executables must be on PATH (versions used: 0.152 / 0.6.0).
# A fresh output directory keeps the checked-in reconstructions untouched.
destination="${1:-desktop/build/decompilation}"
mkdir -p "$destination/cfr" "$destination/procyon" "$destination/javap"
for name in game1 game1panel IdlePanel3; do
  cfr-decompiler "archive/classes/$name.class" --outputdir "$destination/cfr"
  procyon-decompiler -o "$destination/procyon" "archive/classes/$name.class"
  javap -classpath archive/classes -c -p -verbose "$name" > "$destination/javap/$name.txt"
done
