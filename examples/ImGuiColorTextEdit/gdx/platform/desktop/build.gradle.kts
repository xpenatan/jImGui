plugins { application }

dependencies {
    implementation(project(":examples:basic:gdx:core"))
    implementation(project(":examples:ImGuiColorTextEdit:core"))
    implementation(project(":backends:gdx:gl-lwjgl3"))
    implementation(project(":imgui:bindings:jni"))
    implementation(project(":extensions:ImGuiColorTextEdit:bindings:jni"))
    implementation(libs.gdxBackendLwjgl3)
    runtimeOnly(variantOf(libs.gdxPlatform) { classifier("natives-desktop") })
}

application {
    mainClass.set("imgui.example.textedit.gdx.TextEditLauncher")
    if (System.getProperty("os.name").startsWith("Mac")) applicationDefaultJvmArgs = listOf("-XstartOnFirstThread")
}
tasks.run { workingDir = rootProject.file("examples/assets") }
