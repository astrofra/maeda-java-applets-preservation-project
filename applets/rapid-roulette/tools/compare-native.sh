#!/bin/sh
# Validation only: the application itself does not need Java or Python.
set -eu
cd "$(dirname "$0")/.."
cmake -S native-sdl2 -B native-sdl2/build -DCMAKE_BUILD_TYPE=Release
cmake --build native-sdl2/build --config Release --parallel
ctest --test-dir native-sdl2/build -C Release --output-on-failure
mkdir -p desktop/build/native-reference native-sdl2/build/comparison/java
javac --release 17 -encoding UTF-8 -d desktop/build/native-reference \
    desktop/src/main/java/*.java tools/validation/NativeReference.java
java -Djava.awt.headless=true -cp desktop/build/native-reference \
    NativeReference native-sdl2/tests/timeline.txt native-sdl2/build/comparison/java
python3 tools/compare-native.py native-sdl2/build/comparison/java native-sdl2/build/validation \
    --report native-sdl2/build/comparison/report.json
