plugins { id("java-library") }

java {
    sourceCompatibility = JavaVersion.VERSION_25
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
            artifactId = "imgui-ffm"
            from(components["java"])
        }
    }
}

// jParser emits over 3,300 downcalls in one class initializer.
// Compile a copy with small lazy holders to stay below the JVM's 64 KiB method limit.
val generatedNatives = file("src/main/java/imgui/natives/ImguiNatives.java")
val splitHandles = tasks.register("splitFfmHandles") {
    dependsOn(":imgui:builder:api_generate_sources")
    inputs.file(generatedNatives)
    val output = layout.buildDirectory.dir("generated/ffm")
    outputs.dir(output)
    doLast {
        val handles = Regex("""(?m)^    private static final MethodHandle (call(\d+)) = (bind\(.*\));$""")
        val groups = linkedMapOf<Int, StringBuilder>()
        val methods = handles.replace(generatedNatives.readText().replace("\r\n", "\n")) { field ->
            val (name, number, binding) = field.destructured
            groups.getOrPut(number.toInt() / 128) { StringBuilder() }
                .appendLine("        static final MethodHandle $name = $binding;")
            ""
        }
        val source = Regex("""\bcall(\d+)\.invokeExact""").replace(methods) {
            "Handles${it.groupValues[1].toInt() / 128}.${it.value}"
        }
        val file = output.get().file("imgui/natives/ImguiNatives.java").asFile
        file.parentFile.mkdirs()
        file.writeText(buildString {
            appendLine(source.substringBeforeLast('}'))
            groups.forEach { (id, fields) ->
                appendLine("    private static final class Handles$id {")
                append(fields)
                appendLine("    }")
            }
            appendLine("}")
        })
    }
}
sourceSets.main {
    java.exclude { it.file == generatedNatives }
    java.srcDir(splitHandles)
}

dependencies { testImplementation(libs.junit) }
sourceSets.test { java.srcDir("../jni/src/test/java") }

tasks.test {
    classpath += files(tasks.matching { it.name == "ffm_desktop_jar" })
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}
