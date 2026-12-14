cmake_minimum_required(VERSION 3.21)
project(hanabi_wasm LANGUAGES CXX)
if(NOT EMSCRIPTEN)
    message(FATAL_ERROR "Use ../build-wasm.sh or configure with emcmake")
endif()
set(CMAKE_CXX_STANDARD 11)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)
set(CMAKE_EXPORT_COMPILE_COMMANDS ON)
set(hanabi_native "${CMAKE_CURRENT_SOURCE_DIR}/../native-sdl2")
add_executable(hanabi src/main.cpp "${hanabi_native}/src/model.cpp"
    "${hanabi_native}/src/firework.cpp" "${hanabi_native}/src/raster.cpp" "${hanabi_native}/src/assets.cpp")
target_include_directories(hanabi PRIVATE "${hanabi_native}/src")
target_include_directories(hanabi SYSTEM PRIVATE "${hanabi_native}/vendor/stb")
target_compile_definitions(hanabi PRIVATE SDL_MAIN_HANDLED)
target_compile_options(hanabi PRIVATE -Wall -Wextra -Wpedantic -ffp-contract=off -sUSE_SDL=2 -fexceptions)
target_link_options(hanabi PRIVATE -sUSE_SDL=2 -fexceptions -sMODULARIZE=1
    -sEXPORT_ES6=1 -sEXPORT_NAME=createHanabi -sENVIRONMENT=web
    -sALLOW_MEMORY_GROWTH=1 -sFORCE_FILESYSTEM=1
    "-sEXPORTED_RUNTIME_METHODS=['FS','UTF8ToString','ccall']")
set_target_properties(hanabi PROPERTIES SUFFIX ".js")
