plugins { id("java-library") }

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = sourceCompatibility
    withSourcesJar()
    withJavadocJar()
}

sourceSets.main { java.srcDir("../../base/src/main/java") }

tasks.named("sourcesJar") { dependsOn(":extensions:imgui-node-editor:builder:api_generate_sources") }
tasks.named("javadoc") { dependsOn(":extensions:imgui-node-editor:builder:api_generate_sources") }

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "nodeeditor-ffm"
            from(components["java"])
        }
    }
}
