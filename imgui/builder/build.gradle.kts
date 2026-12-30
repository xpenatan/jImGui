import com.github.xpenatan.jparser.gradle.NativeProjectTask

plugins {
    alias(libs.plugins.jParserPlugin)
}

version = project(":imgui:core").version

jParser {
    shared {
        libName.set("imgui")
        idlRenaming { it }
        packageName.set("imgui")
        facadeName.set("ImGuiApi")
        mavenGroup.set(libs.versions.jImGuiGroup)
        apiArtifact.set("imgui-core")
        idlFile.set(file("src/main/cpp/imgui.idl"))
        nativeHeader.set("ImGuiBindings.h")
        cppSourcePath("src/main/cpp/custom")
        baseSourceDir.set(file("../base/src/bindings/java"))
        webMain.set(true)
        cmake("-DCMAKE_BUILD_TYPE=Release", "-DCMAKE_POSITION_INDEPENDENT_CODE=ON")
        cmake("-DJIMGUI_ROOT=${rootDir.invariantSeparatorsPath}")
        android {
            architectures("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
            androidNdkToolchain()
            cmake("-G", "Ninja", "-DANDROID_ABI=@ARCH@", "-DANDROID_PLATFORM=android-29")
        }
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
        android {}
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
        linkerFlags("-sMODULARIZE=1", "-sEXPORT_NAME=jp_imgui", "-sMAIN_MODULE=1")
        linkerFlags("-sALLOW_MEMORY_GROWTH=1", "-sALLOW_TABLE_GROWTH=1")
        linkerFlags("-sEXPORTED_RUNTIME_METHODS=HEAP8,UTF8ToString,addFunction,removeFunction,loadDynamicLibrary")
    }
}

tasks.withType<NativeProjectTask>().configureEach {
    dependsOn(":imgui:download:imgui_download_source")
}
