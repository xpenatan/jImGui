package imgui.example.basic.renderer;

import static imgui.ImGuiLoader.api;
import static imgui.ImGuiLoader.temp;
import static imgui.ImGuiLoader.imGui;
import imgui.enums.ImGuiDockNodeFlags;
import imgui.enums.ImGuiStyleVar;
import imgui.ImGuiViewport;
import imgui.ImGuiWindowClass;
import imgui.enums.ImGuiWindowFlags;
import imgui.ImVec2;

public class SubWindowRenderer implements UIRenderer {

    private ImGuiWindowClass rootWindowClass;
    private ImGuiWindowClass windowClass1;
    private ImGuiWindowClass windowClass2;

    public SubWindowRenderer() {
    }

    @Override
    public void render() {
        if(rootWindowClass == null) {
            rootWindowClass = api().createImGuiWindowClass();
            windowClass1 = api().createImGuiWindowClass();
            windowClass2 = api().createImGuiWindowClass();
        }

        ImGuiWindowClass TopLevelEditorWindowClass = rootWindowClass;
        TopLevelEditorWindowClass.setClassId(1111);
        TopLevelEditorWindowClass.setDockingAllowUnclassed(false);

        ImGuiWindowClass ToolWindowsClass01 = windowClass1;
        ToolWindowsClass01.setDockingAllowUnclassed(false);
        ToolWindowsClass01.setDockingAlwaysTabBar(false);
        ToolWindowsClass01.setClassId(22221);

        ImGuiWindowClass ToolWindowsClass02 = windowClass2;
        ToolWindowsClass02.setDockingAllowUnclassed(false);
        ToolWindowsClass02.setDockingAlwaysTabBar(false);
        ToolWindowsClass02.setClassId(3333);

        ImGuiViewport viewport = imGui().GetMainViewport();
        imGui().SetNextWindowPos(viewport.getPos());
        imGui().SetNextWindowSize(viewport.getSize());

        ImGuiWindowFlags flags;
        flags = ImGuiWindowFlags.NoDocking.or(ImGuiWindowFlags.NoCollapse).or(ImGuiWindowFlags.NoResize).or(ImGuiWindowFlags.NoMove);
        flags = flags.or(ImGuiWindowFlags.NoBringToFrontOnFocus).or(ImGuiWindowFlags.NoNavFocus);

        imGui().PushStyleVar(ImGuiStyleVar.WindowPadding, temp().ImVec2_1(0.0f, 0.0f));
        imGui().Begin("No document###DocumentRoot", new boolean[]{true}, flags);
        imGui().PopStyleVar();
        int root_dockspace_id = 99999;
        imGui().DockSpace(root_dockspace_id, temp().ImVec2_1(0, 0), ImGuiDockNodeFlags.None, TopLevelEditorWindowClass);
        imGui().End();

        imGui().Begin("Dock 01");
        int dockspace_id01 = 11211;
        ImVec2 dockspace_size1 = imGui().GetContentRegionAvail();
        imGui().DockSpace(dockspace_id01, dockspace_size1, ImGuiDockNodeFlags.None, ToolWindowsClass01);
        dockspace_size1.dispose();
        imGui().End();

        imGui().Begin("Dock 02");
        int dockspace_id02 = 22222;
        ImVec2 dockspace_size2 = imGui().GetContentRegionAvail();
        imGui().DockSpace(dockspace_id02, dockspace_size2, ImGuiDockNodeFlags.None, ToolWindowsClass02);
        dockspace_size2.dispose();
        imGui().End();

        imGui().SetNextWindowClass(ToolWindowsClass01);
        imGui().Begin("Tool 01");
        imGui().End();

        imGui().SetNextWindowClass(ToolWindowsClass01);
        imGui().Begin("Game 01");
        imGui().End();

        imGui().SetNextWindowClass(ToolWindowsClass02);
        imGui().Begin("Tool 02");
        imGui().End();

        imGui().SetNextWindowClass(ToolWindowsClass02);
        imGui().Begin("Game 02");
        imGui().End();
    }

    @Override
    public String getName() {
        return "SubWindow";
    }
}