package imgui.example.basic.renderer;

import static imgui.ImGuiLoader.internal;
import static imgui.ImGuiLoader.imGui;
import imgui.enums.ImGuiDataType;
import imgui.enums.ImGuiInputTextFlags;
import imgui.enums.ImGuiMouseButton;
import imgui.enums.ImGuiSliderFlags;
import imgui.ImGuiString;
import imgui.ImGuiWindow;

public class EditTextRenderer implements UIRenderer {

    private final float[] imguiFloat1 = new float[1];
    private final float[] imguiFloat2 = new float[2];
    private final float[] imguiFloat3 = new float[3];
    private final float[] imguiFloat4 = new float[4];

    private final ImGuiString imguiString1 = new ImGuiString();
    private final ImGuiString imguiString2 = new ImGuiString();

    public String value = "";

    public EditTextRenderer() {
    }

    boolean flag = false;

    public void render() {

        String format = "%.3f";


        int id = 93123;
        ImGuiWindow window = internal().GetCurrentWindow();
        imGui().Text("Click Drag");
        if(imGui().IsItemClicked(ImGuiMouseButton.Left)) {
            flag = true;
            System.out.println("Item Clicked");
        }
        if(flag && imGui().IsMouseReleased(ImGuiMouseButton.Left)) {
            System.out.println("Mouse Released");
            flag = false;
        }
        if(flag) {
            internal().SetActiveID(id, window);
        }
        ImGuiSliderFlags flags = ImGuiSliderFlags.None;
        if(internal().DragFloatBehavior(id, ImGuiDataType.Float, imguiFloat1, 0.1f, 0L, 0L, format, flags)) {
            System.out.println("Dragging");
        }

        imGui().DragFloat("TestFloat", imguiFloat1);
        imGui().DragFloat2("TestFloat2", imguiFloat2);
        imGui().DragFloat3("TestFloat3", imguiFloat3);
        imGui().DragFloat4("TestFloat4", imguiFloat4, 0.01f, -2, 2);

        if(imGui().InputText("TestString1", imguiString1.bytes(), imguiString1.getSize())) {
            String value = imguiString1.getValue();
            System.out.println("value 1: " + value);
        }
        imguiString2.setValue(value);
        if(imGui().InputText("TestString2", imguiString2.bytes(), imguiString2.getSize(), ImGuiInputTextFlags.EnterReturnsTrue)) {
            value = imguiString2.getValue();
            System.out.println("value 2: " + value);
        }

    }

    @Override
    public String getName() {
        return "EditText";
    }
}
