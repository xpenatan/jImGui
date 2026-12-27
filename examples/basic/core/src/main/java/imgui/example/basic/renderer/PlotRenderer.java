package imgui.example.basic.renderer;

import static imgui.ImGuiLoader.temp;
import static imgui.ImGuiLoader.imGui;
import imgui.example.renderer.ImGuiShared;

public class PlotRenderer implements UIRenderer {

    float[] floatArray;
    int values_offset = 0;
    double refresh_time = 0.0;
    int maxScale = 60;

    public PlotRenderer() {
        floatArray = new float[90];
    }

    public void render() {
        if(refresh_time == 0.0) {
            refresh_time = imGui().GetTime();
        }
        int size = floatArray.length;
        int framesPerSecond = ImGuiShared.framesPerSecond();
        float updateRate = 5f;
        while (refresh_time < imGui().GetTime()) // Create data at fixed 60 Hz rate for the demo
        {
            floatArray[values_offset] = framesPerSecond;
            values_offset = (values_offset + 1) % size;
            refresh_time += 1.0f / updateRate;
        }
        if(framesPerSecond > maxScale) {
            maxScale = framesPerSecond + 20;
        }

        String overlay = "FPS " + framesPerSecond;
        imGui().PlotLines("##Lines", floatArray, size, values_offset, overlay, 0.0f, maxScale, temp().ImVec2_1(-1, 80.0f));
    }

    @Override
    public String getName() {
        return "Plotting";
    }
}
