package imgui.example.nodeeditor.demo;

import static imgui.extension.nodeeditor.NodeEditorLoader.nodeEditor;
import static imgui.ImGuiLoader.temp;
import static imgui.ImGuiLoader.imGui;
import imgui.example.nodeeditor.blueprint.BlueprintNodeBuilder;
import imgui.example.nodeeditor.blueprint.Drawing;
import imgui.example.nodeeditor.blueprint.ExampleVec2;
import imgui.example.renderer.ImGuiShared;
import imgui.extension.nodeeditor.PinKind;

import java.util.ArrayList;
import java.util.List;

public class BlueprintExample {

    public static String MENU_CREATE_NODE = "Create New Node";

    private List<Node> nodes = new ArrayList<>();
    private List<Link> links = new ArrayList<>();

    private int nextId = 1;

    BlueprintNodeBuilder builder;

    public BlueprintExample() {


        builder = new BlueprintNodeBuilder(0, 1, 1);
    }

    public void render(long editorContext) {
        nodeEditor().SetCurrentEditor(editorContext);
        nodeEditor().Begin("Node editor");
        {
            for(Node node : nodes) {
                if(node.type != NodeType.Blueprint && node.type != NodeType.Simple)
                    continue;

                boolean isSimple = node.type == NodeType.Simple;

                boolean hasOutputDelegates = false;
                for(Pin output : node.outputs) {
                    if(output.type == PinType.Delegate) {
                        hasOutputDelegates = true;
                    }
                }
                builder.Begin(node.id);

                if(!isSimple) {
                    builder.Header(node.color);

                    imGui().TextUnformatted(node.name);
                    imGui().Dummy(temp().ImVec2_1(0, 28));

                    if(hasOutputDelegates) {
//                        ImGui::BeginVertical ("delegates", ImVec2(0, 28));
//                        ImGui::Spring (1, 0);
//                        for(auto & output :node.Outputs)
//                        {
//                            if(output.Type != PinType::Delegate)
//                                continue;
//
//                            auto alpha = ImGui::GetStyle ().Alpha;
//                            if(newLinkPin && !CanCreateLink(newLinkPin, & output) && &output != newLinkPin)
//                            alpha = alpha * (48.0f / 255.0f);
//
//                            ed::BeginPin (output.ID, ed::PinKind::Output);
//                            ed::PinPivotAlignment (ImVec2(1.0f, 0.5f));
//                            ed::PinPivotSize (ImVec2(0, 0));
//                            ImGui::BeginHorizontal (output.ID.AsPointer());
//                            ImGui::PushStyleVar (ImGuiStyleVar_Alpha, alpha);
//                            if(!output.Name.empty()) {
//                                ImGui::TextUnformatted (output.Name.c_str());
//                                ImGui::Spring (0);
//                            }
//                            DrawPinIcon(output, IsPinLinked(output.ID), (int)(alpha * 255));
//                            ImGui::Spring (0, ImGui::GetStyle ().ItemSpacing.x / 2);
//                            ImGui::EndHorizontal ();
//                            ImGui::PopStyleVar ();
//                            ed::EndPin ();
//
//                            //DrawItemRect(ImColor(255, 0, 0));
//                        }
//                        ImGui::Spring (1, 0);
//                        ImGui::EndVertical ();
//                        ImGui::Spring (0, ImGui::GetStyle ().ItemSpacing.x / 2);
                    }
                    else {

                    }
                    builder.EndHeader();
                }

                for(Pin input : node.inputs) {
//                    float alpha = imGui().GetStyle().getAlpha();
//                    if (newLinkPin && !CanCreateLink(newLinkPin, &input) && &input != newLinkPin) {
//                        alpha = alpha * (48.0f / 255.0f);
//                    }

                    builder.Input(input.id);
//                    imGui().PushStyleVar(ImGuiStyleVar_Alpha, alpha);
//                    DrawPinIcon(input, IsPinLinked(input.ID), (int)(alpha * 255));
//                    ImGui::Spring (0);
                    if(!input.name.isEmpty()) {
                        imGui().TextUnformatted(input.name);
//                        ImGui::Spring(0);
                    }
                    if(input.type == PinType.Bool) {
                        imGui().Button("Hello");
//                        ImGui::Spring(0);
                    }
                    imGui().PopStyleVar();
                    builder.EndInput();
                }

                builder.End();
            }

            for(Node node : nodes) {
                if(node.type != NodeType.Tree)
                    continue;
            }

            for(Node node : nodes) {
                if(node.type != NodeType.Houdini)
                    continue;
            }

            for(Node node : nodes) {
                if(node.type != NodeType.Comment)
                    continue;
            }



            nodeEditor().Suspend();
            if(nodeEditor().ShowBackgroundContextMenu()) {
                imGui().OpenPopup(MENU_CREATE_NODE);
            }
            nodeEditor().Resume();

            nodeEditor().Suspend();
//            renderCreateNodeMenu(mouseX, mouseY);
            nodeEditor().Resume();
        }
        nodeEditor().End();
        nodeEditor().SetCurrentEditor(0);
    }

    void DrawPinIcon(Pin pin, boolean connected, int alpha) {
        Drawing.IconType iconType;
        int color = GetIconColor(pin.type, alpha);
        switch(pin.type) {
            case Flow:
                iconType = Drawing.IconType.Flow;
                break;
            case Bool:
                iconType = Drawing.IconType.Circle;
                break;
            case Int:
                iconType = Drawing.IconType.Circle;
                break;
            case Float:
                iconType = Drawing.IconType.Circle;
                break;
            case String:
                iconType = Drawing.IconType.Circle;
                break;
            case Object:
                iconType = Drawing.IconType.Circle;
                break;
            case Function:
                iconType = Drawing.IconType.Circle;
                break;
            case Delegate:
                iconType = Drawing.IconType.Square;
                break;
            default:
                return;
        }

//        ax::Widgets::Icon(ImVec2(static_cast < float>(m_PinIconSize), static_cast < float>(m_PinIconSize)),
//        iconType, connected, color, ImColor(32, 32, 32, alpha));
    }

    int GetIconColor(PinType type, int alpha)
    {
        switch (type) {
            default:
            case Flow:     return ImGuiShared.rgba(255, 255, 255, alpha);
            case Bool:     return ImGuiShared.rgba(220,  48,  48, alpha);
            case Int:      return ImGuiShared.rgba( 68, 201, 156, alpha);
            case Float:    return ImGuiShared.rgba(147, 226,  74, alpha);
            case String:   return ImGuiShared.rgba(124,  21, 153, alpha);
            case Object:   return ImGuiShared.rgba( 51, 150, 215, alpha);
            case Function: return ImGuiShared.rgba(218,   0, 183, alpha);
            case Delegate: return ImGuiShared.rgba(255,  48,  48, alpha);
        }
    }

    public Node SpawnInputActionNode() {
        Node node = new Node(GetNextId(), "InputAction Fire", ImGuiShared.rgba(255, 128, 128, 255));
        nodes.add(node);
        node.outputs.add(new Pin(GetNextId(), "", PinType.Delegate));
        node.outputs.add(new Pin(GetNextId(), "Pressed", PinType.Flow));
        node.outputs.add(new Pin(GetNextId(), "Released", PinType.Flow));
        BuildNode(node);
        return node;
    }

    private void renderCreateNodeMenu(float mouseX, float mouseY) {
        if(imGui().BeginPopup(MENU_CREATE_NODE)) {
            Node node = null;

            if(imGui().MenuItem("Input Action")) {
                node = SpawnInputActionNode();
            }

            if(node != null) {
                BuildNodes();
                nodeEditor().SetNodePosition(node.id, temp().ImVec2_1(mouseX, mouseY));
            }

            imGui().EndPopup();
        }
    }

    void BuildNodes() {
        for(Node node : nodes) {
            BuildNode(node);
        }
    }

    void BuildNode(Node node) {
        for(Pin input : node.inputs) {
            input.node = node;
            input.kind = PinKind.Input;
        }

        for(Pin output : node.outputs) {
            output.node = node;
            output.kind = PinKind.Output;
        }
    }

    private int GetNextId() {
        return nextId++;
    }

    public static class Node {
        public int id;
        public String name;
        public List<Pin> inputs = new ArrayList<>();
        public List<Pin> outputs = new ArrayList<>();
        public int color = ImGuiShared.rgba(255, 255, 255, 255);
        public NodeType type = NodeType.Blueprint;
        public ExampleVec2 size = new ExampleVec2(0, 0);

        public Node() {
        }

        public Node(int nodeID, String name, int color) {
            this.id = nodeID;
            this.name = name;
            this.color = color;
        }
    }

    public static class Link {
        public int id;
        public int startPinID;
        public int endPinID;
        public int color = ImGuiShared.rgba(255, 255, 255, 255);
    }

    public static class Pin {
        public int id;
        public Node node;
        public String name = "";
        public PinType type;
        public PinKind kind;

        public Pin() {
        }

        public Pin(int pinID, String name, PinType type) {
            this.id = pinID;
            this.name = name;
            this.type = type;
        }
    }

    public enum NodeType {
        Blueprint,
        Simple,
        Tree,
        Comment,
        Houdini
    }

    public enum PinType {
        Flow,
        Bool,
        Int,
        Float,
        String,
        Object,
        Function,
        Delegate,
    }


}
