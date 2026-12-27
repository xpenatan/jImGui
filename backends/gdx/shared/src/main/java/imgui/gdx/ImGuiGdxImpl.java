package imgui.gdx;

import static imgui.ImGuiLoader.api;
import static imgui.ImGuiLoader.imGui;
import com.badlogic.gdx.Gdx;
import imgui.NativeString;
import imgui.ClipboardTextFunctionImpl;
import imgui.ClipboardTextFunctionRegistration;
import imgui.ImGuiViewportPlatformCallbacksRegistration;
import imgui.ImGuiImpl;
import imgui.ImGuiPlatformIO;
import imgui.ImGuiViewportPlatformCallbacksImpl;
import imgui.enums.ImGuiBackendFlags;
import imgui.enums.ImGuiConfigFlags;

public abstract class ImGuiGdxImpl implements ImGuiImpl {

    private ClipboardTextFunctionRegistration clipboardTextFunction;
    private ImGuiViewportPlatformCallbacksRegistration viewportPlatformCallbacks;

    public ImGuiGdxImpl() {
        setupClipboard();
    }

    private void setupClipboard() {
        ImGuiPlatformIO platformIO = imGui().GetPlatformIO();
        clipboardTextFunction = api().createClipboardTextFunctionRegistration();
        clipboardTextFunction.setCallback(new ClipboardTextFunctionImpl() {
            @Override
            public void onGetClipboardText(NativeString strOut) {
                String contents = Gdx.app.getClipboard().getContents();
                strOut.assign(contents == null ? "" : contents);
            }

            @Override
            public void onSetClipboardText(NativeString text) {
                String contents = text.c_str();
                Gdx.app.getClipboard().setContents(contents);
            }
        });
        api().setClipboardTextFunction(platformIO, clipboardTextFunction);
    }

    ImGuiViewportPlatformCallbacksImpl createViewportPlatform() {
        return null;
    }

    void syncViewportPlatform() {
        boolean viewportsEnabled = hasConfigFlag(ImGuiConfigFlags.ViewportsEnable);
        if(!viewportsEnabled) {
            shutdownViewportPlatform();
            return;
        }
        if(viewportPlatformCallbacks == null) {
            ImGuiViewportPlatformCallbacksImpl callbacks = createViewportPlatform();
            if(callbacks == null) {
                clearConfigFlag(ImGuiConfigFlags.ViewportsEnable);
                return;
            }
            viewportPlatformCallbacks = api().createImGuiViewportPlatformCallbacksRegistration();
            viewportPlatformCallbacks.setCallback(callbacks);
            ImGuiPlatformIO platformIO = imGui().GetPlatformIO();
            api().setCallbacks(platformIO, viewportPlatformCallbacks);
            updateViewportMonitor(platformIO);
            api().setMainViewportPlatformHandle(imGui().GetMainViewport(), viewportPlatformCallbacks);
            addBackendFlags(ImGuiBackendFlags.PlatformHasViewports.getValue()
                    | ImGuiBackendFlags.RendererHasViewports.getValue());
        }
        updateViewportMonitor();
    }

    private void shutdownViewportPlatform() {
        if(viewportPlatformCallbacks == null) {
            return;
        }
        imGui().DestroyPlatformWindows();
        api().clearViewportPlatformHandles(imGui().GetMainViewport());
        api().clearCallbacks(imGui().GetPlatformIO());
        clearBackendFlags(ImGuiBackendFlags.PlatformHasViewports.getValue()
                | ImGuiBackendFlags.RendererHasViewports.getValue());
        viewportPlatformCallbacks.dispose();
        viewportPlatformCallbacks = null;
    }

    private void updateViewportMonitor() {
        updateViewportMonitor(imGui().GetPlatformIO());
    }

    void updatePlatformWindows() {
        if(viewportPlatformCallbacks == null || !hasConfigFlag(ImGuiConfigFlags.ViewportsEnable)) {
            return;
        }
        updateViewportMonitor();
        imGui().UpdatePlatformWindows();
    }

    private void updateViewportMonitor(ImGuiPlatformIO platformIO) {
        float width = Math.max(1, Gdx.graphics.getWidth());
        float height = Math.max(1, Gdx.graphics.getHeight());
        api().setMainMonitor(platformIO, 0.0f, 0.0f, width, height,
                0.0f, 0.0f, width, height, 1.0f);
    }

    private static void addBackendFlags(int flagsToAdd) {
        int flags = imGui().GetIO().getBackendFlags().getValue() | flagsToAdd;
        imGui().GetIO().setBackendFlags(ImGuiBackendFlags.CUSTOM.setValue(flags));
    }

    private static void clearBackendFlags(int flagsToClear) {
        int flags = imGui().GetIO().getBackendFlags().getValue() & ~flagsToClear;
        imGui().GetIO().setBackendFlags(ImGuiBackendFlags.CUSTOM.setValue(flags));
    }

    private static void addConfigFlag(ImGuiConfigFlags flag) {
        int flags = imGui().GetIO().getConfigFlags().getValue() | flag.getValue();
        imGui().GetIO().setConfigFlags(ImGuiConfigFlags.CUSTOM.setValue(flags));
    }

    private static void clearConfigFlag(ImGuiConfigFlags flag) {
        int flags = imGui().GetIO().getConfigFlags().getValue() & ~flag.getValue();
        imGui().GetIO().setConfigFlags(ImGuiConfigFlags.CUSTOM.setValue(flags));
    }

    private static boolean hasConfigFlag(ImGuiConfigFlags flag) {
        return (imGui().GetIO().getConfigFlags().getValue() & flag.getValue()) != 0;
    }

    public void dispose() {
        clearConfigFlag(ImGuiConfigFlags.ViewportsEnable);
        shutdownViewportPlatform();
        if(clipboardTextFunction != null) {
            api().clearClipboardTextFunction(imGui().GetPlatformIO());
            clipboardTextFunction.dispose();
            clipboardTextFunction = null;
        }
    }
}
