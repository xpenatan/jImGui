package imgui.example.basic.renderer;

import static imgui.ImGuiLoader.api;
import static imgui.ImGuiLoader.imGui;
import imgui.ImGuiPayload;
import imgui.ImGuiString;

public class DragAndDropRenderer implements UIRenderer {

    private ImGuiString imString = new ImGuiString();

    public DragAndDropRenderer() {
    }

    @Override
    public void render() {
        imGui().InputText("##test", imString.bytes(), imString.getSize());

        if(imGui().BeginDragDropSource()) {
            api().SetIntPayload("DRAG_ENTITY_ID", 3);
            imGui().Text("Dragging: " + "entityName");
            imGui().EndDragDropSource();
        }

        imGui().Text("Drag here");
        if(imGui().BeginDragDropTarget()) {
            ImGuiPayload dragDropPayload = imGui().AcceptDragDropPayload("DRAG_ENTITY_ID");
            if(dragDropPayload != null) {
                System.out.println("dragDropPayload");
                int data1 = api().ReadIntPayload(dragDropPayload);
                System.out.println("Value: " + data1);
            }
            imGui().EndDragDropTarget();
        }
    }

    @Override
    public String getName() {
        return "Drag&Drop";
    }
}