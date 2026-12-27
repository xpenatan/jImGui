package imgui.gdx;

import static imgui.ImGuiLoader.imGui;
import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Graphics;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Window;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3WindowConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3WindowListener;
import imgui.NativeString;
import imgui.ImDrawData;
import imgui.ImGuiViewport;
import imgui.ImGuiViewportPlatformCallbacksImpl;

import java.util.HashMap;
import java.util.Map;

final class ImGuiGdxLwjgl3ViewportPlatform implements ImGuiViewportPlatformCallbacksImpl {
    private final ImGuiGdxGLImpl renderer;
    private final Lwjgl3Application application;
    private final Map<Integer, ViewportWindow> windows = new HashMap<>();

    ImGuiGdxLwjgl3ViewportPlatform(ImGuiGdxGLImpl renderer) {
        if (!(Gdx.app instanceof Lwjgl3Application)) {
            throw new IllegalStateException("GDX multi-viewports require Lwjgl3Application");
        }
        this.renderer = renderer;
        application = (Lwjgl3Application)Gdx.app;
    }

    @Override
    public void onCreateWindow(ImGuiViewport viewport) {
        int id = viewport.getID();
        if (windows.containsKey(id)) {
            return;
        }
        ViewportWindow window = new ViewportWindow(id);
        window.x = viewport.getPos().getX();
        window.y = viewport.getPos().getY();
        window.width = Math.max(1.0f, viewport.getSize().getX());
        window.height = Math.max(1.0f, viewport.getSize().getY());
        windows.put(id, window);

        Lwjgl3WindowConfiguration config = new Lwjgl3WindowConfiguration();
        config.setTitle(window.title);
        config.setWindowedMode(Math.round(window.width), Math.round(window.height));
        config.setWindowPosition(Math.round(window.x), Math.round(window.y));
        config.setResizable(true);
        config.setInitialVisible(false);
        config.setWindowListener(new ViewportWindowListener(window));
        window.window = application.newWindow(new ViewportApplicationListener(id), config);
    }

    @Override
    public void onDestroyWindow(ImGuiViewport viewport) {
        ViewportWindow window = windows.remove(viewport.getID());
        if (window == null) {
            return;
        }
        window.destroyed = true;
        if (window.created) {
            window.window.closeWindow();
        }
    }

    @Override
    public void onShowWindow(ImGuiViewport viewport) {
        ViewportWindow window = windows.get(viewport.getID());
        if (window == null) {
            return;
        }
        window.visible = true;
        if (window.created) {
            window.window.setVisible(true);
        }
    }

    @Override
    public void onSetWindowPos(ImGuiViewport viewport, float x, float y) {
        ViewportWindow window = window(viewport);
        window.x = x;
        window.y = y;
        if (window.created) {
            window.window.setPosition(Math.round(x), Math.round(y));
        }
    }

    @Override
    public float onGetWindowPosX(ImGuiViewport viewport) {
        ViewportWindow window = window(viewport);
        return window.created ? window.window.getPositionX() : window.x;
    }

    @Override
    public float onGetWindowPosY(ImGuiViewport viewport) {
        ViewportWindow window = window(viewport);
        return window.created ? window.window.getPositionY() : window.y;
    }

    @Override
    public void onSetWindowSize(ImGuiViewport viewport, float width, float height) {
        ViewportWindow window = window(viewport);
        window.width = width;
        window.height = height;
        if (window.graphics != null) {
            window.graphics.setWindowedMode(Math.round(width), Math.round(height));
        }
    }

    @Override
    public float onGetWindowSizeX(ImGuiViewport viewport) {
        ViewportWindow window = window(viewport);
        return window.graphics != null ? window.graphics.getWidth() : window.width;
    }

    @Override
    public float onGetWindowSizeY(ImGuiViewport viewport) {
        ViewportWindow window = window(viewport);
        return window.graphics != null ? window.graphics.getHeight() : window.height;
    }

    @Override
    public float onGetWindowFramebufferScaleX(ImGuiViewport viewport) {
        ViewportWindow window = window(viewport);
        if (!window.created) {
            return Gdx.graphics.getWidth() > 0
                    ? Gdx.graphics.getBackBufferWidth() / (float) Gdx.graphics.getWidth()
                    : 1.0f;
        }
        Lwjgl3Graphics graphics = window.graphics;
        if (graphics == null) {
            return Gdx.graphics.getWidth() > 0
                    ? Gdx.graphics.getBackBufferWidth() / (float) Gdx.graphics.getWidth()
                    : 1.0f;
        }
        float width = graphics.getWidth();
        return width > 0.0f ? graphics.getBackBufferWidth() / width : 1.0f;
    }

    @Override
    public float onGetWindowFramebufferScaleY(ImGuiViewport viewport) {
        ViewportWindow window = window(viewport);
        if (!window.created) {
            return Gdx.graphics.getHeight() > 0
                    ? Gdx.graphics.getBackBufferHeight() / (float) Gdx.graphics.getHeight()
                    : 1.0f;
        }
        Lwjgl3Graphics graphics = window.graphics;
        if (graphics == null) {
            return Gdx.graphics.getHeight() > 0
                    ? Gdx.graphics.getBackBufferHeight() / (float) Gdx.graphics.getHeight()
                    : 1.0f;
        }
        float height = graphics.getHeight();
        return height > 0.0f ? graphics.getBackBufferHeight() / height : 1.0f;
    }

    @Override
    public void onSetWindowFocus(ImGuiViewport viewport) {
        ViewportWindow window = window(viewport);
        if (window.created) {
            window.window.focusWindow();
        }
    }

    @Override
    public boolean onGetWindowFocus(ImGuiViewport viewport) {
        ViewportWindow window = window(viewport);
        return window.created && window.window.isFocused();
    }

    @Override
    public boolean onGetWindowMinimized(ImGuiViewport viewport) {
        ViewportWindow window = window(viewport);
        return window.created && window.window.isIconified();
    }

    @Override
    public void onSetWindowTitle(ImGuiViewport viewport, NativeString title) {
        ViewportWindow window = window(viewport);
        window.title = title.c_str();
        if (window.created) {
            window.window.setTitle(window.title);
        }
    }

    @Override
    public void onSetWindowAlpha(ImGuiViewport viewport, float alpha) {
    }

    @Override
    public void onUpdateWindow(ImGuiViewport viewport) {
        ViewportWindow window = windows.get(viewport.getID());
        if (window != null && window.closeRequested) {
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
        return Math.max(onGetWindowFramebufferScaleX(viewport), onGetWindowFramebufferScaleY(viewport));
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
    }

    @Override
    public void onRendererSetWindowSize(ImGuiViewport viewport, float width, float height) {
    }

    @Override
    public void onRendererRenderWindow(ImGuiViewport viewport) {
    }

    @Override
    public void onRendererSwapBuffers(ImGuiViewport viewport) {
    }

    private ViewportWindow window(ImGuiViewport viewport) {
        ViewportWindow window = windows.get(viewport.getID());
        if (window != null) {
            return window;
        }
        ViewportWindow main = new ViewportWindow(viewport.getID());
        main.width = Gdx.graphics.getWidth();
        main.height = Gdx.graphics.getHeight();
        return main;
    }

    private final class ViewportApplicationListener implements ApplicationListener {
        private final int viewportId;

        private ViewportApplicationListener(int viewportId) {
            this.viewportId = viewportId;
        }

        @Override
        public void create() {
            ViewportWindow window = windows.get(viewportId);
            if (window != null && Gdx.graphics instanceof Lwjgl3Graphics) {
                window.graphics = (Lwjgl3Graphics)Gdx.graphics;
                window.graphics.setWindowedMode(Math.round(window.width), Math.round(window.height));
            }
        }

        @Override
        public void resize(int width, int height) {
            ViewportWindow window = windows.get(viewportId);
            if (window != null) {
                window.width = width;
                window.height = height;
            }
        }

        @Override
        public void render() {
            ViewportWindow window = windows.get(viewportId);
            if (window == null || !window.created || window.closeRequested) {
                return;
            }
            ImGuiViewport viewport = imGui().FindViewportByID(viewportId);
            if (viewport == null || viewport.isDisposed()) {
                return;
            }
            ImDrawData drawData = viewport.getDrawData();
            if (drawData == null || drawData.isDisposed()) {
                return;
            }
            renderer.renderViewport(drawData);
        }

        @Override
        public void pause() {
        }

        @Override
        public void resume() {
        }

        @Override
        public void dispose() {
        }
    }

    private static final class ViewportWindowListener implements Lwjgl3WindowListener {
        private final ViewportWindow window;

        private ViewportWindowListener(ViewportWindow window) {
            this.window = window;
        }

        @Override
        public void created(Lwjgl3Window window) {
            this.window.window = window;
            this.window.created = true;
            applyPending();
            if (this.window.destroyed) {
                window.closeWindow();
            }
        }

        @Override
        public void iconified(boolean isIconified) {
        }

        @Override
        public void maximized(boolean isMaximized) {
        }

        @Override
        public void focusLost() {
        }

        @Override
        public void focusGained() {
        }

        @Override
        public boolean closeRequested() {
            window.closeRequested = true;
            return false;
        }

        @Override
        public void filesDropped(String[] files) {
        }

        @Override
        public void refreshRequested() {
        }

        private void applyPending() {
            window.window.setPosition(Math.round(window.x), Math.round(window.y));
            window.window.setTitle(window.title);
            window.window.setVisible(window.visible);
        }
    }

    private static final class ViewportWindow {
        private final int id;
        private Lwjgl3Window window;
        private Lwjgl3Graphics graphics;
        private boolean created;
        private boolean visible;
        private boolean closeRequested;
        private boolean destroyed;
        private float x;
        private float y;
        private float width = 1.0f;
        private float height = 1.0f;
        private String title = "Dear ImGui";

        private ViewportWindow(int id) {
            this.id = id;
        }
    }
}
