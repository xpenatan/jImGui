plugins { id("java-library") }

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = sourceCompatibility
    withSourcesJar()
    withJavadocJar()
}

sourceSets.main { java.srcDir("../../base/src/main/java") }

tasks.named("sourcesJar") { dependsOn(":extensions:imgui-node-editor:builder:api_generate_sources") }
tasks.named("javadoc") { dependsOn(":extensions:imgui-node-editor:builder:api_generate_sources") }

val wasmJar = tasks.register<Jar>("wasmJar") {
    dependsOn(":extensions:imgui-node-editor:builder:api_generate_sources")
    from("../../builder/build/generated/jparser/web/resources") { include("META-INF/gdx-teavm.properties") }
    mustRunAfter(":extensions:imgui-node-editor:builder:web_release_compile_wasm")
    archiveBaseName.set("nodeeditor-web_wasm")
    val binaries = layout.buildDirectory.dir("emscripten/web_wasm/lib")
    inputs.file(binaries.map { it.file("nodeeditor.wasm") })
    from(binaries) {
        include("nodeeditor.wasm")
    }
}
val wasmRuntimeElements = configurations.consumable("wasmRuntimeElements")
artifacts { add(wasmRuntimeElements.name, wasmJar) }

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "nodeeditor-web"
            from(components["java"])
        }
        create<MavenPublication>("mavenWasm") {
            artifactId = "nodeeditor-web_wasm"
            artifact(wasmJar)
        }
    }
}
