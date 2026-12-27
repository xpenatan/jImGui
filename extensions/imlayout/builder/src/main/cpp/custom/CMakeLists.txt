set(src "${JIMGUI_ROOT}/extensions/imlayout/builder/src/main/cpp/source")
add_library(imlayout_impl OBJECT
    ImLayoutCustom.cpp
    "${src}/imgui_ext.cpp"
    "${src}/imgui_layout.cpp"
)
target_include_directories(imlayout_impl PUBLIC "${CMAKE_CURRENT_SOURCE_DIR}" "${src}"
    "${JIMGUI_ROOT}/imgui/download/build/imgui-source"
    "${JIMGUI_ROOT}/imgui/builder/src/main/cpp/custom")
target_compile_definitions(imlayout_impl PUBLIC IMGUI_USER_CONFIG="ImGuiCustomConfig.h")
if(MSVC)
    target_compile_options(imlayout_impl PUBLIC /bigobj /utf-8)
elseif(EMSCRIPTEN)
    target_compile_options(imlayout_impl PUBLIC -fexceptions)
    file(WRITE "${CMAKE_CURRENT_BINARY_DIR}/exports.json" "${JP_WEB_EXPORTS}")
    target_link_options(imlayout_impl INTERFACE "-sEXPORTED_FUNCTIONS=@${CMAKE_CURRENT_BINARY_DIR}/exports.json")
endif()
