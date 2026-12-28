package com.vexoraek;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** A small picture of what the settings being changed will look like. */
public class Preview {
    public static void draw(DrawContext c, Object[][] rows, int x, int y) {
        var font = MinecraftClient.getInstance().textRenderer;
        Theme.box(c, x, y, 160, 118, 0xF0181234, 0xF0101830, 0);
        c.drawText(font, Theme.t("Oyunda görünümü"), x + 10, y + 7, 0xFFC9B8FF, false);
        if (rows == SliderScreen.AIR) {
            c.fillGradient(x + 8, y + 22, x + 152, y + 72, filter(0xFF6FA8FF), filter(0xFFBFD8FF));
            c.fill(x + 8, y + 72, x + 152, y + 108, filter(0xFF4C9A3A));
            c.fill(x + 100, y + 48, x + 122, y + 72, filter(0xFF7A5230));
            c.fill(x + 92, y + 34, x + 130, y + 52, filter(0xFF2F7A2A));
            int tint = Config.get("fogc", 0), far = Config.get("fog", 0);
            int rgb = new int[]{0xC0D8FF, 0x3A6CFF, 0xE0303C, 0x8A3CFF, 0x35C860, 0xFF5CC0, 0xFF8A20, 0xF0F0F0, 0x08080C, 0x20E0E8}[tint];
            if (far > 0 || tint > 0) c.fillGradient(x + 8, y + 48, x + 152, y + 100, (far > 0 ? 200 - far * 12 : 110) << 24 | rgb, rgb);
        } else if (rows == SliderScreen.SLOT) {
            ItemStack[] items = {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.GOLDEN_APPLE, 8), new ItemStack(Items.ENDER_PEARL, 16), ItemStack.EMPTY};
            for (int i = 0; i < 4; i++) {
                int sx = x + 20 + i * 32;
                c.fill(sx - 2, y + 48, sx + 18, y + 68, 0xFF3A3A48);
                if (Config.get("sl_on", 0) == 1) Slots.paint(c, sx, y + 50, items[i]);
                c.drawItem(items[i], sx, y + 50);
            }
        } else if (rows == SliderScreen.ITEM) {
            c.drawItem(new ItemStack(Items.DIAMOND_SWORD), x + 52, y + 52);
            c.drawItem(new ItemStack(Items.GOLDEN_APPLE), x + 90, y + 52);
        } else if (rows == SliderScreen.THEME) {
            Theme.box(c, x + 20, y + 40, 120, 20, 0xF07C3AED, 0xF03B66F5, 0);
            Theme.box(c, x + 20, y + 68, 120, 20, 0xD0170F30, 0xD0111A3C, 0);
        } else {
            boolean live = MinecraftClient.getInstance().world != null;
            c.drawText(font, Theme.t(live ? "Elin arkada canlı görünür" : "Dünyaya girince canlı"), x + 10, y + 52, 0xFFFFFFFF, false);
        }
    }

    private static int filter(int color) {
        int n = Config.get("filter", 0);
        if (n == 0) return color;
        float[][] p = {{0.45f, 1, 1, 1}, {1.6f, 1, 1, 1}, {2.3f, 1.1f, 1, 1.2f}, {1.1f, .75f, .9f, 1.35f}, {1.1f, 1.4f, .8f, .8f},
                {1.15f, 1.2f, .8f, 1.35f}, {1.1f, .8f, 1.3f, .8f}, {1.15f, 1.35f, .85f, 1.15f}, {1.15f, 1.2f, 1.05f, .8f},
                {.95f, .85f, 1, 1.2f}, {0, 1, 1, 1}, {0, 1.25f, 1.05f, .75f}, {.8f, .6f, .65f, .95f}};
        int k = Config.get("power", 3);
        float f = k <= 3 ? k / 3f : 1 + (k - 3) * 0.2f;
        float[] s = p[n - 1];
        float r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255, grey = 0.3f * r + 0.59f * g + 0.11f * b;
        float sat = Math.max(0, 1 + (s[0] - 1) * f);
        int[] out = new int[3];
        float[] in = {r, g, b};
        for (int i = 0; i < 3; i++)
            out[i] = (int) Math.max(0, Math.min(255, (grey + (in[i] - grey) * sat) * (1 + (s[i + 1] - 1) * f)));
        return 0xFF000000 | out[0] << 16 | out[1] << 8 | out[2];
    }
}
