package imgui.example.basic.renderer;

import static imgui.ImGuiLoader.imGui;


public class ModalRenderer implements UIRenderer {

    public ModalRenderer() {
    }

    @Override
    public void render() {
        if(imGui().Button("Show Modal")) {
            imGui().OpenPopup("Modal");
        }

        if(imGui().BeginPopupModal("Modal")) {
            imGui().Text("Hello text");

            if(imGui().Button("Close")) {
                imGui().CloseCurrentPopup();
            }
            imGui().EndPopup();
        }
    }

    @Override
    public String getName() {
        return "Modal";
    }
}