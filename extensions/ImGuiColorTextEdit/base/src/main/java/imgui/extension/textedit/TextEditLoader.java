package imgui.extension.textedit;

import com.github.xpenatan.jparser.loader.JParserLibraryLoader;

public final class TextEditLoader {
    private TextEditLoader() {}

    public interface OnLoad {
        void onLoad(boolean success, Throwable failure);
    }

    // On the web, wait for the Wasm module before constructing its facade.
    private static final class Bindings {
        static final TextEditApi API = new TextEditApi();
    }

    public static TextEditApi api() { return Bindings.API; }

    public static void init(OnLoad listener) {
        JParserLibraryLoader.loadAsync("textedit", () -> {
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
