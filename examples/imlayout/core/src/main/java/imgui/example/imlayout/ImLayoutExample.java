package imgui.example.imlayout;

import static imgui.ImGuiLoader.temp;
import static imgui.ImGuiLoader.imGui;
import imgui.example.renderer.ImGuiRenderer;

public class ImLayoutExample extends ImGuiRenderer {
    private boolean init = false;

    private ImLayoutView view;

    @Override
    public void show() {
        super.show();

        view = new ImLayoutView();
        view.init();
    }

    @Override
    public void renderImGui() {
        if(init == false) {
            init = true;
            imGui().SetNextWindowSize(temp().ImVec2_1(400, 400));
        }

        imGui().Begin("ImLayout Example");
        view.renderTabImGuiExtViews();
        imGui().End();

        imGui().ShowDemoWindow();
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void dispose() {
        view.dispose();
        super.dispose();
    }
}
