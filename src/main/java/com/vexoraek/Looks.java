package com.vexoraek;

import net.minecraft.client.MinecraftClient;

/** Menu colour themes and the hover-only outline. */
public class Looks {
    public static final String[] NAMES = {"Mor-Mavi", "Neon", "Beyaz", "Gri", "Siyah", "Kırmızı", "Yeşil", "Pembe", "Turuncu",
            "Camgöbeği", "Saydam"};
    private static final int[] ACCENT = {0, 0xB026FF, 0x9C9CAC, 0x8A8F99, 0x9494A0, 0xD8323F, 0x25A55A, 0xD63F96, 0xD9731A, 0x149BA8, 0x9AA0D0};
    private static final int[] PANEL = {0, 0x0E0420, 0x34343E, 0x1F2226, 0x050506, 0x1F080C, 0x07180E, 0x200A17, 0x1F1006, 0x04181B, 0x101018};

    public static int theme() {
        return Math.floorMod(Config.get("theme", 0), NAMES.length);
    }

    public static int color(int c) {
        int t = theme();
        if (t == 0) return c;
        int a = c >>> 24, rgb = c & 0xFFFFFF;
        boolean accent = rgb == ACCENT[t] || rgb != PANEL[t] && Math.max(rgb >> 16, Math.max(rgb >> 8 & 255, rgb & 255)) > 0x90;
        if (t == 10 && !accent && rgb != PANEL[t]) a = a / 2;
        return a << 24 | (accent ? ACCENT[t] : PANEL[t]);
    }

    /** Text colour for HUD items. */
    public static int text(int fallback) {
        int t = theme();
        if (t == 0) return fallback;
        return new int[]{0, 0xFFD58CFF, 0xFFFFFFFF, 0xFFC0C4CC, 0xFFE0E0E0, 0xFFFF7A84, 0xFF6FF0A0, 0xFFFF8CCB, 0xFFFFB05C,
                0xFF5CF0FF, 0xFFFFFFFF}[t];
    }

    /** No outlines at all, except a faint one under the pointer. */
    public static int border(int x, int y, int w, int h) {
        var mc = MinecraftClient.getInstance();
        if (mc.currentScreen == null) return 0;
        double mx = mc.mouse.getX() * mc.getWindow().getScaledWidth() / mc.getWindow().getWidth();
        double my = mc.mouse.getY() * mc.getWindow().getScaledHeight() / mc.getWindow().getHeight();
        if (mx < x || mx >= x + w || my < y || my >= y + h || w > 300 && h > 100) return 0;
        return 0x70000000 | (theme() == 0 ? 0x9F85FF : ACCENT[theme()]);
    }
}
