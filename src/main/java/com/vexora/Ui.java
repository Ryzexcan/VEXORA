package com.vexora;

import com.vexora.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class Ui {
    private static final Style FONT = Style.EMPTY.withFont(new Identifier("vexora", "ui"));

    public static Text t(String s) {
        return Text.literal(s).setStyle(FONT);
    }

    public static void logo(DrawContext c, int x, int y, int size, float r, float g, float b, float alpha) {
        int n = com.vexoraek.Looks.neon(0);
        r *= (n >> 16 & 255) / 255f;
        g *= (n >> 8 & 255) / 255f;
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        c.setShaderColor(r, g, b, alpha);
        c.drawTexture(new Identifier("vexora", "textures/logo.png"), x, y, size, size, 0, 0, 256, 256, 256, 256);
        c.setShaderColor(1, 1, 1, 1);
    }

    /** Rounded box with a vertical gradient. */
    public static void box(DrawContext c, int x, int y, int w, int h, int top, int bottom) {
        top = com.vexoraek.Looks.color(top);
        bottom = com.vexoraek.Looks.color(bottom);
        c.fill(x + 3, y, x + w - 3, y + 1, top);
        c.fill(x + 1, y + 1, x + w - 1, y + 3, top);
        c.fillGradient(x, y + 3, x + w, y + h - 3, top, bottom);
        c.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, bottom);
        c.fill(x + 3, y + h - 1, x + w - 3, y + h, bottom);
    }
}
