set(src "${JIMGUI_ROOT}/extensions/ImGuiColorTextEdit/download/build/ImGuiColorTextEdit")
add_library(textedit_impl OBJECT
    TextEditCustom.cpp
    "${src}/TextEditor.cpp"
    "${src}/TextDiff.cpp"
)
target_include_directories(textedit_impl PUBLIC "${CMAKE_CURRENT_SOURCE_DIR}" "${src}"
    "${JIMGUI_ROOT}/imgui/download/build/imgui-source"
    "${JIMGUI_ROOT}/imgui/builder/src/main/cpp/custom")
target_compile_definitions(textedit_impl PUBLIC IMGUI_USER_CONFIG="ImGuiCustomConfig.h")
if(MSVC)
    target_compile_options(textedit_impl PUBLIC /bigobj /utf-8)
    target_compile_options(textedit_impl PUBLIC "/FI${CMAKE_CURRENT_SOURCE_DIR}/TextEditWindowsConfig.h")
elseif(EMSCRIPTEN)
    target_compile_options(textedit_impl PUBLIC -fexceptions)
    file(WRITE "${CMAKE_CURRENT_BINARY_DIR}/exports.json" "${JP_WEB_EXPORTS}")
    target_link_options(textedit_impl INTERFACE "-sEXPORTED_FUNCTIONS=@${CMAKE_CURRENT_BINARY_DIR}/exports.json")
endif()
