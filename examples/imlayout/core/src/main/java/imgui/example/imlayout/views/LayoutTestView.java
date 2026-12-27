package imgui.example.imlayout.views;

import static imgui.extension.imlayout.ImLayoutLoader.imLayout;
import static imgui.ImGuiLoader.temp;
import static imgui.ImGuiLoader.imGui;
import imgui.ImRect;
import imgui.ImVec2;
import imgui.enums.ImGuiButtonFlags;
import imgui.enums.ImGuiButtonFlagsPrivate_;
import imgui.enums.ImGuiTableColumnFlags;
import imgui.enums.ImGuiTableFlags;
import imgui.example.renderer.ImGuiShared;
import imgui.extension.imlayout.ImGuiLayout;
import imgui.extension.imlayout.ImOrientation;

public class LayoutTestView {

    boolean selected;

    public void render() {
        ImVec2 mouse = imGui().GetMousePos();
        float mouseX = mouse.getX();
        float mouseY = mouse.getY();
        mouse.dispose();

        imLayout().BeginLayout("Stuff", imLayout().getWRAP_PARENT(), imLayout().getWRAP_PARENT());
        imLayout().ShowLayoutDebug();
        ImGuiLayout curLayout = imLayout().GetCurrentLayout();
        var position = curLayout.getPosition();
        var size = curLayout.getSize();
        float posX = position.getX();
        float posY = position.getY();
        float sizeX = size.getX();
        float sizeY = size.getY();
        float posSizeX = posX + sizeX;
        float posSizeY = posY + sizeY;

        imGui().Text("MouseX: " + mouseX);
        imGui().SameLine();
        imGui().Text("MouseY: " + mouseY);
        imGui().Text("posX: " + posX);
        imGui().Text("posY: " + posY);
        imGui().Text("posSizeX: " + posSizeX);
        imGui().Text("posSizeY: " + posSizeY);

        imLayout().EndLayout();

        ImGuiTableFlags flags = ImGuiTableFlags.Resizable.or(ImGuiTableFlags.ScrollY);
        if(imGui().BeginTable("ContentBrowser", 2, flags)) {

            imGui().TableSetupColumn("C0", ImGuiTableColumnFlags.WidthStretch, 0.2f);
            imGui().TableSetupColumn("C1", ImGuiTableColumnFlags.WidthStretch, 0.8f);

            imGui().TableNextRow();
            imGui().TableSetColumnIndex(0);
            {
                renderTree();
            }
            imGui().TableSetColumnIndex(1);
            {
                renderCustomButtonBehavior();
            }
            imGui().EndTable();
        }
    }

    private void renderCustomButtonBehavior() {
        imLayout().BeginLayout("TestID", imLayout().getWRAP_PARENT(), imLayout().getWRAP_PARENT());
        imGui().Text("Click");
        imGui().Text("Meeeeee!!!");
        imLayout().EndLayout();

        ImRect rect = temp().ImRect_1(imGui().GetItemRectMin(), imGui().GetItemRectMax());
        int selectedColor = ImGuiShared.rgba(255, 255, 255, 60);
        int houveredColor = ImGuiShared.rgba(255, 255, 255, 60);
        int houveredStrokeColor = ImGuiShared.rgba(255, 255, 255, 100);
        ImGuiButtonFlags.CUSTOM.setValue(ImGuiButtonFlagsPrivate_.PressedOnRelease.getValue());
        int click = imLayout().ButtonBehavior(199, rect, selected, selectedColor, houveredColor, houveredStrokeColor, ImGuiButtonFlags.CUSTOM.getValue(), 0.160f);
        if (click > 0) {
            if(click == 1) {
                selected = !selected;
            }
            System.out.println("CLICKS:" + click);
        }
    }

    private void renderTree() {
        float height = 10;
        imLayout().BeginTree("RootId");
        imLayout().BeginTreeLayout(imLayout().GetTreeHeight(height), false, false);
        imLayout().SetOrientation(ImOrientation.HORIZONTAL);
        {
            imLayout().BeginAlign("111", imLayout().getMATCH_PARENT(), imLayout().getMATCH_PARENT(), 0f, 0.5f);
            imGui().Text("Root");

            imLayout().ShowLayoutDebug();
            imLayout().EndAlign();
            imGui().SameLine();
        }

        {
            imLayout().BeginAlign("222", imLayout().getMATCH_PARENT(), imLayout().getMATCH_PARENT(), 0.5f, 0.5f);
            imGui().Text("- " + 2);
            imLayout().ShowLayoutDebug();
            imLayout().EndAlign();
        }

        imLayout().EndTreeLayout();
        if(imLayout().IsTreeOpen()) {
            {
                imLayout().BeginTree("Assets");
                imLayout().BeginTreeLayout(imLayout().GetTreeHeight(height), false, false);
                imGui().Text("Assets");
                imLayout().EndTreeLayout();
                if(imLayout().IsTreeOpen()) {
                    {
                        imLayout().BeginTree("Item01");
                        imLayout().BeginTreeLayout(imLayout().GetTreeHeight(height), true, false);
                        imGui().Text("Item01");

                        imGui().SameLine();

                        if(imGui().Button("HELLO")) {
                            System.out.println("HELLOO");
                        }
                        imLayout().EndTreeLayout();
                        if(imLayout().IsTreeOpen()) {
                        }
                        imLayout().EndTree();
                    }
                    {
                        imLayout().BeginTree("Item02");
                        imLayout().BeginTreeLayout(imLayout().GetTreeHeight(height), true, false);
                        imGui().Text("Item02");
                        imLayout().EndTreeLayout();
                        if(imLayout().IsTreeOpen()) {
                        }
                        imLayout().EndTree();
                    }
                    {
                        imLayout().BeginTree("Item03");
                        imLayout().BeginTreeLayout(imLayout().GetTreeHeight(height), true, false);
                        imGui().Text("Item03");
                        imLayout().EndTreeLayout();
                        if(imLayout().IsTreeOpen()) {
                        }
                        imLayout().EndTree();
                    }
                    {
                        imLayout().BeginTree("Item04");
                        imLayout().BeginTreeLayout(imLayout().GetTreeHeight(height), true, false);
                        imGui().Text("Item04");
                        imLayout().EndTreeLayout();
                        if(imLayout().IsTreeOpen()) {
                        }
                        imLayout().EndTree();
                    }
                }
                imLayout().EndTree();
            }
        }
        imLayout().EndTree();
    }
}
