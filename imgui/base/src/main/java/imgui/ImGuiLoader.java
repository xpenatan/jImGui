package imgui;

import com.github.xpenatan.jparser.loader.JParserLibraryLoader;

public final class ImGuiLoader {
    private ImGuiLoader() {}

    public interface OnLoad {
        void onLoad(boolean success, Throwable failure);
    }

    // On the web, wait for the Wasm module before constructing its facade.
    private static final class Bindings {
        static final ImGuiApi API = new ImGuiApi();
        static final ImGui IMGUI = API.createImGui();
        static final ImGuiInternal INTERNAL = API.createImGuiInternal();
        static final ImTemp TEMP = API.createImTemp();
    }

    public static ImGuiApi api() { return Bindings.API; }

    public static ImGui imGui() { return Bindings.IMGUI; }
    public static ImGuiInternal internal() { return Bindings.INTERNAL; }
    public static ImTemp temp() { return Bindings.TEMP; }

    public static void init(OnLoad listener) {
        JParserLibraryLoader.loadAsync("imgui", () -> {
            try {
                api();
            } catch (Throwable failure) {
                listener.onLoad(false, failure);
                return;
            }
            listener.onLoad(true, null);
        }, failure -> listener.onLoad(false, failure));
    }
}
