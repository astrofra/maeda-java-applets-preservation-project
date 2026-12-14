cmake_minimum_required(VERSION 3.21)
project(maeda_sdl_restorations LANGUAGES CXX)
set(CMAKE_CXX_STANDARD 11)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)
set(CMAKE_EXPORT_COMPILE_COMMANDS ON)

set(applets "${CMAKE_CURRENT_LIST_DIR}/../../applets")
add_library(awt STATIC awt.cpp)
target_include_directories(awt PUBLIC "${CMAKE_CURRENT_LIST_DIR}")
target_include_directories(awt SYSTEM PRIVATE "${applets}/flora/native-sdl2/vendor/stb")
target_compile_definitions(awt PUBLIC SDL_MAIN_HANDLED)
target_compile_options(awt PUBLIC -ffp-contract=off)
if(EMSCRIPTEN)
    target_compile_options(awt PUBLIC -sUSE_SDL=2 -sUSE_FREETYPE=1 -fexceptions)
    target_link_options(awt PUBLIC -sUSE_SDL=2 -sUSE_FREETYPE=1 -fexceptions
        -sMODULARIZE=1 -sEXPORT_ES6=1 -sENVIRONMENT=web -sALLOW_MEMORY_GROWTH=1
        -sFORCE_FILESYSTEM=1 "-sEXPORTED_RUNTIME_METHODS=['FS']")
else()
    find_package(SDL2 CONFIG REQUIRED)
    find_package(Freetype REQUIRED)
    target_link_libraries(awt PUBLIC SDL2::SDL2 Freetype::Freetype)
endif()

foreach(artwork IN ITEMS line jeans do-re-mi-chi orbit umiaki sony3 symmetry imda snow number-racer moriwater moritree morigolf cyberasagao cyberorchid cyberpoinsettia cyberpoinsettia-pickup)
    add_executable(${artwork} host.cpp "${applets}/${artwork}/native-sdl2/src/artwork.cpp")
    target_link_libraries(${artwork} PRIVATE awt)
    if(EMSCRIPTEN)
        set_target_properties(${artwork} PROPERTIES SUFFIX ".js")
    else()
        set_target_properties(${artwork} PROPERTIES RUNTIME_OUTPUT_DIRECTORY "${CMAKE_BINARY_DIR}/${artwork}")
    endif()
endforeach()

if(NOT EMSCRIPTEN)
    foreach(artwork IN ITEMS line orbit umiaki moriwater cyberasagao cyberorchid)
        add_custom_command(TARGET ${artwork} POST_BUILD
            COMMAND "${CMAKE_COMMAND}" -E copy_directory "${applets}/${artwork}/archive/assets" "$<TARGET_FILE_DIR:${artwork}>/assets"
            COMMAND "${CMAKE_COMMAND}" -E copy_if_different "${CMAKE_CURRENT_LIST_DIR}/Arimo.ttf" "$<TARGET_FILE_DIR:${artwork}>/assets/Arimo.ttf")
    endforeach()
endif()

if(NOT EMSCRIPTEN)
    foreach(artwork IN ITEMS cyberpoinsettia cyberpoinsettia-pickup)
        add_custom_command(TARGET ${artwork} POST_BUILD
            COMMAND "${CMAKE_COMMAND}" -E copy_directory "${applets}/cyberpoinsettia/archive/assets" "$<TARGET_FILE_DIR:${artwork}>/assets"
            COMMAND "${CMAKE_COMMAND}" -E copy_if_different "${CMAKE_CURRENT_LIST_DIR}/Arimo.ttf" "$<TARGET_FILE_DIR:${artwork}>/assets/Arimo.ttf")
    endforeach()
endif()

target_sources(do-re-mi-chi PRIVATE "${applets}/do-re-mi-chi/native-sdl2/src/audio.cpp")
if(NOT EMSCRIPTEN)
    add_custom_command(TARGET do-re-mi-chi POST_BUILD
        COMMAND "${CMAKE_COMMAND}" -E copy_directory "${applets}/do-re-mi-chi/archive/assets/aunotes4" "$<TARGET_FILE_DIR:do-re-mi-chi>/assets/aunotes4"
        COMMAND "${CMAKE_COMMAND}" -E copy_directory "${applets}/do-re-mi-chi/reconstruction/audio" "$<TARGET_FILE_DIR:do-re-mi-chi>/assets/reconstructed"
        COMMAND "${CMAKE_COMMAND}" -E copy_if_different "${CMAKE_CURRENT_LIST_DIR}/Arimo.ttf" "$<TARGET_FILE_DIR:do-re-mi-chi>/assets/Arimo.ttf")
endif()

if(NOT EMSCRIPTEN)
    foreach(artwork IN ITEMS sony3 imda number-racer)
        add_custom_command(TARGET ${artwork} POST_BUILD
            COMMAND "${CMAKE_COMMAND}" -E make_directory "$<TARGET_FILE_DIR:${artwork}>/assets"
            COMMAND "${CMAKE_COMMAND}" -E copy_if_different "${CMAKE_CURRENT_LIST_DIR}/Arimo.ttf" "$<TARGET_FILE_DIR:${artwork}>/assets/Arimo.ttf")
    endforeach()
endif()

if(NOT EMSCRIPTEN)
    add_custom_command(TARGET symmetry POST_BUILD
        COMMAND "${CMAKE_COMMAND}" -E copy_directory "${applets}/symmetry/archive/assets" "$<TARGET_FILE_DIR:symmetry>/assets")
    foreach(artwork IN ITEMS moritree morigolf)
        add_custom_command(TARGET ${artwork} POST_BUILD
            COMMAND "${CMAKE_COMMAND}" -E copy_directory "${applets}/${artwork}/archive/assets" "$<TARGET_FILE_DIR:${artwork}>/assets")
    endforeach()
endif()

if(NOT EMSCRIPTEN)
    add_custom_command(TARGET snow POST_BUILD
        COMMAND "${CMAKE_COMMAND}" -E copy_directory "${applets}/snow/archive/assets" "$<TARGET_FILE_DIR:snow>/assets"
        COMMAND "${CMAKE_COMMAND}" -E copy_directory "${applets}/snow/reconstruction/assets" "$<TARGET_FILE_DIR:snow>/assets"
        COMMAND "${CMAKE_COMMAND}" -E copy_if_different "${CMAKE_CURRENT_LIST_DIR}/Arimo.ttf" "$<TARGET_FILE_DIR:snow>/assets/Arimo.ttf")
endif()
