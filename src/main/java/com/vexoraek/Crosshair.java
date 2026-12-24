package com.vexoraek;

import net.minecraft.client.gui.DrawContext;

public class Crosshair {
    public static void draw(DrawContext c, int x, int y) {
        int color = Config.get("cr_a", 10) * 255 / 10 << 24 | Config.get("cr_r", 170) << 16 | Config.get("cr_g", 90) << 8 | Config.get("cr_b", 255);
        if (Config.get("cr_out", 1) > 0)
            shape(c, x, y, new int[]{0, 0xFF000000, 0xFFFFFFFF, 0xFF8A3CFF, 0xFF3A6CFF}[Config.get("cr_out", 1)], 1);
        shape(c, x, y, color, 0);
    }

    private static void shape(DrawContext c, int x, int y, int color, int grow) {
        int len = Config.get("cr_len", 4), gap = Config.get("cr_gap", 2), t = Config.get("cr_th", 1);
        int a = -(t / 2), b = a + t;
        int style = Config.get("cr_style", 0);
        if (style == 1 || Config.get("cr_dot", 0) == 1) box(c, x + a, y + a, x + b, y + b, color, grow);
        if (style == 0) {
            box(c, x - gap - len, y + a, x - gap, y + b, color, grow);
            box(c, x + gap + 1, y + a, x + gap + 1 + len, y + b, color, grow);
            box(c, x + a, y - gap - len, x + b, y - gap, color, grow);
            box(c, x + a, y + gap + 1, x + b, y + gap + 1 + len, color, grow);
        } else if (style == 2) {
            int r = gap + len;
            box(c, x - r, y - r, x + r + 1, y - r + t, color, grow);
            box(c, x - r, y + r + 1 - t, x + r + 1, y + r + 1, color, grow);
            box(c, x - r, y - r, x - r + t, y + r + 1, color, grow);
            box(c, x + r + 1 - t, y - r, x + r + 1, y + r + 1, color, grow);
        } else if (style == 4 || style == 5) {
            // oval ring; style 5 adds a centre dot
            int rx = Config.get("cr_rx", 7), ry = Config.get("cr_ry", 4);
            for (int deg = 0; deg < 360; deg += 3) {
                int px = x + (int) Math.round(Math.cos(Math.toRadians(deg)) * rx);
                int py = y + (int) Math.round(Math.sin(Math.toRadians(deg)) * ry);
                box(c, px + a, py + a, px + b, py + b, color, grow);
            }
            if (style == 5) box(c, x + a, y + a, x + b, y + b, color, grow);
        } else if (style == 6) {
            int rx = Config.get("cr_rx", 7), ry = Config.get("cr_ry", 4);
            for (int row = -ry; row <= ry; row++) {
                int half = (int) Math.round(rx * Math.sqrt(1 - row * row / (double) (ry * ry + 1)));
                box(c, x - half, y + row, x + half + 1, y + row + 1, color, grow);
            }
        } else if (style == 7) {
            for (int i = 0; i < len; i++) {
                box(c, x - i + a, y + i + a, x - i + b, y + i + b, color, grow);
                box(c, x + i + a, y + i + a, x + i + b, y + i + b, color, grow);
            }
        } else if (style == 8) {
            for (int i = gap; i < gap + len; i++)
                for (int sx = -1; sx <= 1; sx += 2)
                    for (int sy = -1; sy <= 1; sy += 2)
                        box(c, x + sx * i + a, y + sy * i + a, x + sx * i + b, y + sy * i + b, color, grow);
        } else if (style == 3) {
            int r = gap + len;
            for (int deg = 0; deg < 360; deg += 6) {
                int px = x + (int) Math.round(Math.cos(Math.toRadians(deg)) * r);
                int py = y + (int) Math.round(Math.sin(Math.toRadians(deg)) * r);
                box(c, px + a, py + a, px + b, py + b, color, grow);
            }
        }
    }

    private static void box(DrawContext c, int x1, int y1, int x2, int y2, int color, int grow) {
        c.fill(x1 - grow, y1 - grow, x2 + grow, y2 + grow, color);
    }
}
