package imgui.example.imlayout;

import imgui.example.imlayout.views.CollapseView;
import imgui.example.imlayout.views.LayoutTestView;

public class ImLayoutView {

    private CollapseView collapseView = new CollapseView();

    private LayoutTestView layoutTestView = new LayoutTestView();


    public void init() {
        collapseView.init();;
    }

    public void dispose() {
        collapseView.dispose();
    }

    public void renderTabImGuiExtViews() {

        testContentSize();

        collapseView.render();

        layoutTestView.render();
    }

    private void testContentSize() {
//        imLayout().BeginBoundingBox();
//        imGui().Button("Label");
//        imGui().Button("Label Test");
//        ImRect boundingBox = imLayout().EndBoundingBox();
//        imLayout().DrawBoundingBox(boundingBox.minX, boundingBox.minY, boundingBox.maxX, boundingBox.maxY, 255, 0, 0, 255);
    }
}
