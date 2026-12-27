package imgui.example.textedit.gdx;

import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import imgui.example.renderer.ImGuiRenderer;
import imgui.example.renderer.gdx.GdxExampleOptions;
import imgui.example.renderer.gdx.GdxGlGraphicsAdapter;
import imgui.example.renderer.gdx.GdxImGuiExampleApplication;
import imgui.example.textedit.TextEditExample;
import imgui.extension.textedit.TextEditLoader;
import imgui.gdx.ImGuiGdxGLImpl;

public final class TextEditLauncher {
    private TextEditLauncher() {
    }

    public static void main(String[] args) {
        GdxExampleOptions.apply(args);
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("jImGui Color Text Edit - GDX OpenGL JNI");
        config.setWindowedMode(1200, 760);
        config.useVsync(true);
        config.setForegroundFPS(60);

        new Lwjgl3Application(new GdxImGuiExampleApplication(ImGuiGdxGLImpl::new,
                new GdxGlGraphicsAdapter()) {
            @Override
            protected void loadExtensions(Runnable ready) {
                TextEditLoader.init((success, error) -> {
                    if(error != null) {
                        throw new GdxRuntimeException("Could not load ImGuiColorTextEdit", error);
                    }
                    if(!success) {
                        throw new GdxRuntimeException("Could not load ImGuiColorTextEdit");
                    }
                    ready.run();
                });
            }

            @Override
            protected ImGuiRenderer createScreen() {
                return new TextEditExample();
            }
        }, config);
    }
}
