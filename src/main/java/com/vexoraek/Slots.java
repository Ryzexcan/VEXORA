package com.vexoraek;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class Slots {
    public static void paint(DrawContext c, int x, int y, ItemStack stack) {
        if (stack.isEmpty() && Config.get("sl_empty", 0) == 0) return;
        int color = Config.get("sl_a", 4) * 20 << 24 | Config.get("sl_r", 140) << 16 | Config.get("sl_g", 80) << 8 | Config.get("sl_b", 255);
        c.fill(x + 1, y, x + 15, y + 16, color);
        c.fill(x, y + 1, x + 1, y + 15, color);
        c.fill(x + 15, y + 1, x + 16, y + 15, color);
    }
}
