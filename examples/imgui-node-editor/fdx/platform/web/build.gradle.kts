plugins {
    id("java")
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
}

val mainClassName = "imgui.example.nodeeditor.Build"

dependencies {
    implementation(project(":examples:shared"))
    implementation(project(":examples:imgui-node-editor:fdx:core"))

    if(rootProject.extra["examplesUseMavenArtifacts"] as Boolean) {
        implementation(libs.jImGuiImguiWeb)
        runtimeOnly(libs.jImGuiImguiWebWasm)
        implementation(libs.jImGuiNodeEditorWeb)
        runtimeOnly(libs.jImGuiNodeEditorWebWasm)
    }
    else {
        implementation(project(":imgui:bindings:web"))
        runtimeOnly(project(path = ":imgui:bindings:web", configuration = "wasmRuntimeElements"))
        implementation(project(":extensions:imgui-node-editor:bindings:web"))
        runtimeOnly(project(path = ":extensions:imgui-node-editor:bindings:web", configuration = "wasmRuntimeElements"))
    }

    implementation(libs.teavmJsoApis)
    implementation(libs.teavmTooling)
    implementation(libs.libFdxBackendWeb)
    implementation(libs.libFdxGlWeb)
}

tasks.register<JavaExec>("nodeeditor_web_run") {
    group = "example-teavm"
    description = "Build teavm example"
    mainClass.set(mainClassName)
    classpath = sourceSets["main"].runtimeClasspath
}
