// Adapted for jParser 2 from libFDX/fdx-imgui at f80d03c (Apache-2.0).
package imgui.fdx;

import static imgui.ImGuiLoader.api;

import static imgui.ImGuiLoader.imGui;

import imgui.NativeString;
import imgui.ImGuiPlatformIO;
import imgui.ImGuiViewport;
import imgui.ImGuiViewportPlatformCallbacksImpl;
import imgui.ImGuiViewportPlatformCallbacksRegistration;
import imgui.enums.ImGuiBackendFlags;
import imgui.enums.ImGuiViewportFlags;
import io.github.libfdx.Fdx;
import io.github.libfdx.collections.map.IntMap;
import io.github.libfdx.collections.iteration.ObjectIterator;
import io.github.libfdx.core.FdxException;
import io.github.libfdx.display.Display;
import io.github.libfdx.display.DisplayConfig;
import io.github.libfdx.graphics.attachment.GraphicsAttachmentProvider;
import io.github.libfdx.graphics.attachment.GraphicsAttachment;
import io.github.libfdx.graphics.GraphicsConfig;
import io.github.libfdx.input.Input;

final class FdxImGuiViewportPlatform implements ImGuiViewportPlatformCallbacksImpl {
    private ImGuiViewportPlatformCallbacksRegistration registration;
    private final Fdx fdx;
    private final Display mainDisplay;
    private final Input input;
    private final FdxImGuiRenderer mainRenderer;
    private final FdxImGuiTextureRegistry textures;
    private final GraphicsAttachmentProvider graphicsProvider;
    private final IntMap<WindowData> windows = new IntMap<WindowData>();
    private boolean installed;
    private boolean disposed;

    FdxImGuiViewportPlatform(Fdx fdx, Display mainDisplay, Input input, FdxImGuiRenderer mainRenderer,
            FdxImGuiTextureRegistry textures,
            GraphicsAttachmentProvider graphicsProvider) {
        this.fdx = fdx;
        this.mainDisplay = mainDisplay;
        this.input = input;
        this.mainRenderer = mainRenderer;
        this.textures = textures;
        this.graphicsProvider = graphicsProvider;
    }

    void install() {
        if (installed) {
            return;
        }
        if (!fdx.displays().supportsMultiple()) {
            throw new FdxException("The active FDX display backend does not support multiple displays");
        }
        if (!fdx.graphics().supportsMultiple()) {
            throw new FdxException("The active FDX graphics backend does not support multiple graphics contexts");
        }
        if (graphicsProvider == null) {
            throw new FdxException("GraphicsAttachmentProvider is required when ImGuiConfigFlags.ViewportsEnable is set");
        }
        if (!(mainRenderer instanceof FdxImGuiViewportRendererFactory)) {
            throw new FdxException("The active FDX ImGui renderer cannot create viewport renderers");
        }
        ImGuiPlatformIO platformIO = imGui().GetPlatformIO();
        registration = api().createImGuiViewportPlatformCallbacksRegistration();
        registration.setCallback(this);
        api().setCallbacks(platformIO, registration);
        updateMainMonitor(platformIO);
        api().setMainViewportPlatformHandle(imGui().GetMainViewport(), registration);
        addBackendFlags(ImGuiBackendFlags.PlatformHasViewports.getValue()
                | ImGuiBackendFlags.RendererHasViewports.getValue());
        installed = true;
    }

    void updateMainMonitor() {
        updateMainMonitor(imGui().GetPlatformIO());
    }

    void renderPlatformWindows() {
        if (!installed || disposed) {
            return;
        }
        updateMainMonitor();
        imGui().UpdatePlatformWindows();
        imGui().RenderPlatformWindowsDefault();
    }

    void shutdown() {
        if (disposed) {
            return;
        }
        disposed = true;
        if (installed) {
            imGui().DestroyPlatformWindows();
            api().clearViewportPlatformHandles(imGui().GetMainViewport());
            api().clearCallbacks(imGui().GetPlatformIO());
            clearBackendFlags(ImGuiBackendFlags.PlatformHasViewports.getValue()
                    | ImGuiBackendFlags.RendererHasViewports.getValue());
        }
        ObjectIterator<WindowData> iterator = windows.values().iterator();
        while (iterator.hasNext()) {
            disposeWindow(iterator.next());
        }
        windows.clear();
        if (registration != null) registration.dispose();
    }

    @Override
    public void onCreateWindow(ImGuiViewport viewport) {
        int id = viewport.getID();
        if (windows.containsKey(id)) {
            return;
        }
        ImGuiViewport sizeSource = viewport;
        int width = Math.max(1, Math.round(sizeSource.getSize().getX()));
        int height = Math.max(1, Math.round(sizeSource.getSize().getY()));
        Display display = fdx.displays().create(new DisplayConfig()
                .title("Dear ImGui")
                .size(width, height)
                .resizable(true)
                .visible(false));
        GraphicsAttachment graphics = fdx.graphics().create(
                GraphicsConfig.provider(graphicsProvider).display(display));
        FdxImGuiRenderer renderer = ((FdxImGuiViewportRendererFactory) mainRenderer).createViewportRenderer();
        if (renderer == null) {
            display.requestClose();
            throw new FdxException("FdxImGuiViewportRendererFactory returned null");
        }
        renderer.initialize(new FdxImGuiRendererContext(fdx, display, input, graphics, textures));
        windows.put(id, new WindowData(display, graphics, renderer));
    }

    @Override
    public void onDestroyWindow(ImGuiViewport viewport) {
        WindowData window = windows.remove(viewport.getID());
        if (window != null) {
            disposeWindow(window);
        }
    }

    @Override
    public void onShowWindow(ImGuiViewport viewport) {
        window(viewport).display.show();
    }

    @Override
    public void onSetWindowPos(ImGuiViewport viewport, float x, float y) {
        WindowData window = window(viewport);
        window.display.position(Math.round(x), Math.round(y));
    }

    @Override
    public float onGetWindowPosX(ImGuiViewport viewport) {
        return window(viewport).display.x();
    }

    @Override
    public float onGetWindowPosY(ImGuiViewport viewport) {
        return window(viewport).display.y();
    }

    @Override
    public void onSetWindowSize(ImGuiViewport viewport, float width, float height) {
        WindowData window = window(viewport);
        window.display.size(Math.max(1, Math.round(width)), Math.max(1, Math.round(height)));
        resizeGraphics(window);
    }

    @Override
    public float onGetWindowSizeX(ImGuiViewport viewport) {
        WindowData window = window(viewport);
        return window.display.width();
    }

    @Override
    public float onGetWindowSizeY(ImGuiViewport viewport) {
        WindowData window = window(viewport);
        return window.display.height();
    }

    @Override
    public float onGetWindowFramebufferScaleX(ImGuiViewport viewport) {
        WindowData window = window(viewport);
        int width = window.display.width();
        return width > 0 ? window.display.framebufferWidth() / (float) width : 1.0f;
    }

    @Override
    public float onGetWindowFramebufferScaleY(ImGuiViewport viewport) {
        WindowData window = window(viewport);
        int height = window.display.height();
        return height > 0 ? window.display.framebufferHeight() / (float) height : 1.0f;
    }

    @Override
    public void onSetWindowFocus(ImGuiViewport viewport) {
        window(viewport).display.focus();
    }

    @Override
    public boolean onGetWindowFocus(ImGuiViewport viewport) {
        return window(viewport).display.focused();
    }

    @Override
    public boolean onGetWindowMinimized(ImGuiViewport viewport) {
        return window(viewport).display.minimized();
    }

    @Override
    public void onSetWindowTitle(ImGuiViewport viewport, NativeString title) {
        WindowData window = window(viewport);
        if (window.display != null) {
            window.display.title(title.c_str());
        }
    }

    @Override
    public void onSetWindowAlpha(ImGuiViewport viewport, float alpha) {
        window(viewport).display.opacity(alpha);
    }

    @Override
    public void onUpdateWindow(ImGuiViewport viewport) {
        WindowData window = windows.get(viewport.getID());
        if (window != null && window.display.closeRequested()) {
            viewport.setPlatformRequestClose(true);
        }
    }

    @Override
    public void onRenderWindow(ImGuiViewport viewport) {
    }

    @Override
    public void onSwapBuffers(ImGuiViewport viewport) {
    }

    @Override
    public float onGetWindowDpiScale(ImGuiViewport viewport) {
        WindowData window = window(viewport);
        Display display = window.display != null ? window.display : mainDisplay;
        return Math.max(0.01f, display.contentScale());
    }

    @Override
    public void onChangedViewport(ImGuiViewport viewport) {
    }

    @Override
    public float onGetWindowWorkAreaInsetX(ImGuiViewport viewport) { return 0; }

    @Override
    public float onGetWindowWorkAreaInsetY(ImGuiViewport viewport) { return 0; }

    @Override
    public float onGetWindowWorkAreaInsetZ(ImGuiViewport viewport) { return 0; }

    @Override
    public float onGetWindowWorkAreaInsetW(ImGuiViewport viewport) { return 0; }

    @Override
    public int onCreateVkSurface(ImGuiViewport viewport, long instance, long allocators, long outSurface) {
        return -1;
    }

    @Override
    public void onRendererCreateWindow(ImGuiViewport viewport) {
    }

    @Override
    public void onRendererDestroyWindow(ImGuiViewport viewport) {
        WindowData window = windows.get(viewport.getID());
        if (window != null) {
            window.disposeRenderer();
        }
    }

    @Override
    public void onRendererSetWindowSize(ImGuiViewport viewport, float width, float height) {
        resizeGraphics(window(viewport));
    }

    @Override
    public void onRendererRenderWindow(ImGuiViewport viewport) {
        WindowData window = windows.get(viewport.getID());
        if (window == null || window.renderer == null || window.renderer.isDisposed()
                || window.graphics == null || window.graphics.isDisposed() || window.display.minimized()) {
            return;
        }
        window.graphics.processEvents();
        resizeGraphics(window);
        if (window.graphics.beginFrame()) {
            try {
                if ((viewport.getFlags().getValue() & ImGuiViewportFlags.NoRendererClear.getValue()) == 0) {
                    window.graphics.clear(0.1f, 0.1f, 0.1f, 1.0f);
                }
                window.renderer.render(viewport.getDrawData());
            } finally {
                window.graphics.endFrame();
            }
        }
    }

    @Override
    public void onRendererSwapBuffers(ImGuiViewport viewport) {
    }

    private WindowData window(ImGuiViewport viewport) {
        WindowData window = windows.get(viewport.getID());
        if (window != null) {
            return window;
        }
        return new WindowData(mainDisplay, null, mainRenderer);
    }

    private void updateMainMonitor(ImGuiPlatformIO platformIO) {
        float monitorX = mainDisplay.monitorX();
        float monitorY = mainDisplay.monitorY();
        float monitorWidth = Math.max(1, mainDisplay.monitorWidth());
        float monitorHeight = Math.max(1, mainDisplay.monitorHeight());
        api().setMainMonitor(platformIO, monitorX, monitorY, monitorWidth, monitorHeight,
                mainDisplay.workAreaX(), mainDisplay.workAreaY(), Math.max(1, mainDisplay.workAreaWidth()),
                Math.max(1, mainDisplay.workAreaHeight()), Math.max(0.01f, mainDisplay.contentScale()));
    }

    private static void addBackendFlags(int flagsToAdd) {
        int flags = imGui().GetIO().getBackendFlags().getValue() | flagsToAdd;
        imGui().GetIO().setBackendFlags(ImGuiBackendFlags.CUSTOM.setValue(flags));
    }

    private static void clearBackendFlags(int flagsToClear) {
        int flags = imGui().GetIO().getBackendFlags().getValue() & ~flagsToClear;
        imGui().GetIO().setBackendFlags(ImGuiBackendFlags.CUSTOM.setValue(flags));
    }

    private void resizeGraphics(WindowData window) {
        if (window.graphics != null && !window.graphics.isDisposed()) {
            window.graphics.resize(window.display.framebufferWidth(), window.display.framebufferHeight());
        }
    }

    private void disposeWindow(WindowData window) {
        window.disposeRenderer();
        if (window.graphics != null) {
            fdx.graphics().destroy(window.graphics);
        }
        if (window.display != null && window.display != mainDisplay) {
            fdx.displays().destroy(window.display);
        }
    }

    private static final class WindowData {
        private final Display display;
        private final GraphicsAttachment graphics;
        private FdxImGuiRenderer renderer;

        private WindowData(Display display, GraphicsAttachment graphics, FdxImGuiRenderer renderer) {
            this.display = display;
            this.graphics = graphics;
            this.renderer = renderer;
        }

        private void disposeRenderer() {
            if (renderer != null && !renderer.isDisposed()) {
                renderer.dispose();
            }
            renderer = null;
        }

    }
}
