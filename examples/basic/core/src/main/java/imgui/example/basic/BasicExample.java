package imgui.example.basic;

import static imgui.ImGuiLoader.temp;
import static imgui.ImGuiLoader.internal;
import static imgui.ImGuiLoader.imGui;
import imgui.enums.ImGuiCol;
import imgui.enums.ImGuiCond;
import imgui.enums.ImGuiDir;
import imgui.ImGuiDockNode;
import imgui.enums.ImGuiDockNodeFlags;
import imgui.enums.ImGuiDockNodeFlagsPrivate_;
import imgui.ImGuiStyle;
import imgui.enums.ImGuiStyleVar;
import imgui.enums.ImGuiTabBarFlags;
import imgui.ImGuiViewport;
import imgui.enums.ImGuiWindowFlags;
import imgui.ImVec4;
import imgui.example.basic.renderer.ColorRenderer;
import imgui.example.basic.renderer.DragAndDropRenderer;
import imgui.example.basic.renderer.EditTextRenderer;
import imgui.example.basic.renderer.ImageRenderer;
import imgui.example.basic.renderer.ModalRenderer;
import imgui.example.basic.renderer.PlotRenderer;
import imgui.example.basic.renderer.SelectListRenderer;
import imgui.example.basic.renderer.TableRenderer;
import imgui.example.basic.renderer.UIRenderer;
import imgui.example.renderer.ImGuiRenderer;

import java.util.ArrayList;
import java.util.List;

public class BasicExample extends ImGuiRenderer {

    private boolean init = false;

    private List<UIRenderer> renderers = new ArrayList<>();

    private StringBuilder stringBuilder = new StringBuilder();

    @Override
    public void show() {
        super.show();

        renderers.add(new PlotRenderer());
        renderers.add(new ImageRenderer());
        renderers.add(new TableRenderer());
        renderers.add(new EditTextRenderer());
        renderers.add(new SelectListRenderer());
        renderers.add(new ColorRenderer());
        renderers.add(new DragAndDropRenderer());
        renderers.add(new ModalRenderer());

        ImGuiStyle style = imGui().GetStyle();

        ImVec4 headerColor = style.getColors(ImGuiCol.Header.getValue());
        System.out.println("Color before: R: " + headerColor.getX() + " G: " + headerColor.getY() + " B: " + headerColor.getZ() + " A: " + headerColor.getW());
        style.setColors(ImGuiCol.Header.getValue(), temp().ImVec4_1(0.3f, 0.3f, 0.3f, 1f));
    }

    @Override
    public void renderImGui() {
        boolean showDocking = true;

        if(showDocking) {
            renderDock();
        }
        else {
            imGui().ShowDemoWindow();

            if(init == false) {
                init = true;
                imGui().SetNextWindowSize(temp().ImVec2_1(400, 400), ImGuiCond.Once);
            }

            imGui().Begin("Hello");
            renderItems();
            imGui().End();
        }
    }
    private void renderItems() {

        double v = imGui().GetTime();

        imGui().Text("Time: " + v);

        if(imGui().BeginTabBar("##Renderer", ImGuiTabBarFlags.FittingPolicyScroll.or(ImGuiTabBarFlags.Reorderable))) {
            for(UIRenderer renderer : renderers) {
                if(imGui().BeginTabItem(renderer.getName())) {
                    renderer.render();
                    imGui().EndTabItem();
                }
            }
            imGui().EndTabBar();
        }
    }


    static boolean first = false;

    ImGuiDockNodeFlags dockspace_flags = ImGuiDockNodeFlags.PassthruCentralNode;
    int dockspace_id;

    int[] tmp01 = new int[1];

    private void renderDock() {

        ImGuiWindowFlags window_flags = ImGuiWindowFlags.MenuBar.or(ImGuiWindowFlags.NoDocking);

        window_flags = window_flags.or(ImGuiWindowFlags.NoTitleBar).or(ImGuiWindowFlags.NoCollapse).or(ImGuiWindowFlags.NoResize).or(ImGuiWindowFlags.NoMove);
        window_flags = window_flags.or(ImGuiWindowFlags.NoBringToFrontOnFocus).or(ImGuiWindowFlags.NoNavFocus);

        if ((dockspace_flags.and(ImGuiDockNodeFlags.PassthruCentralNode).getValue()) > 0)
            window_flags = window_flags.or(ImGuiWindowFlags.NoBackground);
        ImGuiViewport imGuiViewport = imGui().GetMainViewport();

        imGui().SetNextWindowPos(imGuiViewport.getPos());
        imGui().SetNextWindowSize(imGuiViewport.getSize());

        // Create docking space
        imGui().PushStyleVar(ImGuiStyleVar.WindowPadding, temp().ImVec2_1(0.0f, 0.0f));
        imGui().Begin("DockSpace111", new boolean[]{true}, window_flags);
        imGui().PopStyleVar();

        dockspace_id = imGui().GetID("MyDockSpace");
        if (!first) {
            // Dock all windows when app start
            first = true;
            resetLayout(0);
        }
        imGui().DockSpace(dockspace_id, temp().ImVec2_1(0f, 0f), dockspace_flags);

        imGui().End();
        // End of docking space

        renderMenu();

        imGui().ShowDemoWindow();

        imGui().Begin("Game Window");
        imGui().End();
        imGui().Begin("Hierarchy");
        imGui().End();
        imGui().Begin("Assets");
        imGui().End();

        if(imGui().Begin("Inspector")) {
        }
        imGui().End();

        if(imGui().Begin("Game Editor")) {
            renderItems();
        }
        imGui().End();
        imGui().Begin("GUI Editor");
        imGui().End();

    }

    private boolean resetLayout(int layout) {
        ImGuiViewport imGuiViewport = imGui().GetMainViewport();

        imGui().ClearWindowFocus();
        internal().DockBuilderRemoveNode(dockspace_id); // clear any previous layout
        dockspace_id = internal().DockBuilderAddNode(dockspace_id, dockspace_flags.getCustom().setValue(
                dockspace_flags.getValue() | ImGuiDockNodeFlagsPrivate_.DockSpace.getValue()));
        ImGuiDockNode rootNode = internal().DockBuilderGetNode(dockspace_id);
        if(rootNode == null || rootNode.isDisposed()) {
            return false;
        }
        internal().DockBuilderSetNodeSize(dockspace_id, imGuiViewport.getSize());

        int centralID = 0;

        if(layout == 0 ) {
            int rightId = splitNode(dockspace_id, ImGuiDir.Right, 0.2f, tmp01);
            int leftId = tmp01[0];
            if(rightId == 0 || leftId == 0) {
                internal().DockBuilderFinish(dockspace_id);
                return false;
            }

            int bottomId = splitNode(leftId, ImGuiDir.Down, 0.3f, tmp01);
            int topId = tmp01[0];
            if(bottomId == 0 || topId == 0) {
                internal().DockBuilderFinish(dockspace_id);
                return false;
            }
            int topLeft = splitNode(topId, ImGuiDir.Left, 0.4f, tmp01);
            centralID = tmp01[0];
            if(topLeft == 0 || centralID == 0) {
                internal().DockBuilderFinish(dockspace_id);
                return false;
            }

            int rightTopId = splitNode(rightId, ImGuiDir.Up, 0.5f, tmp01);
            int rightBottomId = tmp01[0];
            if(rightTopId == 0 || rightBottomId == 0) {
                internal().DockBuilderFinish(dockspace_id);
                return false;
            }

            int bottomLeftId = splitNode(bottomId, ImGuiDir.Left, 0.4f, tmp01);
            int bottomRightId = tmp01[0];
            if(bottomLeftId == 0 || bottomRightId == 0) {
                internal().DockBuilderFinish(dockspace_id);
                return false;
            }

            // Plug in all layout ids to window title
            internal().DockBuilderDockWindow("Game Editor", centralID);
            internal().DockBuilderDockWindow("GUI Editor", centralID);
            internal().DockBuilderDockWindow("Game Window", topLeft);
            internal().DockBuilderDockWindow("Dear ImGui Demo", bottomRightId);
            internal().DockBuilderDockWindow("Hierarchy", rightTopId);
            internal().DockBuilderDockWindow("Inspector", rightBottomId);
            internal().DockBuilderDockWindow("Assets", bottomLeftId);
        }
        else {
            int rightId = splitNode(dockspace_id, ImGuiDir.Right, 0.2f, tmp01);

            int leftId = tmp01[0];
            if(rightId == 0 || leftId == 0) {
                internal().DockBuilderFinish(dockspace_id);
                return false;
            }

            int bottomId = splitNode(leftId, ImGuiDir.Down, 0.2f, tmp01);
            int topId = tmp01[0];
            if(bottomId == 0 || topId == 0) {
                internal().DockBuilderFinish(dockspace_id);
                return false;
            }

            int leftLeftId = splitNode(topId, ImGuiDir.Left, 0.2f, tmp01);
            int middleId = tmp01[0];
            if(leftLeftId == 0 || middleId == 0) {
                internal().DockBuilderFinish(dockspace_id);
                return false;
            }

            int middleLeftId = splitNode(middleId, ImGuiDir.Left, 0.5f, tmp01);
            centralID = tmp01[0];
            if(middleLeftId == 0 || centralID == 0) {
                internal().DockBuilderFinish(dockspace_id);
                return false;
            }

            int rightTopId = splitNode(rightId, ImGuiDir.Up, 0.5f, tmp01);
            int rightBottomId = tmp01[0];
            if(rightTopId == 0 || rightBottomId == 0) {
                internal().DockBuilderFinish(dockspace_id);
                return false;
            }

            internal().DockBuilderDockWindow("Game Editor", centralID);
            internal().DockBuilderDockWindow("GUI Editor", centralID);
            internal().DockBuilderDockWindow("Game Window", middleLeftId);
            internal().DockBuilderDockWindow("Dear ImGui Demo", rightBottomId);
            internal().DockBuilderDockWindow("Hierarchy", leftLeftId);
            internal().DockBuilderDockWindow("Inspector", rightTopId);
            internal().DockBuilderDockWindow("Assets", bottomId);
        }

        ImGuiDockNode node = internal().DockBuilderGetNode(centralID);
        if(node != null && !node.isDisposed()) {
            // Select Game editor tab
            int gameEditor = internal().ImHashStr("Game Editor", 0, 0);
            int id = internal().ImHashStr("#TAB", 0, gameEditor);
            node.setSelectedTabId(id);
        }

        internal().DockBuilderFinish(dockspace_id);
        return true;
    }

    private int splitNode(int nodeId, ImGuiDir splitDir, float sizeRatio, int[] outIdAtOppositeDir) {
        if(!hasDockNode(nodeId)) {
            outIdAtOppositeDir[0] = 0;
            return 0;
        }
        outIdAtOppositeDir[0] = 0;
        return internal().DockBuilderSplitNode(nodeId, splitDir, sizeRatio, new int[1], outIdAtOppositeDir);
    }

    private boolean hasDockNode(int nodeId) {
        if(nodeId == 0) {
            return false;
        }
        ImGuiDockNode node = internal().DockBuilderGetNode(nodeId);
        return node != null && !node.isDisposed();
    }

    private void renderMenu() {
        if(imGui().BeginMainMenuBar()) {
            if(imGui().BeginMenu("File")) {
                if(imGui().MenuItem("Save")) {
                }
                if(imGui().MenuItem("Load")) {
                }
                imGui().EndMenu();
            }

            if(imGui().BeginMenu("View")) {
                if(imGui().BeginMenu("Layout")) {
                    if(imGui().MenuItem("Layout 01")) {
                        resetLayout(0);
                    }
                    if(imGui().MenuItem("Layout 02")) {
                        resetLayout(1);
                    }

                    imGui().EndMenu();
                }

                imGui().EndMenu();
            }
            imGui().EndMainMenuBar();
        }
    }
}
