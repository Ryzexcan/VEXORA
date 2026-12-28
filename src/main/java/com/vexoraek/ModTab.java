package com.vexoraek;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screen.Screen;

/** Adds the pack buttons to the Fps/ModPack tab and a preview to the HUD settings. */
public class ModTab {
    private static final String[] LABELS = {"FPS ve PvP ModPack", "Kendi Paketim"};

    private static boolean onTab(Screen screen) {
        try {
            var f = screen.getClass().getDeclaredField("tab");
            f.setAccessible(true);
            return f.getInt(null) == 6;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            String name = screen.getClass().getName();
            if (name.equals("com.vexora.MenuScreen")) {
                ScreenEvents.afterRender(screen).register((s, c, mx, my, d) -> {
                    if (!onTab(s)) return;
                    for (int i = 0; i < LABELS.length; i++) {
                        int x = w / 2 - 154 + i * 158, y = h - 60;
                        boolean hot = mx >= x && mx < x + 150 && my >= y && my < y + 22;
                        Theme.box(c, x, y, 150, 22, hot ? 0xF07C3AED : 0xF0241848, hot ? 0xF03B66F5 : 0xF0182450, 0);
                        var t = Theme.t(LABELS[i]);
                        c.drawText(mc.textRenderer, t, x + (150 - mc.textRenderer.getWidth(t)) / 2, y + 7, 0xFFFFFFFF, false);
                    }
                });
                ScreenMouseEvents.allowMouseClick(screen).register((s, mx, my, button) -> {
                    if (!onTab(s) || my < h - 60 || my >= h - 38) return true;
                    for (int i = 0; i < LABELS.length; i++) {
                        int x = w / 2 - 154 + i * 158;
                        if (mx < x || mx >= x + 150) continue;
                        mc.setScreen(i == 0 ? new ModPacks(s) : new MyPack(s));
                        return false;
                    }
                    return true;
                });
            }
            if (name.equals("com.vexora.SettingsScreen")) {
                try {
                    var f = screen.getClass().getDeclaredField("module");
                    f.setAccessible(true);
                    String module = (String) f.get(screen);
                    ScreenEvents.afterRender(screen).register((s, c, mx, my, d) -> {
                        var p = com.vexora.VexoraClient.config;
                        float k = new float[]{1f, 1.25f, 1.5f, 0.75f}[number(p.getProperty(module + ".scale")) % 4];
                        int color = new int[]{0xFFC9B8FF, 0xFFFFFFFF, 0xFF6FA8FF, 0xFF6FFF9A, 0xFFFF8AD8}[number(p.getProperty(module + ".tint")) % 5];
                        var t = Theme.t(module + ": 123");
                        int tw = mc.textRenderer.getWidth(t) + 10;
                        c.drawText(mc.textRenderer, Theme.t("Oyunda görünümü"), 10, 10, 0xFFFFFFFF, false);
                        var m = c.getMatrices();
                        m.push();
                        m.translate(10, 24, 0);
                        m.scale(k, k, 1);
                        if (number(p.getProperty(module + ".bg")) == 0) c.fill(0, 0, tw, 13, 0x90120A2A);
                        c.drawText(mc.textRenderer, t, 5, 3, color, false);
                        m.pop();
                    });
                } catch (ReflectiveOperationException e) {
                    System.err.println("VEXORA onizleme yok: " + e);
                }
            }
        });
    }

    private static int number(String s) {
        try {
            return s == null ? 0 : Math.max(0, Integer.parseInt(s));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
