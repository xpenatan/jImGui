plugins {
    alias(libs.plugins.jParserPlugin)
}

version = project(":extensions:imgui-node-editor:core").version

jParser {
    shared {
        libName.set("nodeeditor")
        idlRenaming { it }
        packageName.set("imgui.extension.nodeeditor")
        facadeName.set("NodeEditorApi")
        mavenGroup.set(libs.versions.jImGuiGroup)
        apiArtifact.set("nodeeditor-core")
        idlFile.set(file("src/main/cpp/nodeeditor.idl"))
        nativeHeader.set("NodeEditorCustom.h")
        cppSourcePath("src/main/cpp/custom")
        baseSourceDir.set(file("../base/src/bindings/java"))
        nativeDependency("imgui", "com.github.xpenatan.jImGui:imgui-core:$version", "1", "any")
        webHost.set("imgui")
        importType("imgui", "ImVec2", "imgui.ImVec2")
        importType("imgui", "ImVec4", "imgui.ImVec4")
        importType("imgui", "ImDrawList", "imgui.ImDrawList")
        cmake("-DCMAKE_BUILD_TYPE=Release", "-DCMAKE_POSITION_INDEPENDENT_CODE=ON")
        cmake("-DJIMGUI_ROOT=${rootDir.invariantSeparatorsPath}")
        linux { cmake("-DCMAKE_INSTALL_RPATH=\$ORIGIN") }
        macos { cmake("-DCMAKE_INSTALL_RPATH=@loader_path") }
        web {
            emscriptenToolchain()
            cmake("-G", "Ninja")
        }
    }

    jni("release") {
        primaryArtifact()
        cmake("-DBUILD_SHARED_LIBS=ON")
        windows {}
        linux {}
        macos {}
    }

    ffm("release") {
        primaryArtifact()
        cmake("-DBUILD_SHARED_LIBS=ON")
        windows {}
        linux {}
        macos {}
    }

    web("release") {
        primaryArtifact()
        cppFlags("-fexceptions")
        linkerFlags("-fexceptions", "--no-entry")
        linkerFlags("-sSIDE_MODULE=2")
    }
}
