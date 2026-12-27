package imgui.example.basic.renderer;

import static imgui.ImGuiLoader.imGui;
import imgui.enums.ImGuiTableColumnFlags;
import imgui.enums.ImGuiTableFlags;

public class TableRenderer implements UIRenderer {

    public TableRenderer() {
    }

    public void render() {
        ImGuiTableFlags flags1 = ImGuiTableFlags.Borders;
        if (imGui().BeginTable("table1", 3, flags1))
        {
            // We could also set ImGuiTableFlags_SizingFixedFit on the table and all columns will default to ImGuiTableColumnFlags_WidthFixed.
            imGui().TableSetupColumn("one", ImGuiTableColumnFlags.WidthStretch, 0.1f); // Default to 100.0f
            imGui().TableSetupColumn("two", ImGuiTableColumnFlags.WidthStretch, 0.4f); // Default to 200.0f
            imGui().TableSetupColumn("three", ImGuiTableColumnFlags.WidthStretch);       // Default to auto
            imGui().TableHeadersRow();
            for (int row = 0; row < 4; row++)
            {
                imGui().TableNextRow();
                for (int column = 0; column < 3; column++)
                {
                    imGui().TableSetColumnIndex(column);
                    if (row == 0)
                        imGui().Text("(w: %5.1f)");
                    else
                        imGui().Text("Hello %d,%d");
                }
            }
            imGui().EndTable();
        }
    }

    @Override
    public String getName() {
        return "Table";
    }
}
