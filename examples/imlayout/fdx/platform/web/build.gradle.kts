plugins {
    id("java")
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
}

val mainClassName = "imgui.example.imlayout.Build"

dependencies {
    implementation(project(":examples:shared"))
    implementation(project(":examples:imlayout:fdx:core"))

    if(rootProject.extra["examplesUseMavenArtifacts"] as Boolean) {
        implementation(libs.jImGuiImguiWeb)
        runtimeOnly(libs.jImGuiImguiWebWasm)
        implementation(libs.jImGuiImlayoutWeb)
        runtimeOnly(libs.jImGuiImlayoutWebWasm)
    }
    else {
        implementation(project(":imgui:bindings:web"))
        runtimeOnly(project(path = ":imgui:bindings:web", configuration = "wasmRuntimeElements"))
        implementation(project(":extensions:imlayout:bindings:web"))
        runtimeOnly(project(path = ":extensions:imlayout:bindings:web", configuration = "wasmRuntimeElements"))
    }

    implementation(libs.teavmJsoApis)
    implementation(libs.teavmTooling)
    implementation(libs.libFdxBackendWeb)
    implementation(libs.libFdxGlWeb)
}

tasks.register<JavaExec>("imlayout_web_run") {
    group = "example-teavm"
    description = "Build the imlayout WebAssembly example"
    mainClass.set(mainClassName)
    classpath = sourceSets["main"].runtimeClasspath
}
