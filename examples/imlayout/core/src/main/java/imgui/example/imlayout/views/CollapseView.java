package imgui.example.imlayout.views;

import static imgui.extension.imlayout.ImLayoutLoader.imLayout;
import static imgui.ImGuiLoader.temp;
import static imgui.ImGuiLoader.imGui;
import imgui.ImGuiContext;
import imgui.ImTextureRef;
import imgui.enums.ImGuiDir;
import imgui.example.renderer.ExampleTexture;
import imgui.example.renderer.ImGuiShared;

public class CollapseView {

    private ExampleTexture buttonTexture;

    private boolean[] isDebug = new boolean[1];

    private boolean[] dummyCheckbox = new boolean[1];

    private boolean[] isCollapseOpen = new boolean[1];
    private boolean[] isCollapseOpen2 = new boolean[1];

    private float[] alignX = new float[1];
    private float[] offsetX = new float[1];
    private float[] alignY = new float[1];
    private float[] offsetY = new float[1];

    private int[] guiInt = new int[1];

    public void init() {
        alignX[0] = 0.5f;
        offsetX[0] = 0.0f;
        alignY[0] = 0.5f;
        offsetY[0] = 0.0f;
        buttonTexture = ImGuiShared.createCheckerTexture("imlayout button", 32, 32);
    }

    public void dispose() {
        buttonTexture.close();
    }

    public void render() {
        ImGuiContext imGuiContext = imGui().GetCurrentContext();
        boolean b = imGuiContext == null;
        imLayout().DrawBoundingBox(100f, 100f,40f, 40f, 255, 0, 0);

        if(imLayout().BeginCollapseLayout("##idd", "Hello", imLayout().getMATCH_PARENT(), imLayout().getWRAP_PARENT())) {
            imGui().Button("HI");

        }
        imLayout().EndCollapseLayout();

        imLayout().BeginCollapseLayoutEx("##ID1", isCollapseOpen, "Stuff", imLayout().getMATCH_PARENT(), imLayout().getWRAP_PARENT());

        if(isDebug[0]) {
            imLayout().ShowLayoutDebug();
        }

        imGui().Checkbox("DummyCheckBox", dummyCheckbox);

        imGui().SameLine();

        imLayout().BeginAlign("##ID2", imLayout().getMATCH_PARENT(), imLayout().getMATCH_PARENT(), 1.0f, 0.5f, -5, 0);
        imGui().Button("Ok");
        imGui().SameLine();
        imGui().Text("Custom Align");
        imLayout().EndAlign();

        imLayout().EndCollapseFrameLayout();

        if(isCollapseOpen[0]) {

            imGui().Checkbox("LayoutDebug", isDebug);

            imLayout().BeginCollapseLayout("##ID3", isCollapseOpen2, "Alignment options", imLayout().getMATCH_PARENT(), imLayout().getWRAP_PARENT());
            if(isCollapseOpen2[0]) {
                imGui().SliderFloat("AlignX", alignX, 0.0f, 1.0f, "%.2f");
                imGui().SliderFloat("OffsetX", offsetX, -10.0f, 10.0f, "%.2f");
                imGui().SliderFloat("AlignY", alignY, 0.0f, 1.0f, "%.2f");
                imGui().SliderFloat("OffsetY", offsetY, -10.0f, 10.0f, "%.2f");
            }
            imLayout().EndCollapseLayout();

            imGui().ArrowButton("##Left", ImGuiDir.Left);
            imGui().SameLine();
            imGui().ArrowButton("##Right", ImGuiDir.Right);
            imGui().SameLine();
            imGui().ArrowButton("##Up", ImGuiDir.Up);
            imGui().SameLine();
            imGui().ArrowButton("##Down", ImGuiDir.Down);

            imGui().RadioButton("radio a", guiInt, 0);
            imGui().SameLine();
            imGui().RadioButton("radio b", guiInt, 1);
            imGui().SameLine();
            imGui().RadioButton("radio c", guiInt, 2);
            imGui().SameLine();
            imGui().RadioButton("radio true", true);

            imGui().Bullet();
            imGui().SameLine();
            imGui().Text("Bullet text");

            imLayout().BeginAlign("##ID4", imLayout().getMATCH_PARENT(), 200, alignX[0], alignY[0], offsetX[0], offsetY[0]);

            if(isDebug[0]) {
                imLayout().ShowLayoutDebug();
            }

            ImTextureRef textureRef = ImGuiShared.textureRef(buttonTexture);
            imGui().Image(textureRef, temp().ImVec2_1(32, 32));
            imGui().ImageButton("##textId", textureRef, temp().ImVec2_1(42, 42));

            imLayout().EndAlign();
        }
        imLayout().EndCollapseLayout();
    }
}
