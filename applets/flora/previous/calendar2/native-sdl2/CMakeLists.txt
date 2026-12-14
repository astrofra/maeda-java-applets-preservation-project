cmake_minimum_required(VERSION 3.20)

project(maeda_cal2_native LANGUAGES C)

set(CMAKE_C_STANDARD 17)
set(CMAKE_C_STANDARD_REQUIRED ON)
set(CMAKE_C_EXTENSIONS OFF)

enable_testing()

include(FetchContent)

find_package(SDL2 CONFIG QUIET)

if(NOT TARGET SDL2::SDL2)
    find_path(SDL2_INCLUDE_DIR
        NAMES SDL.h
        HINTS
            ENV SDL2_ROOT
            /opt/homebrew/include
            /usr/local/include
        PATH_SUFFIXES
            include
            include/SDL2
            SDL2
    )

    find_library(SDL2_LIBRARY
        NAMES SDL2
        HINTS
            ENV SDL2_ROOT
            /opt/homebrew/lib
            /usr/local/lib
        PATH_SUFFIXES
            lib
    )

    if(SDL2_INCLUDE_DIR AND SDL2_LIBRARY)
        add_library(SDL2::SDL2 UNKNOWN IMPORTED)
        set_target_properties(SDL2::SDL2 PROPERTIES
            IMPORTED_LOCATION "${SDL2_LIBRARY}"
            INTERFACE_INCLUDE_DIRECTORIES "${SDL2_INCLUDE_DIR}"
        )
    endif()
endif()

if(NOT TARGET SDL2::SDL2)
    set(SDL_SHARED ON CACHE BOOL "Build shared SDL2 library" FORCE)
    set(SDL_STATIC OFF CACHE BOOL "Disable static SDL2 library" FORCE)
    set(SDL_TEST OFF CACHE BOOL "Disable SDL2 tests" FORCE)

    FetchContent_Declare(
        SDL2
        URL https://github.com/libsdl-org/SDL/releases/download/release-2.30.11/SDL2-2.30.11.tar.gz
        DOWNLOAD_EXTRACT_TIMESTAMP TRUE
    )
    FetchContent_MakeAvailable(SDL2)
endif()

if(NOT TARGET SDL2::SDL2)
    message(FATAL_ERROR "SDL2 could not be configured. Install SDL2, set SDL2_ROOT, or allow CMake to fetch SDL2.")
endif()

set(NATIVE_SDL2_ASSET_DIR "${CMAKE_CURRENT_BINARY_DIR}/assets")
file(COPY "${CMAKE_CURRENT_SOURCE_DIR}/assets" DESTINATION "${CMAKE_CURRENT_BINARY_DIR}")

add_library(maeda_core STATIC
    src/app.c
    src/assets.c
    src/calendar.c
    src/ctm.c
    src/easing.c
    src/raster.c
)

target_include_directories(maeda_core
    PUBLIC
        "${CMAKE_CURRENT_SOURCE_DIR}/include"
)

target_compile_definitions(maeda_core
    PUBLIC
        NATIVE_SDL2_ASSET_DIR="${NATIVE_SDL2_ASSET_DIR}"
        SDL_MAIN_HANDLED
)

target_link_libraries(maeda_core
    PUBLIC
        SDL2::SDL2
)

if(UNIX AND NOT APPLE)
    target_link_libraries(maeda_core PUBLIC m)
endif()

if(CMAKE_C_COMPILER_ID MATCHES "Clang|GNU")
    target_compile_options(maeda_core PRIVATE -Wall -Wextra -Wpedantic)
elseif(MSVC)
    target_compile_options(maeda_core PRIVATE /W4)
endif()

add_executable(maeda_cal2
    src/main.c
)

target_link_libraries(maeda_cal2 PRIVATE maeda_core)

function(maeda_copy_runtime_dlls target_name)
    if(WIN32)
        add_custom_command(TARGET ${target_name} POST_BUILD
            COMMAND ${CMAKE_COMMAND} -E copy_if_different $<TARGET_RUNTIME_DLLS:${target_name}> $<TARGET_FILE_DIR:${target_name}>
            COMMAND_EXPAND_LISTS
            VERBATIM
        )
    endif()
endfunction()

maeda_copy_runtime_dlls(maeda_cal2)

if(WIN32)
    set(MAEDA_WIN64_DIR "${CMAKE_CURRENT_SOURCE_DIR}/../bin/win64")
    set_target_properties(maeda_cal2 PROPERTIES
        VS_DEBUGGER_WORKING_DIRECTORY "$<TARGET_FILE_DIR:maeda_cal2>"
    )

    add_custom_target(package_win64 ALL
        COMMAND ${CMAKE_COMMAND} -E remove_directory "${MAEDA_WIN64_DIR}"
        COMMAND ${CMAKE_COMMAND} -E make_directory "${MAEDA_WIN64_DIR}"
        COMMAND ${CMAKE_COMMAND} -E copy_if_different "$<TARGET_FILE:maeda_cal2>" "${MAEDA_WIN64_DIR}/"
        COMMAND ${CMAKE_COMMAND} -E copy_directory "${CMAKE_CURRENT_SOURCE_DIR}/assets" "${MAEDA_WIN64_DIR}/assets"
        COMMAND ${CMAKE_COMMAND} -E copy_if_different $<TARGET_RUNTIME_DLLS:maeda_cal2> "${MAEDA_WIN64_DIR}/"
        COMMAND_EXPAND_LISTS
        DEPENDS maeda_cal2
        VERBATIM
    )
endif()

add_executable(test_easing tests/test_easing.c)
target_link_libraries(test_easing PRIVATE maeda_core)
maeda_copy_runtime_dlls(test_easing)
add_test(NAME test_easing COMMAND test_easing)

add_executable(test_assets tests/test_assets.c)
target_link_libraries(test_assets PRIVATE maeda_core)
maeda_copy_runtime_dlls(test_assets)
add_test(NAME test_assets COMMAND test_assets)

add_executable(test_ctm tests/test_ctm.c)
target_link_libraries(test_ctm PRIVATE maeda_core)
maeda_copy_runtime_dlls(test_ctm)
add_test(NAME test_ctm COMMAND test_ctm)
