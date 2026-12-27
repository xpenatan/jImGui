set(src "${JIMGUI_ROOT}/extensions/imgui-node-editor/download/build/imgui-node-editor")
add_library(nodeeditor_impl OBJECT
    NodeEditorCustom.cpp
    "${src}/imgui_canvas.cpp"
    "${src}/imgui_node_editor.cpp"
    "${src}/imgui_node_editor_api.cpp"
    "${src}/crude_json.cpp"
)
target_include_directories(nodeeditor_impl PUBLIC "${CMAKE_CURRENT_SOURCE_DIR}" "${src}"
    "${JIMGUI_ROOT}/imgui/download/build/imgui-source"
    "${JIMGUI_ROOT}/imgui/builder/src/main/cpp/custom")
target_compile_definitions(nodeeditor_impl PUBLIC IMGUI_USER_CONFIG="ImGuiCustomConfig.h")
if(NOT MSVC)
    set_source_files_properties("${src}/crude_json.cpp" PROPERTIES COMPILE_OPTIONS "-include;exception")
endif()
if(MSVC)
    target_compile_options(nodeeditor_impl PUBLIC /bigobj /utf-8)
elseif(EMSCRIPTEN)
    target_compile_options(nodeeditor_impl PUBLIC -fexceptions)
    file(WRITE "${CMAKE_CURRENT_BINARY_DIR}/exports.json" "${JP_WEB_EXPORTS}")
    target_link_options(nodeeditor_impl INTERFACE "-sEXPORTED_FUNCTIONS=@${CMAKE_CURRENT_BINARY_DIR}/exports.json")
endif()
