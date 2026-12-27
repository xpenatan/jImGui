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

val wasmJar = tasks.register<Jar>("wasmJar") {
    dependsOn(":imgui:builder:api_generate_sources")
    from("../../builder/build/generated/jparser/web/resources") { include("META-INF/gdx-teavm.properties") }
    mustRunAfter(":imgui:builder:web_release_compile_wasm")
    archiveBaseName.set("imgui-web_wasm")
    val binaries = layout.buildDirectory.dir("emscripten/web_wasm/lib")
    inputs.file(binaries.map { it.file("imgui.wasm") })
    from(binaries) {
        include("imgui.js", "imgui.wasm")
    }
}
val wasmRuntimeElements = configurations.consumable("wasmRuntimeElements")
artifacts { add(wasmRuntimeElements.name, wasmJar) }

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "imgui-web"
            from(components["java"])
        }
        create<MavenPublication>("mavenWasm") {
            artifactId = "imgui-web_wasm"
            artifact(wasmJar)
        }
    }
}
