import org.gradle.api.component.AdhocComponentWithVariants
import java.util.Properties

plugins {
    id("java")
    alias(libs.plugins.easyPublishing)
}

val examplesUseMavenArtifacts = Properties()
    .apply { rootProject.file("local.properties").takeIf { it.isFile }?.inputStream()?.use(::load) }
    .getProperty("examplesUseMavenArtifacts", libs.versions.examplesUseMavenArtifacts.get())
    .toBooleanStrict()
extra["examplesUseMavenArtifacts"] = examplesUseMavenArtifacts

allprojects  {
    repositories {
        mavenLocal()
        google()
        mavenCentral()
        maven { url = uri("https://central.sonatype.com/repository/maven-snapshots/") }
        maven { url = uri("https://jitpack.io") }

        maven {
            url = uri("http://teavm.org/maven/repository/")
            isAllowInsecureProtocol = true
        }
    }

    configurations.configureEach {
        // Check for updates every sync
        resolutionStrategy.cacheChangingModulesFor(0, "seconds")
        resolutionStrategy.dependencySubstitution {
            // Resolve the extensions' jParser SDK dependencies from this checkout.
            if (examplesUseMavenArtifacts && project.path.startsWith(":examples:")) return@dependencySubstitution
            val group = "com.github.xpenatan.jImGui"
            substitute(module("$group:imgui-core")).using(project(":imgui:core"))
            substitute(module("$group:imgui-jni")).using(project(":imgui:bindings:jni"))
            substitute(module("$group:imgui-ffm")).using(project(":imgui:bindings:ffm"))
            substitute(module("$group:imgui-web")).using(project(":imgui:bindings:web"))
            fun useSdk(artifact: String) {
                val coordinate = "$group:imgui-$artifact"
                substitute(module(coordinate)).using(variant(project(":imgui:builder")) {
                    capabilities { requireCapability(coordinate) }
                })
            }
            useSdk("headers")
            useSdk("native-windows-x86_64-jni-shared")
            useSdk("native-windows-x86_64-ffm-shared")
            useSdk("native-linux-x86_64-jni-shared")
            useSdk("native-linux-x86_64-ffm-shared")
            useSdk("native-macos-x86_64-jni-shared")
            useSdk("native-macos-x86_64-ffm-shared")
            useSdk("native-macos-aarch64-jni-shared")
            useSdk("native-macos-aarch64-ffm-shared")
        }
    }
}

val checkoutSnapshot = providers.exec {
    workingDir(rootDir)
    commandLine("git", "rev-parse", "HEAD")
}.standardOutput.asText.map { "${it.trim().take(7)}-SNAPSHOT" }

easyPublishing {
    modules(
        ":backends:fdx",
        ":backends:gdx:shared",
        ":backends:gdx:gl",
        ":imgui:core",
        ":imgui:bindings:jni",
        ":imgui:bindings:ffm",
        ":imgui:bindings:web",
        ":extensions:imlayout:core",
        ":extensions:imlayout:bindings:jni",
        ":extensions:imlayout:bindings:ffm",
        ":extensions:imlayout:bindings:web",
        ":extensions:ImGuiColorTextEdit:core",
        ":extensions:ImGuiColorTextEdit:bindings:jni",
        ":extensions:ImGuiColorTextEdit:bindings:ffm",
        ":extensions:ImGuiColorTextEdit:bindings:web",
        ":extensions:imgui-node-editor:core",
        ":extensions:imgui-node-editor:bindings:jni",
        ":extensions:imgui-node-editor:bindings:ffm",
        ":extensions:imgui-node-editor:bindings:web",
        ":imgui:android:jni",
    )

    groupId.set(libs.versions.jImGuiGroup)
    releaseVersion.set(libs.versions.jImGuiRelease)
    snapshotVersion.set(providers.gradleProperty("jImGuiSnapshot").orElse(checkoutSnapshot))

    snapshotRepositoryUrl.set("https://central.sonatype.com/repository/maven-snapshots/")
    releaseRepositoryUrl.set("https://central.sonatype.com")
    username.set(providers.environmentVariable("CENTRAL_PORTAL_USERNAME"))
    password.set(providers.environmentVariable("CENTRAL_PORTAL_PASSWORD"))
    signingKey.set(providers.environmentVariable("SIGNING_KEY"))
    signingPassword.set(providers.environmentVariable("SIGNING_PASSWORD"))

    pomName.set(libs.versions.jImGuiName)
    pomDescription.set("ImGui Java Bindings")
    projectUrl.set("https://github.com/xpenatan/jImGui")

    developerId.set("Xpe")
    developerName.set("Natan")

    scmUrl.set("https://github.com/xpenatan/jImGui")
    scmConnection.set("scm:git:https://github.com/xpenatan/jImGui.git")
    scmDeveloperConnection.set("scm:git:ssh://git@github.com/xpenatan/jImGui.git")
}

tasks.register("download_all_sources") {
    group = "imgui"
    description = "Download all sources"

    val source1 = ":imgui:download:imgui_download_source"
    val source2 = ":extensions:ImGuiColorTextEdit:download:download_source"
    val source3 = ":extensions:imgui-node-editor:download:download_source"

    val list = listOf(source1, source2, source3)
    dependsOn(list)

    tasks.findByPath(source2)!!.mustRunAfter(source1)
    tasks.findByPath(source3)!!.mustRunAfter(source2)
}

// The jParser installations include the platform manifest and native provider.
// Preserve their paths so the aggregate desktop jar can carry both Mac architectures.
fun desktopPublications(module: String, library: String, bridge: String) {
    val installed = project("$module:builder").layout.buildDirectory.dir("jParser/$bridge-shared")
    val binding = project("$module:bindings:$bridge")
    // Local runtimeElements also contains a machine-specific jar. Publish the
    // portable jParser variant, with each native library under its own coordinate.
    gradle.projectsEvaluated {
        val component = binding.components.getByName("java") as AdhocComponentWithVariants
        component.withVariantsFromConfiguration(binding.configurations.getByName("runtimeElements")) { skip() }
        component.addVariantsFromConfiguration(binding.configurations.getByName("${bridge}RuntimeElements")) {
            mapToMavenScope("runtime")
        }
    }
    binding.pluginManager.withPlugin("maven-publish") {
        val publications = binding.extensions.getByType<PublishingExtension>().publications
        fun nativeJar(suffix: String, platform: String) {
            val coordinate = "$library-${bridge}_$suffix"
            val resource = "META-INF/jparser/native/$platform".trimEnd('/')
            val jar = binding.tasks.register<Jar>("nativeJar_$suffix") {
                archiveBaseName.set(coordinate)
                from(installed) { include("$resource/**") }
                doFirst {
                    check(installed.get().dir(resource).asFile.isDirectory) {
                        "Missing $library $bridge native resources for $platform"
                    }
                }
            }
            publications.create<MavenPublication>("native_$suffix") {
                artifactId = coordinate
                artifact(jar)
            }
        }
        nativeJar("windows_x64", "windows-x86_64")
        nativeJar("linux_x64", "linux-x86_64")
        nativeJar("mac_x64", "macos-x86_64")
        nativeJar("mac_arm64", "macos-aarch64")
        nativeJar("desktop", "")
    }
}

desktopPublications(":imgui", "imgui", "jni")
desktopPublications(":imgui", "imgui", "ffm")
desktopPublications(":extensions:imlayout", "imlayout", "jni")
desktopPublications(":extensions:imlayout", "imlayout", "ffm")
desktopPublications(":extensions:ImGuiColorTextEdit", "textedit", "jni")
desktopPublications(":extensions:ImGuiColorTextEdit", "textedit", "ffm")
desktopPublications(":extensions:imgui-node-editor", "nodeeditor", "jni")
desktopPublications(":extensions:imgui-node-editor", "nodeeditor", "ffm")

// TeaVM's JSBody parser rejects BigInt literal syntax in generated web bindings.
// Compile a filtered copy and leave the generator's output and checksums intact.
fun webSources(module: String) {
    val web = project("$module:bindings:web")
    web.pluginManager.withPlugin("java") {
        val generated = web.file("src/main/java")
        val compatible = web.tasks.register<Sync>("prepareTeaVMNatives") {
            dependsOn("$module:builder:api_generate_sources")
            from(generated) {
                include("**/natives/*Natives.java")
                filter { line: String -> line.replace(" 0n", " BigInt(0)") }
            }
            into(web.layout.buildDirectory.dir("generated/teavm"))
        }
        web.extensions.getByType<SourceSetContainer>().named("main") {
            java.exclude { it.file.startsWith(generated) && it.name.endsWith("Natives.java") }
            java.srcDir(compatible)
        }
    }
}

webSources(":imgui")
webSources(":extensions:imlayout")
webSources(":extensions:ImGuiColorTextEdit")
webSources(":extensions:imgui-node-editor")
