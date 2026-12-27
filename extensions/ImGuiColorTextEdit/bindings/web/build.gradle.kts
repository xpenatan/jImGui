plugins { id("java-library") }

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = sourceCompatibility
    withSourcesJar()
    withJavadocJar()
}

sourceSets.main { java.srcDir("../../base/src/main/java") }

tasks.named("sourcesJar") { dependsOn(":extensions:ImGuiColorTextEdit:builder:api_generate_sources") }
tasks.named("javadoc") { dependsOn(":extensions:ImGuiColorTextEdit:builder:api_generate_sources") }

val wasmJar = tasks.register<Jar>("wasmJar") {
    dependsOn(":extensions:ImGuiColorTextEdit:builder:api_generate_sources")
    from("../../builder/build/generated/jparser/web/resources") { include("META-INF/gdx-teavm.properties") }
    mustRunAfter(":extensions:ImGuiColorTextEdit:builder:web_release_compile_wasm")
    archiveBaseName.set("textedit-web_wasm")
    val binaries = layout.buildDirectory.dir("emscripten/web_wasm/lib")
    inputs.file(binaries.map { it.file("textedit.wasm") })
    from(binaries) {
        include("textedit.wasm")
    }
}
val wasmRuntimeElements = configurations.consumable("wasmRuntimeElements")
artifacts { add(wasmRuntimeElements.name, wasmJar) }

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "textedit-web"
            from(components["java"])
        }
        create<MavenPublication>("mavenWasm") {
            artifactId = "textedit-web_wasm"
            artifact(wasmJar)
        }
    }
}
