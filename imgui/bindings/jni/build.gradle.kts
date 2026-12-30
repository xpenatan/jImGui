plugins { id("java-library") }

val classifiers = layout.buildDirectory.dir("classifiers")

// Use the same filenames on the Android build host and the Maven publish host.
tasks.withType<Jar>().configureEach {
    if (name.startsWith("jni_android_") && name.endsWith("_jar")) {
        destinationDirectory.set(classifiers)
        archiveFileName.set(archiveClassifier.map { "$it.jar" })
    }
}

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

            fun androidNative(abi: String) {
                val name = "android-$abi"
                val binary = classifiers.get().file("$name.jar").asFile
                if (binary.isFile) artifact(binary) { classifier = name }
            }
            androidNative("arm64-v8a")
            androidNative("armeabi-v7a")
            androidNative("x86")
            androidNative("x86_64")
        }
    }
}

dependencies { testImplementation(libs.junit) }

tasks.test {
    classpath += files(tasks.matching { it.name == "jni_desktop_jar" })
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}
