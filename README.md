# jImGui

![Build](https://github.com/xpenatan/jImGui/actions/workflows/snapshot.yml/badge.svg)

[![Maven Central Version](https://img.shields.io/maven-central/v/com.github.xpenatan.jImGui/imgui-core)](https://central.sonatype.com/namespace/com.github.xpenatan.jImGui)
[![Snapshots](https://img.shields.io/badge/snapshot-commit--SNAPSHOT-red)](https://central.sonatype.com/service/rest/repository/browse/maven-snapshots/com/github/xpenatan/jImGui/)

jImGui provides Java bindings for [Dear ImGui](https://github.com/ocornut/imgui) and three extensions.
[jParser 2.0](https://github.com/xpenatan/jParser) generates Java and C++ bindings from the WebIDL files at build time.
The [jParser 1.0 backup](https://github.com/xpenatan/jImGui/tree/backup/jparser-1.0) preserves the previous static API, TeaVM C targets and snapshot `7186505-SNAPSHOT`.

<p align="center"><img src="https://i.imgur.com/rXk4Aq0.gif"/></p>

## Building from source

Use JDK 25, the Android SDK, CMake and a C++ compiler for your host. Start in a Visual Studio x64 developer shell on Windows.
For Android native builds, set `ANDROID_NDK_HOME` and install Ninja. For WebAssembly, activate the Emscripten SDK and install Ninja.

```sh
./gradlew download_all_sources
./gradlew api_generate_sources
./gradlew jni_windows_x64_release ffm_windows_x64_release
./gradlew :imgui:bindings:jni:test :imgui:bindings:ffm:test
./gradlew :examples:basic:gdx:platform:desktop:gl-jni:imgui_basic_jni_gdx_desktop_gl_run
```

Use `linux_x64`, `macos_x64` or `macos_arm64` in place of `windows_x64` on those hosts.
The unqualified build tasks include [ImLayout](extensions/imlayout), [ImGuiColorTextEdit](https://github.com/goossens/ImGuiColorTextEdit/) and [imgui-node-editor](https://github.com/thedmd/imgui).
Run `:imgui:builder:jni_windows_x64_release` to build just ImGui on Windows.

```sh
./gradlew :imgui:builder:jni_android_release
./gradlew web_wasm_release
./gradlew :examples:basic:gdx:platform:web:gl:imgui_basic_wasm_gdx_web_gl_run
```

ImGui and each extension use the same layout. Edit the IDL and native wrappers in `builder/` and handwritten Java in `base/`. Modules that fetch upstream code also have a `download/` directory. Git ignores the generated `core/src/main/java` and `bindings/*/src/main/java` trees.

To regenerate a single extension, use its builder task, for example `./gradlew :extensions:imgui-node-editor:builder:api_generate_sources`.

## Using the bindings

Use `ImGuiLoader.imGui()` for Dear ImGui operations and `ImGuiLoader.api()` to construct native objects.
The desktop facade loads its native library on first use.

```java
import static imgui.ImGuiLoader.api;
import static imgui.ImGuiLoader.imGui;

var context = imGui().CreateContext();
try {
    System.out.println(imGui().GetVersion());
    var size = api().createImVec2(640, 480);
    try {
        imGui().GetIO().setDisplaySize(size);
    } finally {
        size.dispose();
    }
} finally {
    imGui().DestroyContext(context);
}
```

Keep borrowed objects within the lifetime of their owner. Dispose objects created through the facade and unregister retained callbacks before disposing their registrations.
For asynchronous loading, call `ImGuiLoader.init((success, error) -> { ... })`. On the JVM the callback runs on a worker thread. Schedule graphics work on the render thread.
On the web, wait for this callback before calling the facade.

## Maven artifacts

Use a successful [snapshot build](https://github.com/xpenatan/jImGui/actions/workflows/snapshot.yml) from the jParser 2 line.
Replace `<commit>` with the first seven characters of the jImGui commit that triggered the build.

```kotlin
val jImGuiVersion = "<commit>-SNAPSHOT"

repositories {
    mavenCentral()
    maven("https://central.sonatype.com/repository/maven-snapshots/")
}
```

In a shared module, compile against the portable API.

```kotlin
dependencies {
    compileOnly("com.github.xpenatan.jImGui:imgui-core:$jImGuiVersion")
}
```

Choose one binding in the application. For desktop JNI use

```kotlin
dependencies {
    implementation("com.github.xpenatan.jImGui:imgui-jni:$jImGuiVersion")
    runtimeOnly("com.github.xpenatan.jImGui:imgui-jni_desktop:$jImGuiVersion")
}
```

For FFM use `imgui-ffm` and `imgui-ffm_desktop` with JDK 25 and `--enable-native-access=ALL-UNNAMED`.
To ship a single host, replace `_desktop` with `_windows_x64`, `_linux_x64`, `_mac_x64` or `_mac_arm64`.

### Android

Android uses the same `imgui-jni` binding as desktop. Add one native classifier for each ABI you ship.

```kotlin
dependencies {
    implementation("com.github.xpenatan.jImGui:imgui-jni:$jImGuiVersion")
    runtimeOnly("com.github.xpenatan.jImGui:imgui-jni:$jImGuiVersion:android-arm64-v8a")
    runtimeOnly("com.github.xpenatan.jImGui:imgui-jni:$jImGuiVersion:android-armeabi-v7a")
    runtimeOnly("com.github.xpenatan.jImGui:imgui-jni:$jImGuiVersion:android-x86")
    runtimeOnly("com.github.xpenatan.jImGui:imgui-jni:$jImGuiVersion:android-x86_64")
}
```

Local Android example builds generate the native JARs in `imgui/bindings/jni/build/classifiers/`. To build only the x86_64 native library for an emulator, run `./gradlew :imgui:builder:jni_android_release -PandroidAbi=x86_64`.

Before publishing locally, run `./gradlew :imgui:builder:jni_android_release` separately. Gradle attaches the Android JARs present when the publishing build starts.

### WebAssembly

The web examples target TeaVM WebAssembly GC only. Add both the web binding and its Wasm runtime.

```kotlin
dependencies {
    implementation("com.github.xpenatan.jImGui:imgui-web:$jImGuiVersion")
    runtimeOnly("com.github.xpenatan.jImGui:imgui-web_wasm:$jImGuiVersion")
}
```

The web builders package the Wasm modules and browser loader scripts from the runtime classpath. jParser loads them when you call `ImGuiLoader.init`.

Extension artifacts use the same desktop and web suffixes with `imlayout`, `textedit` or `nodeeditor`. Load the extension after ImGui. Each WebAssembly extension uses its own loader and shares the ImGui host.

The examples use local projects by default. To try published bindings, set `repoLibVersion` in `gradle/libs.versions.toml` to a compatible jImGui snapshot and set `examplesUseMavenArtifacts=true` in `local.properties`.

## libFDX backend

The [libFDX backend](backends/fdx) provides rendering, input, texture registration and multi-viewport support for Java 25. Add it alongside your chosen jImGui binding and libFDX platform provider.

```kotlin
dependencies {
    implementation("com.github.xpenatan.jImGui:fdx:$jImGuiVersion")
}
```

After `ImGuiLoader` finishes loading, create the backend once on the render thread. For multiple viewports, pass the application's graphics provider to `FdxImGui.create(fdx, graphicsProvider)`.

```java
var backend = imgui.fdx.FdxImGui.create(fdx);

// Each frame, while the libFDX graphics frame is active
backend.beginFrame();
// Build your ImGui UI here.
backend.render();
```

Call `backend.dispose()` before shutting down libFDX. The [basic example](examples/basic/fdx/core/src/main/java/imgui/example/renderer/FdxImGuiExampleBackend.java) shows the lifecycle and texture registration.
