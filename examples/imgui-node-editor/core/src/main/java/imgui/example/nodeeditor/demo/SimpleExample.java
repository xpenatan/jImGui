package imgui.example.nodeeditor.demo;

import static imgui.extension.nodeeditor.NodeEditorLoader.nodeEditor;
import static imgui.ImGuiLoader.temp;
import static imgui.ImGuiLoader.imGui;
import imgui.extension.nodeeditor.PinKind;

public class SimpleExample {

    public static void render(long editorContext) {
        nodeEditor().SetCurrentEditor(editorContext);

        nodeEditor().Begin("My Editor", temp().ImVec2_1(0, 0));

        int uniqueId = 1;
        {
            nodeEditor().BeginNode(uniqueId++);
            imGui().Text("Node A");
            {
                nodeEditor().BeginPin(uniqueId++, PinKind.Input);
                imGui().Text("-> In");
                nodeEditor().EndPin();
            }

            imGui().SameLine();

            {
                nodeEditor().BeginPin(uniqueId++, PinKind.Output);
                imGui().Text("-> Out");
                nodeEditor().EndPin();
            }
            nodeEditor().EndNode();
        }

        nodeEditor().End();
        nodeEditor().SetCurrentEditor(0L);
    }
}
