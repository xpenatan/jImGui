pluginManagement {
    repositories {
        maven("https://central.sonatype.com/repository/maven-snapshots/")
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "jImGui"

// Core
include(":imgui:builder")
include(":imgui:download")
include(":imgui:base")
include(":imgui:core")
include(":imgui:bindings:jni")
include(":imgui:bindings:ffm")
include(":imgui:bindings:web")
include(":imgui:android:jni")

// Backend implementations
include(":backends:fdx")
include(":backends:gdx:shared")
include(":backends:gdx:gl")
include(":backends:gdx:gl-lwjgl3")

// Examples
include(":examples:shared")
include(":examples:basic:core")
include(":examples:basic:fdx:core")
include(":examples:basic:fdx:platform:desktop:jni")
include(":examples:basic:fdx:platform:desktop:ffm")
include(":examples:basic:fdx:platform:web")
include(":examples:basic:fdx:platform:android")
include(":examples:basic:gdx:core")
include(":examples:basic:gdx:platform:desktop:gl-jni")
include(":examples:basic:gdx:platform:desktop:gl-ffm")
include(":examples:basic:gdx:platform:web:gl")
include(":examples:basic:gdx:platform:android:gl-jni")
include(":examples:imlayout:core")
include(":examples:imlayout:fdx:core")
include(":examples:imlayout:fdx:platform:desktop")
include(":examples:imlayout:fdx:platform:web")
include(":examples:imlayout:gdx:platform:desktop")
include(":examples:ImGuiColorTextEdit:core")
include(":examples:ImGuiColorTextEdit:fdx:core")
include(":examples:ImGuiColorTextEdit:fdx:platform:desktop")
include(":examples:ImGuiColorTextEdit:fdx:platform:web")
include(":examples:ImGuiColorTextEdit:gdx:platform:desktop")
include(":examples:imgui-node-editor:core")
include(":examples:imgui-node-editor:fdx:core")
include(":examples:imgui-node-editor:fdx:platform:desktop")
include(":examples:imgui-node-editor:fdx:platform:web")
include(":examples:imgui-node-editor:gdx:platform:desktop")

// Extension ImLayout
include(":extensions:imlayout:builder")
include(":extensions:imlayout:base")
include(":extensions:imlayout:core")
include(":extensions:imlayout:bindings:jni")
include(":extensions:imlayout:bindings:ffm")
include(":extensions:imlayout:bindings:web")

// Extension ImGuiColorTextEdit
include(":extensions:ImGuiColorTextEdit:download")
include(":extensions:ImGuiColorTextEdit:builder")
include(":extensions:ImGuiColorTextEdit:base")
include(":extensions:ImGuiColorTextEdit:core")
include(":extensions:ImGuiColorTextEdit:bindings:jni")
include(":extensions:ImGuiColorTextEdit:bindings:ffm")
include(":extensions:ImGuiColorTextEdit:bindings:web")

// Extension imgui-node-editor
include(":extensions:imgui-node-editor:download")
include(":extensions:imgui-node-editor:builder")
include(":extensions:imgui-node-editor:base")
include(":extensions:imgui-node-editor:core")
include(":extensions:imgui-node-editor:bindings:jni")
include(":extensions:imgui-node-editor:bindings:ffm")
include(":extensions:imgui-node-editor:bindings:web")
