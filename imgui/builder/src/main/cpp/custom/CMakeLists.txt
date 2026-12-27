set(src "${JIMGUI_ROOT}/imgui/download/build/imgui-source")
add_library(imgui_impl OBJECT
    ImGuiCustom.cpp
    "${src}/imgui.cpp"
    "${src}/imgui_demo.cpp"
    "${src}/imgui_draw.cpp"
    "${src}/imgui_tables.cpp"
    "${src}/imgui_widgets.cpp"
)
target_include_directories(imgui_impl PUBLIC "${CMAKE_CURRENT_SOURCE_DIR}" "${src}")
target_compile_definitions(imgui_impl PUBLIC IMGUI_USER_CONFIG="ImGuiCustomConfig.h" IMGUI_EXPORTS)
if(MSVC)
    target_compile_options(imgui_impl PUBLIC /bigobj /utf-8)
elseif(EMSCRIPTEN)
    target_compile_options(imgui_impl PUBLIC -fexceptions)
    file(WRITE "${CMAKE_CURRENT_BINARY_DIR}/exports.json" "${JP_WEB_EXPORTS}")
    target_link_options(imgui_impl INTERFACE "-sEXPORTED_FUNCTIONS=@${CMAKE_CURRENT_BINARY_DIR}/exports.json")
endif()
