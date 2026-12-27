// Adapted for jParser 2 from libFDX/fdx-imgui at f80d03c (Apache-2.0).
package imgui.fdx;

public final class FdxImGuiRenderers {
    private FdxImGuiRenderers() {
    }

    public static FdxImGuiRenderer auto() {
        return new FdxImGuiGraphicsRenderer();
    }
}
