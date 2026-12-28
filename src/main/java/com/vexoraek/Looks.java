package com.vexoraek;

import net.minecraft.client.MinecraftClient;

/** Menu colour themes and the hover-only outline. */
public class Looks {
    public static final String[] NAMES = {"Mor-Mavi", "Neon", "Beyaz", "Gri", "Siyah", "Kırmızı", "Yeşil", "Pembe", "Turuncu",
            "Camgöbeği", "Saydam", "Altın", "Buz", "Lacivert", "Neon Pembe", "Özel"};
    private static final int[] ACCENT = {0, 0xB026FF, 0x9C9CAC, 0x8A8F99, 0x9494A0, 0xD8323F, 0x25A55A, 0xD63F96, 0xD9731A, 0x149BA8, 0x9AA0D0, 0xD8A520, 0x58B8E8, 0x2F4FD0, 0xFF1FA8, 0};
    public static final int CUSTOM = 15;
    private static final int[] PANEL = {0, 0x0E0420, 0x34343E, 0x1F2226, 0x050506, 0x1F080C, 0x07180E, 0x200A17, 0x1F1006, 0x04181B, 0x101018, 0x1C1504, 0x0A1A24, 0x070B22, 0x22041A, 0};

    public static int accent(int t) {
        if (t != CUSTOM) return ACCENT[t];
        int rgb = Config.get("th_r", 140) << 16 | Config.get("th_g", 80) << 8 | Config.get("th_b", 255);
        return rgb;
    }

    private static int panel(int t) {
        if (t != CUSTOM) return PANEL[t];
        int a = accent(t);
        return (a >> 16 & 255) / 9 << 16 | (a >> 8 & 255) / 9 << 8 | (a & 255) / 9;
    }

    /** Moving purple to blue light used by the logo and the name. */
    public static int neon(float offset) {
        double k = (Math.sin(System.currentTimeMillis() / 700.0 + offset) + 1) / 2;
        return (int) (210 - 140 * k) << 16 | (int) (100 + 50 * k) << 8 | 255;
    }

    public static int theme() {
        return Math.floorMod(Config.get("theme", 0), NAMES.length);
    }

    public static int color(int c) {
        int t = theme();
        if (t == 0) return c;
        int a = c >>> 24, rgb = c & 0xFFFFFF;
        int main = accent(t), back = panel(t);
        boolean accent = rgb == main || rgb != back && Math.max(rgb >> 16, Math.max(rgb >> 8 & 255, rgb & 255)) > 0x90;
        if (!accent && rgb != back) a = t == 10 ? a / 2 : a * Config.get("th_a", 10) / 10;
        return a << 24 | (accent ? main : back);
    }

    /** Text colour for HUD items. */
    public static int text(int fallback) {
        int t = theme();
        if (t == 0) return fallback;
        if (t > 10) return 0xFF000000 | accent(t) | 0x404040;
        return new int[]{0, 0xFFD58CFF, 0xFFFFFFFF, 0xFFC0C4CC, 0xFFE0E0E0, 0xFFFF7A84, 0xFF6FF0A0, 0xFFFF8CCB, 0xFFFFB05C,
                0xFF5CF0FF, 0xFFFFFFFF}[t];
    }

    /** A neon outline on everything, brighter under the pointer. */
    public static int border(int x, int y, int w, int h) {
        var mc = MinecraftClient.getInstance();
        if (mc.currentScreen == null) return 0;
        double mx = mc.mouse.getX() * mc.getWindow().getScaledWidth() / mc.getWindow().getWidth();
        double my = mc.mouse.getY() * mc.getWindow().getScaledHeight() / mc.getWindow().getHeight();
        boolean hot = mx >= x && mx < x + w && my >= y && my < y + h && !(w > 300 && h > 100);
        int rgb = theme() == 0 ? neon((x + y) * 0.01f) : accent(theme());
        return (hot ? 0xF0000000 : 0x8C000000) | rgb;
    }
}
