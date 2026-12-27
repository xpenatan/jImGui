plugins { id("java-library") }

tasks.compileJava { options.release.set(17) }

dependencies {
    compileOnly(project(":extensions:ImGuiColorTextEdit:core"))
}
