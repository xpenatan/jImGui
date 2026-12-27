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

val wasmJar = tasks.register<Jar>("wasmJar") {
    dependsOn(":extensions:imlayout:builder:api_generate_sources")
    from("../../builder/build/generated/jparser/web/resources") { include("META-INF/gdx-teavm.properties") }
    mustRunAfter(":extensions:imlayout:builder:web_release_compile_wasm")
    archiveBaseName.set("imlayout-web_wasm")
    val binaries = layout.buildDirectory.dir("emscripten/web_wasm/lib")
    inputs.file(binaries.map { it.file("imlayout.wasm") })
    from(binaries) {
        include("imlayout.wasm")
    }
}
val wasmRuntimeElements = configurations.consumable("wasmRuntimeElements")
artifacts { add(wasmRuntimeElements.name, wasmJar) }

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "imlayout-web"
            from(components["java"])
        }
        create<MavenPublication>("mavenWasm") {
            artifactId = "imlayout-web_wasm"
            artifact(wasmJar)
        }
    }
}
