plugins {
    id("java-library")
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
    targetCompatibility = sourceCompatibility
    withSourcesJar()
    withJavadocJar()
}

dependencies {
    compileOnly(project(":imgui:core"))
    api(libs.bundles.libFdxCoreArtifacts)
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "fdx"
            from(components["java"])
        }
    }
}
