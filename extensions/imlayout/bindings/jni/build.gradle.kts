plugins { id("java-library") }

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = sourceCompatibility
    withSourcesJar()
    withJavadocJar()
}

sourceSets.main { java.srcDir("../../base/src/main/java") }

tasks.named("sourcesJar") { dependsOn(":extensions:imlayout:builder:api_generate_sources") }
tasks.named("javadoc") { dependsOn(":extensions:imlayout:builder:api_generate_sources") }

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "imlayout-jni"
            from(components["java"])
        }
    }
}
