// Adapted for jParser 2 from libFDX/fdx-imgui at f80d03c (Apache-2.0).
package imgui.fdx;

import imgui.ImDrawData;
import io.github.libfdx.core.Disposable;

public interface FdxImGuiRenderer extends Disposable {
    void initialize(FdxImGuiRendererContext context);

    void render(ImDrawData drawData);
}
