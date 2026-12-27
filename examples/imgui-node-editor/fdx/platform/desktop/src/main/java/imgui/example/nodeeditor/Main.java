package imgui.example.nodeeditor;

import io.github.libfdx.backend.desktop.DesktopApplicationBackend;
import io.github.libfdx.backend.desktop.DesktopApplicationConfig;
import io.github.libfdx.backend.desktop.gl.DesktopOpenGLProvider;
import imgui.example.renderer.FdxExampleCapture;
import imgui.fdx.FdxImGuiRenderers;

public class Main {
    public static void main(String[] args) {
        DesktopOpenGLProvider graphicsProvider = new DesktopOpenGLProvider();
        DesktopApplicationConfig config = new DesktopApplicationConfig()
                .size(1444, 800)
                .title("imgui-node-editor FDX GL Example")
                .vSync(true)
                .graphics(graphicsProvider);
        new DesktopApplicationBackend().start(config, new ImGuiGame(FdxImGuiRenderers.auto(), graphicsProvider) {
            private final FdxExampleCapture capture = new FdxExampleCapture();

            @Override
            public void onFrameEnd() {
                capture.onFrameEnd(fdx());
            }
        });
    }
}
