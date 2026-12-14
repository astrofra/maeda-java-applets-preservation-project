#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
cmake -S native-sdl2 -B native-sdl2/build -DCMAKE_BUILD_TYPE=Release
cmake --build native-sdl2/build --parallel
mkdir -p desktop/build/native-reference native-sdl2/build/comparison/java native-sdl2/build/comparison/cpp
javac --release 17 -encoding UTF-8 -d desktop/build/native-reference desktop/src/main/java/*.java tools/validation/NativeReference.java
python3 tools/native-scenarios.py native-sdl2/build/comparison/scenarios.txt
java -Djava.awt.headless=true -cp desktop/build/native-reference:desktop/src/main/resources NativeReference \
    native-sdl2/build/comparison/scenarios.txt native-sdl2/build/comparison/java
native-sdl2/build/hanabi_reference native-sdl2/assets native-sdl2/build/comparison/scenarios.txt native-sdl2/build/comparison/cpp
python3 tools/compare-native.py native-sdl2/build/comparison/java native-sdl2/build/comparison/cpp \
    --report native-sdl2/build/comparison/report.json
