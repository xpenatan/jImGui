package imgui.example.nodeeditor.gdx;

import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import imgui.example.nodeeditor.NodeEditorExample;
import imgui.example.renderer.ImGuiRenderer;
import imgui.example.renderer.gdx.GdxExampleOptions;
import imgui.example.renderer.gdx.GdxGlGraphicsAdapter;
import imgui.example.renderer.gdx.GdxImGuiExampleApplication;
import imgui.extension.nodeeditor.NodeEditorLoader;
import imgui.gdx.ImGuiGdxGLImpl;

public final class NodeEditorLauncher {
    private NodeEditorLauncher() {
    }

    public static void main(String[] args) {
        GdxExampleOptions.apply(args);
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("jImGui Node Editor - GDX OpenGL JNI");
        config.setWindowedMode(1200, 760);
        config.useVsync(true);
        config.setForegroundFPS(60);

        new Lwjgl3Application(new GdxImGuiExampleApplication(ImGuiGdxGLImpl::new,
                new GdxGlGraphicsAdapter()) {
            @Override
            protected void loadExtensions(Runnable ready) {
                NodeEditorLoader.init((success, error) -> {
                    if(error != null) {
                        throw new GdxRuntimeException("Could not load imgui-node-editor", error);
                    }
                    if(!success) {
                        throw new GdxRuntimeException("Could not load imgui-node-editor");
                    }
                    ready.run();
                });
            }

            @Override
            protected ImGuiRenderer createScreen() {
                return new NodeEditorExample();
            }
        }, config);
    }
}
