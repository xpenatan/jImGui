# jImGui

![Build](https://github.com/xpenatan/jImGui/actions/workflows/snapshot.yml/badge.svg)

[![Maven Central Version](https://img.shields.io/maven-central/v/com.github.xpenatan.jImGui/imgui-core)](https://central.sonatype.com/namespace/com.github.xpenatan.jImGui)
[![Snapshots](https://img.shields.io/badge/snapshot-commit--SNAPSHOT-red)](https://central.sonatype.com/service/rest/repository/browse/maven-snapshots/com/github/xpenatan/jImGui/)

jImGui is a java binding for C++ [dear-imgui](https://github.com/ocornut/imgui). <br>
It uses webidl file to generate java methods with the help of [jParser](https://github.com/xpenatan/jParser). <br>
It's meant to be small and 1-1 to C++. ImGui::Begin() is ImGui.Begin() and so on.

The libFDX renderer and platform integration are owned and published by
[libFDX](https://github.com/libfdx/libfdx) as `io.github.libfdx:imgui_ext`.

<p align="center"><img src="https://i.imgur.com/rXk4Aq0.gif"/></p>

## Supported extensions:
[imgui-node-editor](https://github.com/thedmd/imgui-node-editor) <br>
[ImGuiColorTextEdit](https://github.com/goossens/ImGuiColorTextEdit/) <br>
[ImLayout](https://github.com/xpenatan/jImGui/tree/master/extensions/imlayout) <br>

### ImGui current state:

| Emscripten | Windows | Linux | Mac | Android | iOS |
|:----------:|:-------:|:-----:|:---:|:-------:|:---:|
|     ✅      | ✅ | ✅ |  ✅  | ⚠️ | ❌ |

* ✅: Have a working build.
* ⚠️: Have a working build, but it's not ready yet.
* ❌: Build not ready.

Note: 
```
* Only snapshot builds are currently available. 
* There are 2 ImGui builds. The first contains ImGui only. The second (Ext) contains ImGui with extensions. 
```

## Setup

Use the version shown in a successful [snapshot build](https://github.com/xpenatan/jImGui/actions/workflows/snapshot.yml).
`<commit>` is the first seven characters of the jImGui commit after code generation.

    jImGuiVersion = "<commit>-SNAPSHOT"
    libFdxVersion = "62219e0-SNAPSHOT"

```kotlin
repositories {
    mavenLocal()
    mavenCentral()
    maven("https://central.sonatype.com/repository/maven-snapshots/")
}
```

### Core module
```groovy
dependencies {
    implementation("com.github.xpenatan.jImGui:imgui-core:$project.jImGuiVersion")
    implementation("io.github.libfdx:imgui_ext:$project.libFdxVersion")

    // Extensions
    implementation "com.github.xpenatan.jImGui:imlayout-core:$project.jImGuiVersion"
    implementation "com.github.xpenatan.jImGui:textedit-core:$project.jImGuiVersion"
    implementation "com.github.xpenatan.jImGui:nodeeditor-core:$project.jImGuiVersion"
}
```

### Desktop module
```groovy
dependencies {
    implementation("com.github.xpenatan.jImGui:imgui-jni:$project.jImGuiVersion")
    implementation("com.github.xpenatan.jImGui:imgui-ffm:$project.jImGuiVersion")

    // Extensions
    implementation "com.github.xpenatan.jImGui:imlayout-jni:$project.jImGuiVersion"
    implementation "com.github.xpenatan.jImGui:imlayout-ffm:$project.jImGuiVersion"
    implementation "com.github.xpenatan.jImGui:textedit-jni:$project.jImGuiVersion"
    implementation "com.github.xpenatan.jImGui:textedit-ffm:$project.jImGuiVersion"
    implementation "com.github.xpenatan.jImGui:nodeeditor-jni:$project.jImGuiVersion"
    implementation "com.github.xpenatan.jImGui:nodeeditor-ffm:$project.jImGuiVersion"
}
```

### TeaVM module
```groovy
dependencies {
    implementation("com.github.xpenatan.jImGui:imgui-web:$project.jImGuiVersion")

    // Extensions
    implementation "com.github.xpenatan.jImGui:imlayout-web:$project.jImGuiVersion"
    implementation "com.github.xpenatan.jImGui:textedit-web:$project.jImGuiVersion"
    implementation "com.github.xpenatan.jImGui:nodeeditor-web:$project.jImGuiVersion"
}
```

## Running examples with Maven artifacts

Examples use the published jImGui artifacts by default. The mode and artifact
version are configured in `gradle/libs.versions.toml`:

```toml
[versions]
examplesUseMavenArtifacts = "true"
repoLibVersion = "<commit>-SNAPSHOT"
```

Set `repoLibVersion` to a published jImGui snapshot or release such as `1.92.9b.0`.
Set `examplesUseMavenArtifacts=false` in the root `local.properties` file to
use the jImGui projects in this checkout.

## Build source

* Requirements: Java 11, mingw64 and emscripten
* Windows only for now.
