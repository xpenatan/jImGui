plugins { application }

dependencies {
    implementation(project(":examples:basic:gdx:core"))
    implementation(project(":examples:imlayout:core"))
    implementation(project(":backends:gdx:gl-lwjgl3"))
    implementation(project(":imgui:bindings:jni"))
    implementation(project(":extensions:imlayout:bindings:jni"))
    implementation(libs.gdxBackendLwjgl3)
    runtimeOnly(variantOf(libs.gdxPlatform) { classifier("natives-desktop") })
}

application {
    mainClass.set("imgui.example.imlayout.gdx.ImLayoutLauncher")
    if (System.getProperty("os.name").startsWith("Mac")) applicationDefaultJvmArgs = listOf("-XstartOnFirstThread")
}
tasks.run { workingDir = rootProject.file("examples/assets") }
