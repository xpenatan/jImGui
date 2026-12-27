plugins { id("java-library") }

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = sourceCompatibility
    withSourcesJar()
    withJavadocJar()
}

sourceSets.main { java.srcDir("../../base/src/main/java") }

tasks.named("sourcesJar") { dependsOn(":imgui:builder:api_generate_sources") }
tasks.named("javadoc") { dependsOn(":imgui:builder:api_generate_sources") }

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "imgui-jni"
            from(components["java"])
        }
    }
}

dependencies { testImplementation(libs.junit) }

tasks.test {
    classpath += files(tasks.matching { it.name == "jni_desktop_jar" })
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}
