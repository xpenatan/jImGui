package imgui.example.textedit;

import static imgui.ImGuiLoader.api;
import static imgui.ImGuiLoader.temp;
import static imgui.ImGuiLoader.imGui;
import imgui.example.renderer.ImGuiRenderer;
import imgui.enums.ImGuiCond;
import imgui.extension.textedit.TextEditor;
import imgui.extension.textedit.TextEditorLanguage;

public class TextEditExample extends ImGuiRenderer {

    private TextEditor editor;

    private long[] outLine;
    private long[] outColumn;

    @Override
    public void show() {
        super.show();

        outLine = new long[1];
        outColumn = new long[1];

        editor = imgui.extension.textedit.TextEditLoader.api().createTextEditor();
        editor.SetLanguage(TextEditorLanguage.Lua);

        String code = "\n" +
                "function onCreate()\n" +
                "\n" +
                "end\n" +
                "\n\n" +
                "function onRender(delta)\n" +
                "\n" +
                "end\n";
        editor.SetText(code);
    }

    @Override
    public void renderImGui() {
        editor.GetCurrentCursorPosition(outLine, outColumn);

        imGui().SetNextWindowSize(temp().ImVec2_1(900, 600), ImGuiCond.Once);
        imGui().Begin("Editor");

        String text = "\t" + (outLine[0] + 1) + "/" + (outColumn[0] + 1) + " " + editor.GetLineCount() + " | " + (editor.CanUndo() ? "*" : " ") + " | " + editor.GetLanguageName();
        imGui().Text(text);

        var size = imGui().GetContentRegionAvail();
        editor.Render("Title", size);
        size.dispose();
        imGui().End();
    }

    @Override
    public void dispose() {
        if (editor != null) editor.dispose();
        super.dispose();
    }
}
