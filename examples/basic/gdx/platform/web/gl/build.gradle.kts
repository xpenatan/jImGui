plugins {
    id("java")
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
}

dependencies {
    implementation(project(":examples:basic:core"))
    implementation(project(":examples:basic:gdx:core"))

    if(rootProject.extra["examplesUseMavenArtifacts"] as Boolean) {
        implementation(libs.jImGuiGdxGl)
        implementation(libs.jImGuiImguiWeb)
        runtimeOnly(libs.jImGuiImguiWebWasm)
    }
    else {
        implementation(project(":backends:gdx:gl"))
        implementation(project(":imgui:bindings:web"))
        runtimeOnly(project(path = ":imgui:bindings:web", configuration = "wasmRuntimeElements"))
    }

    implementation(libs.gdxTeaVMBackendWeb)
}

tasks.register<JavaExec>("imgui_basic_wasm_gdx_web_gl_run") {
    group = "example-teavm"
    description = "Build the libGDX WebGL WASM basic example"
    mainClass.set("imgui.example.basic.gdx.web.Build")
    classpath = sourceSets["main"].runtimeClasspath
}
