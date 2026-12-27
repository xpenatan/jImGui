package imgui;

import imgui.enums.ImDrawListFlags;
import imgui.enums.ImDrawFlags;
import imgui.enums.ImGuiCol;
import imgui.enums.ImGuiColorEditFlags;
import imgui.enums.ImGuiConfigFlags;
import imgui.enums.ImGuiInputTextFlags;
import imgui.enums.ImGuiItemFlags;
import imgui.enums.ImGuiListClipperFlags;
import imgui.enums.ImGuiMultiSelectFlags;
import imgui.enums.ImGuiNavRenderCursorFlags;
import imgui.enums.ImGuiSelectableFlags;
import imgui.enums.ImGuiTabBarFlags;
import imgui.enums.ImGuiTreeNodeFlags;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Method;

import static imgui.ImGuiLoader.api;
import static imgui.ImGuiLoader.imGui;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ImGuiBindingVersionTest {
    private static ImGuiContext context;

    @BeforeClass
    public static void setUpNativeLibrary() {
        context = imGui().CreateContext();
        assertNotNull(context);
    }

    @AfterClass
    public static void tearDownContext() {
        imGui().DestroyContext(context);
    }

    @Test
    public void exposesVersionString() {
        assertEquals("1.92.9b", imGui().GetVersion());
    }

    @Test
    public void roundTripsUtf8ThroughRetainedClipboardCallbacks() {
        ImGuiPlatformIO platform = imGui().GetPlatformIO();
        var registration = api().createClipboardTextFunctionRegistration();
        registration.setCallback(new ClipboardTextFunctionImpl() {
            private String contents;

            @Override
            public void onSetClipboardText(NativeString text) {
                contents = text.c_str();
            }

            @Override
            public void onGetClipboardText(NativeString result) {
                result.assign(contents);
            }
        });
        try {
            api().setClipboardTextFunction(platform, registration);
            String value = "jImGui \u00e7 \u6771\u4eac";
            imGui().SetClipboardText(value);
            assertEquals(value, imGui().GetClipboardText());
        } finally {
            api().clearClipboardTextFunction(platform);
            registration.dispose();
        }
    }

    @Test
    public void keepsIoStringsAliveAcrossNativeCalls() {
        var io = imGui().GetIO();
        String original = api().HasIniFilename(io) ? api().GetIniFilename(io) : null;
        try {
            api().SetIniFilename(io, "bindings-test.ini");
            imGui().GetVersion();
            assertEquals("bindings-test.ini", api().GetIniFilename(io));
            api().ClearIniFilename(io);
            assertFalse(api().HasIniFilename(io));
        } finally {
            if (original != null) api().SetIniFilename(io, original);
        }
    }

    @Test
    public void exposesChanged1929FlagValues() {
        assertEquals(1 << 7, ImGuiItemFlags.LiveEditOnInputText.getValue());
        assertEquals(1 << 8, ImGuiItemFlags.LiveEditOnInputScalar.getValue());
        assertEquals((1 << 7) | (1 << 8), ImGuiItemFlags.LiveEditOnInput.getValue());
        assertEquals(1 << 27, ImGuiColorEditFlags.PickerNoRotate.getValue());
        assertEquals(1 << 28, ImGuiColorEditFlags.InputRGB.getValue());
        assertEquals(1 << 29, ImGuiColorEditFlags.InputHSV.getValue());
        assertEquals(1 << 4, ImDrawListFlags.TextNoPixelSnap.getValue());
        assertEquals(0, ImGuiListClipperFlags.None.getValue());
        assertEquals(1, ImGuiListClipperFlags.NoSetTableRowCounters.getValue());
    }

    @Test
    public void roundTripsNew1929ConfigurationFields() {
        ImGuiIO io = imGui().GetIO();
        io.setMouseSingleClickDelay(0.75f);
        io.setConfigIniSettingsSaveLastUsedDate(false);
        io.setConfigIniSettingsAutoDiscardMonths(9);
        io.setConfigDebugIsDebuggerPresent(true);
        io.setConfigDebugHighlightIdConflicts(false);
        assertEquals(0.75f, io.getMouseSingleClickDelay(), 0.0f);
        assertFalse(io.getConfigIniSettingsSaveLastUsedDate());
        assertEquals(9, io.getConfigIniSettingsAutoDiscardMonths());
        assertTrue(io.getConfigDebugIsDebuggerPresent());
        assertFalse(io.getConfigDebugHighlightIdConflicts());

        ImGuiStyle style = imGui().GetStyle();
        style.setMenuItemRounding(2.0f);
        style.setSelectableRounding(3.0f);
        style.setInputTextCursorSize(4.0f);
        style.setFontSizeBase(15.0f);
        style.setTabMinWidthBase(12.0f);
        style.setTreeLinesSize(2.0f);
        style.setDockingNodeHasCloseButton(false);
        assertEquals(2.0f, style.getMenuItemRounding(), 0.0f);
        assertEquals(3.0f, style.getSelectableRounding(), 0.0f);
        assertEquals(4.0f, style.getInputTextCursorSize(), 0.0f);
        assertEquals(15.0f, style.getFontSizeBase(), 0.0f);
        assertEquals(12.0f, style.getTabMinWidthBase(), 0.0f);
        assertEquals(2.0f, style.getTreeLinesSize(), 0.0f);
        assertFalse(style.getDockingNodeHasCloseButton());

        ImGuiPlatformIO platformIO = imGui().GetPlatformIO();
        platformIO.setPlatform_SessionDate(20260726);
        platformIO.setPlatform_LocaleDecimalPoint((short) '.');
        platformIO.setRenderer_TextureMaxWidth(8192);
        platformIO.setRenderer_TextureMaxHeight(4096);
        assertEquals(20260726, platformIO.getPlatform_SessionDate());
        assertEquals((short) '.', platformIO.getPlatform_LocaleDecimalPoint());
        assertEquals(8192, platformIO.getRenderer_TextureMaxWidth());
        assertEquals(4096, platformIO.getRenderer_TextureMaxHeight());
    }

    @Test
    public void exposesSynchronizedPublicApiAndJavaSafeAdapters() throws Exception {
        ImGui.class.getMethod(
                "SetNextWindowSizeConstraints",
                ImVec2.class,
                ImVec2.class,
                ImGuiSizeCallbackFunctionRegistration.class);
        ImGui.class.getMethod(
                "Combo",
                String.class,
                int[].class,
                ImGuiStringList.class);
        ImGui.class.getMethod(
                "InputText",
                String.class,
                byte[].class,
                int.class,
                ImGuiInputTextFlags.class,
                ImGuiInputTextCallbackFunctionImpl.class);
        ImGui.class.getMethod(
                "ListBox",
                String.class,
                int[].class,
                ImGuiStringList.class);
        ImGui.class.getMethod("PlotLines", String.class, ImGuiPlotGetterImpl.class, int.class);
        ImGui.class.getMethod("SetAllocatorFunctions", long.class, long.class, long.class);
        ImGui.class.getMethod("DebugLog", String.class);
        ImDrawList.class.getMethod(
                "AddRect",
                ImVec2.class,
                ImVec2.class,
                int.class,
                float.class,
                float.class,
                ImDrawFlags.class);
        ImGuiApi.class.getMethod(
                "AddCallback",
                ImDrawList.class,
                ImDrawCallbackFunctionRegistration.class);
        ImGuiTableSortSpecsHelpers.class.getMethod(
                "GetSpec",
                ImGuiTableSortSpecs.class,
                int.class);

        assertTrue(hasClass("imgui.ImDrawListSplitter"));
        assertTrue(hasClass("imgui.ImFontGlyphRangesBuilder"));
        assertTrue(hasClass("imgui.ImGuiListClipper"));
        assertTrue(hasClass("imgui.ImGuiSelectionBasicStorage"));
        assertTrue(hasClass("imgui.ImGuiTableColumnSortSpecs"));
        assertTrue(hasClass("imgui.ImGuiPlatformMonitor"));
        assertTrue(hasClass("imgui.ImGuiTextBuffer"));
    }

    @Test
    public void roundTripsOwnedStringListsAndSelectionIteration() {
        ImGuiStringList items = api().createImGuiStringList();
        ImGuiSelectionBasicStorage selection = api().createImGuiSelectionBasicStorage();
        ImGuiSelectionBasicStorageIterator iterator = api().createImGuiSelectionBasicStorageIterator();
        try {
            assertTrue(items.Empty());
            items.Add("Alpha");
            items.Add("Beta");
            assertEquals(2, items.Size());
            items.Set(1, "Gamma");

            selection.SetItemSelected(17, true);
            selection.SetItemSelected(41, true);
            assertEquals(2, selection.getSize());
            assertTrue(iterator.Next(selection));
            assertEquals(17, iterator.GetID());
            assertTrue(iterator.Next(selection));
            assertEquals(41, iterator.GetID());
            assertFalse(iterator.Next(selection));
        } finally {
            iterator.dispose();
            selection.dispose();
            items.dispose();
        }
    }

    @Test
    public void constructsAndDisposesPublicValueTypes() {
        api().createImDrawData().dispose();
        api().createImDrawListSplitter().dispose();
        api().createImFontAtlasRect().dispose();
        api().createImFontGlyph().dispose();
        api().createImGuiTableColumnSortSpecs().dispose();
        api().createImGuiTableSortSpecs().dispose();
        api().createImTextureData().dispose();
    }

    @Test
    public void matchesChangedAndRemovedMethodSurface() throws Exception {
        assertEquals(boolean.class, ImGui.class.getMethod("OpenPopup", String.class).getReturnType());
        assertEquals(boolean.class, ImGui.class.getMethod("OpenPopupOnItemClick").getReturnType());
        assertEquals(boolean.class, ImGui.class.getMethod("ShowStyleSelector", String.class).getReturnType());
        assertEquals(boolean.class, ImGui.class.getMethod("TextLinkOpenURL", String.class).getReturnType());
        ImGui.class.getMethod("SetNavCursorVisible", boolean.class);
        ImGui.class.getMethod("GetItemClickedCountWithSingleClickDelay");
        ImDrawData.class.getMethod("getFrameCount");
        ImDrawList.class.getMethod("PushTexture", ImTextureRef.class);
        ImDrawList.class.getMethod("PopTexture");

        assertFalse(hasPublicMethod(ImGui.class, "SetColorEditOptions"));
        assertFalse(hasPublicMethod(ImGui.class, "SetWindowFontScale"));
        assertNoPublicMethods(
                ImGui.class,
                "Columns",
                "GetColumnIndex",
                "GetColumnOffset",
                "GetColumnWidth",
                "GetColumnsCount",
                "IsAnyMouseDown",
                "NextColumn",
                "SetColumnOffset",
                "SetColumnWidth");
        assertFalse(hasPublicMethod(ImDrawData.class, "getCmdListsCount"));
        assertFalse(hasPublicMethod(ImDrawList.class, "PushTextureID"));
        assertFalse(hasPublicMethod(ImDrawList.class, "PopTextureID"));
        assertFalse(hasPublicMethod(ImFontAtlas.class, "ClearInputData"));
        assertFalse(hasPublicMethod(ImFontAtlas.class, "ClearTexData"));
        assertFalse(hasPublicMethod(ImFontConfig.class, "getPixelSnapV"));
        assertFalse(hasPublicMethod(ImFontConfig.class, "setPixelSnapV"));
        assertFalse(hasPublicMethod(ImGuiStorage.class, "SetAllInt"));
        assertFalse(hasEnumConstant(ImGuiCol.class, "TabActive"));
        assertFalse(hasEnumConstant(ImGuiConfigFlags.class, "NavEnableSetMousePos"));
        assertFalse(hasEnumConstant(ImGuiMultiSelectFlags.class, "SelectOnClick"));
        assertFalse(hasEnumConstant(ImGuiSelectableFlags.class, "DontClosePopups"));
        assertFalse(hasEnumConstant(ImGuiTabBarFlags.class, "FittingPolicyResizeDown"));
        assertFalse(hasEnumConstant(ImGuiTreeNodeFlags.class, "NavLeftJumpsBackHere"));
        assertFalse(hasEnumConstant(ImGuiNavRenderCursorFlags.class, "NoRounding"));
        assertFalse(hasClass("imgui.ImColor"));
        assertFalse(hasClass("imgui.enums.ImGuiOldColumnFlags"));
    }

    private static void assertNoPublicMethods(Class<?> type, String... names) {
        for (String name : names) {
            assertFalse(type.getSimpleName() + "." + name + " must not be bound", hasPublicMethod(type, name));
        }
    }

    private static boolean hasPublicMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static <T extends Enum<T>> boolean hasEnumConstant(Class<T> type, String name) {
        try {
            Enum.valueOf(type, name);
            return true;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private static boolean hasClass(String name) {
        try {
            Class.forName(name);
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }
}
