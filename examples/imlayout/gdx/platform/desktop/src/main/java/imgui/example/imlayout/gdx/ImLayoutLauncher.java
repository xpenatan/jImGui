package imgui.example.imlayout.gdx;

import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import imgui.example.imlayout.ImLayoutExample;
import imgui.example.renderer.ImGuiRenderer;
import imgui.example.renderer.gdx.GdxExampleOptions;
import imgui.example.renderer.gdx.GdxGlGraphicsAdapter;
import imgui.example.renderer.gdx.GdxImGuiExampleApplication;
import imgui.extension.imlayout.ImLayoutLoader;
import imgui.gdx.ImGuiGdxGLImpl;

public final class ImLayoutLauncher {
    private ImLayoutLauncher() {
    }

    public static void main(String[] args) {
        GdxExampleOptions.apply(args);
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("jImGui ImLayout - GDX OpenGL JNI");
        config.setWindowedMode(1200, 760);
        config.useVsync(true);
        config.setForegroundFPS(60);

        new Lwjgl3Application(new GdxImGuiExampleApplication(ImGuiGdxGLImpl::new,
                new GdxGlGraphicsAdapter()) {
            @Override
            protected void loadExtensions(Runnable ready) {
                ImLayoutLoader.init((success, error) -> {
                    if(error != null) {
                        throw new GdxRuntimeException("Could not load ImLayout", error);
                    }
                    if(!success) {
                        throw new GdxRuntimeException("Could not load ImLayout");
                    }
                    ready.run();
                });
            }

            @Override
            protected ImGuiRenderer createScreen() {
                return new ImLayoutExample();
            }
        }, config);
    }
}
