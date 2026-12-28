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
            if (name.equals("com.vexora.SettingsScreen")) {
                try {
                    var f = screen.getClass().getDeclaredField("module");
                    f.setAccessible(true);
                    String module = (String) f.get(screen);
                    ScreenEvents.afterRender(screen).register((s, c, mx, my, d) -> {
                        var p = Theirs.config();
                        float k = new float[]{1f, 1.25f, 1.5f, 0.75f}[number(p.getProperty(module + ".scale")) % 4];
                        int color = new int[]{0xFFC9B8FF, 0xFFFFFFFF, 0xFF6FA8FF, 0xFF6FFF9A, 0xFFFF8AD8}[number(p.getProperty(module + ".tint")) % 5];
                        var t = Theme.t(module + ": 123");
                        int tw = mc.textRenderer.getWidth(t) + 10;
                        int px = Math.max(4, w / 2 - 250);
                        Theme.box(c, px, h / 2 - 30, 112, 60, 0xF0201840, 0xF0101830, 0);
                        c.drawText(mc.textRenderer, Theme.t("Oyunda görünümü"), px + 8, h / 2 - 24, 0xFFFFFFFF, false);
                        var m = c.getMatrices();
                        m.push();
                        m.translate(px + 8, h / 2 - 4, 0);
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
