package imgui.example.nodeeditor;

import static imgui.ImGuiLoader.api;
import static imgui.extension.nodeeditor.NodeEditorLoader.nodeEditor;
import imgui.extension.nodeeditor.NativeString;
import imgui.example.nodeeditor.demo.BlueprintExample;
import imgui.example.nodeeditor.demo.SimpleExample;
import imgui.example.renderer.ImGuiRenderer;
import imgui.extension.nodeeditor.LoadSaveSettingsListenerImpl;
import imgui.extension.nodeeditor.LoadSaveSettingsListenerRegistration;
import imgui.extension.nodeeditor.NodeEditorLoader;
import imgui.extension.nodeeditor.SaveReasonFlags;

public class NodeEditorExample extends ImGuiRenderer {

    private long editorContext;
    private LoadSaveSettingsListenerRegistration listener;

    private BlueprintExample blueprintExample;

    @Override
    public void show() {
        super.show();
        listener = NodeEditorLoader.api().createLoadSaveSettingsListenerRegistration();
        listener.setCallback(new LoadSaveSettingsListenerImpl() {
            @Override
            public void onLoad(NativeString data) {
            }

            @Override
            public boolean onSave(NativeString data, SaveReasonFlags reason) {
                return true;
            }
        });

        editorContext = nodeEditor().CreateEditor(listener);
        blueprintExample = new BlueprintExample();
    }

    @Override
    public void renderImGui() {
        SimpleExample.render(editorContext);
//        blueprintExample.render(editorContext);
    }

    @Override
    public void dispose() {
        super.dispose();

        nodeEditor().DestroyEditor(editorContext);
        listener.close();
    }
}
