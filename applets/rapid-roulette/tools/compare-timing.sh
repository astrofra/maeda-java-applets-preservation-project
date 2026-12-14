#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
cmake -S native-sdl2 -B native-sdl2/build -DCMAKE_BUILD_TYPE=Release
cmake --build native-sdl2/build --config Release --parallel
mkdir -p desktop/build/native-reference
python3 tools/timing-scenarios.py native-sdl2/build/timing-scenarios.txt
native-sdl2/build/roulette_timing_tests native-sdl2/assets \
    native-sdl2/build/timing-scenarios.txt native-sdl2/build/timing-native.txt
javac --release 17 -encoding UTF-8 -d desktop/build/native-reference \
    desktop/src/main/java/*.java tools/validation/NativeReference.java tools/validation/TimingReference.java
java -Djava.awt.headless=true -cp desktop/build/native-reference TimingReference \
    native-sdl2/build/timing-scenarios.txt native-sdl2/build/timing-java.txt
python3 tools/compare-timing.py native-sdl2/build/timing-java.txt \
    native-sdl2/build/timing-native.txt --report evidence/timing-comparison.json
