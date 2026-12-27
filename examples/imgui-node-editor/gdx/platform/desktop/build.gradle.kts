plugins { application }

dependencies {
    implementation(project(":examples:basic:gdx:core"))
    implementation(project(":examples:imgui-node-editor:core"))
    implementation(project(":backends:gdx:gl-lwjgl3"))
    implementation(project(":imgui:bindings:jni"))
    implementation(project(":extensions:imgui-node-editor:bindings:jni"))
    implementation(libs.gdxBackendLwjgl3)
    runtimeOnly(variantOf(libs.gdxPlatform) { classifier("natives-desktop") })
}

application {
    mainClass.set("imgui.example.nodeeditor.gdx.NodeEditorLauncher")
    if (System.getProperty("os.name").startsWith("Mac")) applicationDefaultJvmArgs = listOf("-XstartOnFirstThread")
}
tasks.run { workingDir = rootProject.file("examples/assets") }
