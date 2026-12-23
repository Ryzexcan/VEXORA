package com.vexora;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class Ui {
    private static final Style FONT = Style.EMPTY.withFont(new Identifier("vexora", "ui"));

    public static Text t(String s) {
        return Text.literal(s).setStyle(FONT);
    }

    /** Rounded box with a vertical gradient. */
    public static void box(DrawContext c, int x, int y, int w, int h, int top, int bottom) {
        c.fill(x + 3, y, x + w - 3, y + 1, top);
        c.fill(x + 1, y + 1, x + w - 1, y + 3, top);
        c.fillGradient(x, y + 3, x + w, y + h - 3, top, bottom);
        c.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, bottom);
        c.fill(x + 3, y + h - 1, x + w - 3, y + h, bottom);
    }
}
