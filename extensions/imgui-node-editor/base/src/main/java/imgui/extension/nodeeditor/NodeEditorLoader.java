package imgui.extension.nodeeditor;

import com.github.xpenatan.jparser.loader.JParserLibraryLoader;

public final class NodeEditorLoader {
    private NodeEditorLoader() {}

    public interface OnLoad {
        void onLoad(boolean success, Throwable failure);
    }

    // On the web, wait for the Wasm module before constructing its facade.
    private static final class Bindings {
        static final NodeEditorApi API = new NodeEditorApi();
        static final NodeEditor INSTANCE = API.createNodeEditor();
    }

    public static NodeEditorApi api() { return Bindings.API; }

    public static NodeEditor nodeEditor() { return Bindings.INSTANCE; }

    public static void init(OnLoad listener) {
        JParserLibraryLoader.loadAsync("nodeeditor", () -> {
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
