package imgui.gdx;

import com.badlogic.gdx.files.FileHandle;
import imgui.ImGuiViewportPlatformCallbacksImpl;

public final class ImGuiGdxLwjgl3GLImpl extends ImGuiGdxGLImpl {
    public ImGuiGdxLwjgl3GLImpl() {
        super();
    }

    public ImGuiGdxLwjgl3GLImpl(FileHandle imgui) {
        super(imgui);
    }

    @Override
    ImGuiViewportPlatformCallbacksImpl createViewportPlatform() {
        return new ImGuiGdxLwjgl3ViewportPlatform(this);
    }
}
