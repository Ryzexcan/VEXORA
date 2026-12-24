package com.vexoraek;

import net.minecraft.client.MinecraftClient;
import com.vexora.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** The look of the main VEXORA menus, shared by the extra screens. */
public class Theme {
    public static Text t(String s) {
        return Text.literal(s).setStyle(Style.EMPTY.withFont(new Identifier("vexora", "ui")));
    }

    public static void box(DrawContext c, int x, int y, int w, int h, int top, int bottom, int border) {
        c.fillGradient(x, y + 1, x + w, y + h - 1, Looks.color(top), Looks.color(bottom));
        c.fill(x + 1, y, x + w - 1, y + 1, Looks.color(top));
        c.fill(x + 1, y + h - 1, x + w - 1, y + h, Looks.color(bottom));
    }

    public static void panel(DrawContext c, int x, int y, int w, int h, String title) {
        box(c, x, y, w, h, 0xE8100B22, 0xE80C1028, 0x806C5BD0);
        var font = MinecraftClient.getInstance().textRenderer;
        c.drawText(font, t(title), x + (w - font.getWidth(t(title))) / 2, y + 8, 0xFFC9B8FF, false);
    }
}
