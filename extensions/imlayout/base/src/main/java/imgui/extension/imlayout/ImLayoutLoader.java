package imgui.extension.imlayout;

import com.github.xpenatan.jparser.loader.JParserLibraryLoader;

public final class ImLayoutLoader {
    private ImLayoutLoader() {}

    public interface OnLoad {
        void onLoad(boolean success, Throwable failure);
    }

    // On the web, wait for the Wasm module before constructing its facade.
    private static final class Bindings {
        static final ImLayoutApi API = new ImLayoutApi();
        static final ImLayout INSTANCE = API.createImLayout();
    }

    public static ImLayoutApi api() { return Bindings.API; }

    public static ImLayout imLayout() { return Bindings.INSTANCE; }

    public static void init(OnLoad listener) {
        JParserLibraryLoader.loadAsync("imlayout", () -> {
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
