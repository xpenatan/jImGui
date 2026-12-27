package imgui.example.nodeeditor;

import io.github.libfdx.backend.web.project.WebBuilder;
import org.teavm.tooling.ConsoleTeaVMToolLog;

import java.nio.file.Path;

public class Build {

    public static void main(String[] args) {
        WebBuilder.create()
                .classpathFromCurrentJvm()
                .webappDirectory(Path.of("build/dist"))
                .cacheDirectory(Path.of("build/teavm-cache"))
                .asset(Path.of("../../../../assets"))
                .mainClass(Launcher.class.getName())
                .title("imgui-node-editor WebGL Example")
                .canvasId("canvas")
                .fillWindow()
                .obfuscated(true)
                .log(new ConsoleTeaVMToolLog(false))
                .build();
    }
}
