package com.vexoraek;

import net.minecraft.client.gui.DrawContext;

public class Crosshair {
    private static String made = "";

    /** Round shapes come from a smooth picture at real screen resolution. */
    private static void round(DrawContext c, int x, int y, int style, int color) {
        var mc = net.minecraft.client.MinecraftClient.getInstance();
        float g = (float) mc.getWindow().getScaleFactor();
        int radius = Config.get("cr_gap", 2) + Config.get("cr_len", 4);
        float rx = (style == 3 ? radius : Config.get("cr_rx", 7)) * g, ry = (style == 3 ? radius : Config.get("cr_ry", 4)) * g;
        float thick = Config.get("cr_th", 1) * g * 0.6f;
        int edge = Config.get("cr_out", 1);
        int edgeColor = new int[]{0, 0x000000, 0xFFFFFF, 0x8A3CFF, 0x3A6CFF}[edge];
        int size = (int) (Math.max(rx, ry) + thick + 2 * g + 2) * 2;
        var id = new net.minecraft.util.Identifier("vexora_ek", "crosshair");
        String key = style + " " + rx + " " + ry + " " + thick + " " + edge + " " + color;
        if (!key.equals(made)) {
            var image = new net.minecraft.client.texture.NativeImage(size, size, true);
            for (int px = 0; px < size; px++)
                for (int py = 0; py < size; py++) {
                    double u = px + 0.5 - size / 2.0, v = py + 0.5 - size / 2.0;
                    double q = Math.sqrt(u * u / (rx * rx) + v * v / (ry * ry));
                    double slope = Math.sqrt(u * u / (rx * rx * rx * rx) + v * v / (ry * ry * ry * ry));
                    double d = slope == 0 ? -Math.min(rx, ry) : (q - 1) * q / slope;
                    double dot = Math.hypot(u, v) - g * 0.8;
                    double core = style == 6 ? 0.5 - d : thick / 2 + 0.5 - Math.abs(d);
                    double rim = style == 6 ? 0.5 + g * 0.6 - d : thick / 2 + 0.5 + g * 0.6 - Math.abs(d);
                    if (style == 5 || Config.get("cr_dot", 0) == 1) {
                        core = Math.max(core, 0.5 - dot);
                        rim = Math.max(rim, 0.5 + g * 0.6 - dot);
                    }
                    double in = Math.max(0, Math.min(1, core)), out = edge == 0 ? 0 : Math.max(0, Math.min(1, rim));
                    double a = in + out * (1 - in);
                    if (a <= 0) continue;
                    int rgb = 0;
                    for (int s = 16; s >= 0; s -= 8)
                        rgb |= (int) (((color >> s & 255) * in + (edgeColor >> s & 255) * out * (1 - in)) / a) << s;
                    int alpha = (int) (a * (color >>> 24));
                    // NativeImage stores ABGR
                    image.setColor(px, py, alpha << 24 | (rgb & 255) << 16 | (rgb & 0xFF00) | rgb >> 16 & 255);
                }
            mc.getTextureManager().registerTexture(id, new net.minecraft.client.texture.NativeImageBackedTexture(image));
            made = key;
        }
        var m = c.getMatrices();
        m.push();
        m.translate(x + 0.5f, y + 0.5f, 0);
        m.scale(1 / g, 1 / g, 1);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        c.drawTexture(id, -size / 2, -size / 2, 0, 0, size, size, size, size);
        m.pop();
    }

    public static void draw(DrawContext c, int x, int y) {
        int color = Config.get("cr_a", 10) * 255 / 10 << 24 | Config.get("cr_r", 170) << 16 | Config.get("cr_g", 90) << 8 | Config.get("cr_b", 255);
        int style = Config.get("cr_style", 0);
        if (style >= 3 && style <= 6) {
            round(c, x, y, style, color);
            return;
        }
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
