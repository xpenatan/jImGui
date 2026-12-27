plugins {
    id("java-library")
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
}

val useMaven = rootProject.extra["examplesUseMavenArtifacts"] as Boolean
val imguiCore = if (useMaven) libs.jImGuiImguiCore.get() else project(":imgui:core")
val fdxBackend = if (useMaven) libs.jImGuiFdx.get() else project(":backends:fdx")

dependencies {
    api(project(":examples:shared"))
    api(project(":examples:basic:core"))
    compileOnlyApi(imguiCore)
    api(fdxBackend)
}
