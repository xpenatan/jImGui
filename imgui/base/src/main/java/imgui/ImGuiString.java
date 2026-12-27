package imgui;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** NUL-terminated UTF-8 edit buffer for the InputText family. */
public final class ImGuiString {
    private byte[] bytes;

    public ImGuiString() { this(256); }

    public ImGuiString(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("Capacity must include the NUL terminator");
        bytes = new byte[capacity];
    }

    public ImGuiString(String text) {
        this();
        setValue(text);
    }

    public int getSize() { return bytes.length; }

    public byte[] bytes() { return bytes; }

    public void resizeBuffer(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("Capacity must include the NUL terminator");
        bytes = Arrays.copyOf(bytes, capacity);
        bytes[capacity - 1] = 0;
    }

    public void setValue(CharSequence value) {
        byte[] utf8 = value.toString().getBytes(StandardCharsets.UTF_8);
        if (utf8.length >= bytes.length) resizeBuffer(utf8.length + 1);
        System.arraycopy(utf8, 0, bytes, 0, utf8.length);
        bytes[utf8.length] = 0;
    }

    public String getValue() {
        int end = 0;
        while (end < bytes.length && bytes[end] != 0) end++;
        return new String(bytes, 0, end, StandardCharsets.UTF_8);
    }

    @Override
    public String toString() { return getValue(); }
}
