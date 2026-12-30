plugins {
    alias(libs.plugins.androidApplication)
}

val gdxNativeClassifiers = linkedMapOf(
    "armeabi-v7a" to "natives-armeabi-v7a",
    "arm64-v8a" to "natives-arm64-v8a",
    "x86" to "natives-x86",
    "x86_64" to "natives-x86_64"
)
val gdxNativeConfigurations = gdxNativeClassifiers.keys.associateWith { abi ->
    configurations.create("gdxNatives${abi.replace("-", "").replace("_", "")}") {
        isCanBeConsumed = false
        isCanBeResolved = true
    }
}
val stagedGdxJniLibsDir = layout.buildDirectory.dir("generated/gdxJniLibs")
val examplesUseMavenArtifacts = rootProject.extra["examplesUseMavenArtifacts"] as Boolean

val stageGdxJniLibs by tasks.registering(Copy::class) {
    gdxNativeConfigurations.forEach { (abi, configuration) ->
        from(configuration.incoming.artifactView { }.files.elements.map { files ->
            files.map { zipTree(it.asFile) }
        }) {
            include("*.so")
            into(abi)
        }
    }
    into(stagedGdxJniLibsDir)
    doFirst {
        delete(stagedGdxJniLibsDir)
    }
}

android {
    namespace = "imgui.example.basic.gdx.gl.android"
    compileSdk = libs.versions.androidCompileSdk.get().toInt()

    defaultConfig {
        applicationId = "imgui.example.basic.gdx.gl"
        minSdk = libs.versions.androidMinSdk.get().toInt()
        targetSdk = libs.versions.androidTargetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }

    sourceSets {
        named("main") {
            assets.directories.add(project.file("../../../../../assets").absolutePath)
            jniLibs.directories.add(stagedGdxJniLibsDir.get().asFile.absolutePath)
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.javaModern.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.javaModern.get())
    }
}

if (examplesUseMavenArtifacts) {
    dependencies {
        implementation(libs.jImGuiGdxGl)
        implementation(libs.jImGuiImguiJni)
        runtimeOnly(variantOf(libs.jImGuiImguiJni) { classifier("android-arm64-v8a") })
        runtimeOnly(variantOf(libs.jImGuiImguiJni) { classifier("android-armeabi-v7a") })
        runtimeOnly(variantOf(libs.jImGuiImguiJni) { classifier("android-x86") })
        runtimeOnly(variantOf(libs.jImGuiImguiJni) { classifier("android-x86_64") })
    }
} else {
    val classifiers = project(":imgui:bindings:jni").layout.buildDirectory.dir("classifiers")
    val androidAbi = providers.gradleProperty("androidAbi").getOrElse("*")
    val imguiNatives = fileTree(classifiers) {
        include("android-$androidAbi.jar")
    }.builtBy(":imgui:builder:jni_android_release")
    dependencies {
        implementation(project(":backends:gdx:gl"))
        implementation(project(":imgui:bindings:jni")) {
            attributes {
                attribute(Attribute.of("com.github.xpenatan.jparser.target", String::class.java), "bindings")
            }
        }
        runtimeOnly(imguiNatives)
    }
}

dependencies {
    implementation(project(":examples:basic:core"))
    implementation(project(":examples:basic:gdx:core"))
    implementation(libs.gdxBackendAndroid)

    gdxNativeClassifiers.forEach { (abi, nativeClassifier) ->
        add(
            gdxNativeConfigurations.getValue(abi).name,
            variantOf(libs.gdxPlatform) { classifier(nativeClassifier) }
        )
    }
}

tasks.matching { task ->
    task.name == "mergeDebugJniLibFolders" || task.name == "mergeReleaseJniLibFolders"
}.configureEach {
    dependsOn(stageGdxJniLibs)
}

tasks.register("imgui_basic_jni_gdx_android_gl_build") {
    group = "example-android"
    description = "Build the libGDX Android OpenGL ES JNI basic example"
    dependsOn("assembleDebug")
}

val adbExecutable = androidComponents.sdkComponents.adb

tasks.register<Exec>("imgui_basic_jni_gdx_android_gl_run") {
    group = "example-android"
    description = "Install and run the libGDX Android OpenGL ES JNI basic example"
    dependsOn("installDebug")
    doFirst {
        commandLine(
            adbExecutable.get().asFile.absolutePath,
            "shell", "am", "start", "-n",
            "imgui.example.basic.gdx.gl/imgui.example.basic.gdx.gl.android.GdxAndroidGlActivity"
        )
    }
}
