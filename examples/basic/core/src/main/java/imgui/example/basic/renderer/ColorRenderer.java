package imgui.example.basic.renderer;

import static imgui.ImGuiLoader.imGui;



public class ColorRenderer implements UIRenderer {

    private final float[] color3 = new float[3];
    private final float[] color4 = new float[4];

    public ColorRenderer() {
    }

    @Override
    public void render() {

        if(imGui().ColorEdit3("color 01", color3)) {
            float r = color3[0];
            float g = color3[1];
            float b = color3[2];
            System.out.println("Red: " + r + " Green: " + g + " Blue: " + b);
        }

        if(imGui().ColorEdit4("color 02", color4)) {
            float r = color3[0];
            float g = color4[1];
            float b = color4[2];
            float a = color4[3];
            System.out.println("Red: " + r + " Green: " + g + " Blue: " + b + " Alpha: " + a);
        }
    }

    @Override
    public String getName() {
        return "Color";
    }
}
