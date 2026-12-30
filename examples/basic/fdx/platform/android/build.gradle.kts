plugins {
    alias(libs.plugins.androidApplication)
}

android {
    namespace = "imgui.example.basic.fdx.android"
    compileSdk = libs.versions.androidCompileSdk.get().toInt()

    defaultConfig {
        applicationId = "imgui.example.basic.fdx"
        minSdk = libs.versions.androidMinSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }

    sourceSets {
        named("main") {
            assets.directories.add(project.file("../../../../assets").absolutePath)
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

val examplesUseMavenArtifacts = rootProject.extra["examplesUseMavenArtifacts"] as Boolean
if (examplesUseMavenArtifacts) {
    dependencies {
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
        implementation(project(":imgui:bindings:jni")) {
            attributes {
                attribute(Attribute.of("com.github.xpenatan.jparser.target", String::class.java), "bindings")
            }
        }
        runtimeOnly(imguiNatives)
    }
}

dependencies {
    coreLibraryDesugaring(libs.androidDesugar)
    implementation(project(":examples:basic:fdx:core"))
    implementation(libs.libFdxBackendAndroid)
    implementation(libs.libFdxFdxAndroid)
    implementation(libs.libFdxVulkanAndroidJni)
    implementation(libs.libFdxWgpuAndroidJni)
}

tasks.register("imgui_basic_jni_fdx_android_build") {
    group = "example-android"
    description = "Build the libfdx Android JNI basic example"
    dependsOn("assembleDebug")
}

val adbExecutable = androidComponents.sdkComponents.adb

fun registerAndroidRunTask(name: String, activity: String, graphics: String) {
    tasks.register<Exec>(name) {
        group = "example-android"
        description = "Install and run the libfdx Android $graphics JNI basic example"
        dependsOn("installDebug")
        doFirst {
            commandLine(
                adbExecutable.get().asFile.absolutePath,
                "shell", "am", "start", "-n",
                "imgui.example.basic.fdx/$activity"
            )
        }
    }
}

registerAndroidRunTask(
    "imgui_basic_jni_fdx_android_gl_run",
    "imgui.example.basic.fdx.android.FdxAndroidGlesActivity",
    "OpenGL ES"
)
registerAndroidRunTask(
    "imgui_basic_jni_fdx_android_vulkan_run",
    "imgui.example.basic.fdx.android.FdxAndroidVulkanActivity",
    "Vulkan"
)
registerAndroidRunTask(
    "imgui_basic_jni_fdx_android_wgpu_run",
    "imgui.example.basic.fdx.android.FdxAndroidWgpuActivity",
    "WGPU"
)
