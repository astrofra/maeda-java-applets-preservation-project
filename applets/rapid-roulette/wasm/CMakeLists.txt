cmake_minimum_required(VERSION 3.21)
project(rapid_roulette_wasm LANGUAGES CXX)
if(NOT EMSCRIPTEN)
    message(FATAL_ERROR "Use ../build-wasm.sh or configure through emcmake")
endif()
set(CMAKE_CXX_STANDARD 11)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)
set(CMAKE_EXPORT_COMPILE_COMMANDS ON)
set(native "${CMAKE_CURRENT_SOURCE_DIR}/../native-sdl2")
add_executable(roulette src/main.cpp "${native}/src/game.cpp"
    "${native}/src/raster.cpp" "${native}/src/assets.cpp")
target_include_directories(roulette PRIVATE "${native}/src")
target_include_directories(roulette SYSTEM PRIVATE "${native}/vendor/stb")
target_compile_definitions(roulette PRIVATE SDL_MAIN_HANDLED)
target_compile_options(roulette PRIVATE -Wall -Wextra -Wpedantic -ffp-contract=off
    -sUSE_SDL=2 -fexceptions)
target_link_options(roulette PRIVATE -sUSE_SDL=2 -fexceptions -sMODULARIZE=1
    -sEXPORT_ES6=1 -sEXPORT_NAME=createRoulette -sENVIRONMENT=web
    -sALLOW_MEMORY_GROWTH=1 -sFORCE_FILESYSTEM=1
    "-sEXPORTED_RUNTIME_METHODS=['FS','UTF8ToString']")
set_target_properties(roulette PROPERTIES SUFFIX ".js")
