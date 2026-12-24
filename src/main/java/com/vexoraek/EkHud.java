package com.vexoraek;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class EkHud {
    public static final String[][] ITEMS = {{"play", "Oyun Süresi"}, {"watch", "Kronometre"}, {"tps", "TPS"},
            {"pack", "Paket Göstergesi"}, {"sys", "Sistem Bilgisi"}, {"mouse", "Fare Tuşları"}, {"item", "Eşya Bilgisi"},
            {"sat", "Doygunluk"}};
    private static final long START = System.currentTimeMillis();
    public static long watchStart, watchSaved, lastTime, lastAt;
    public static float tps = 20;
    public static boolean drawingTheirs;

    public static boolean on(String id) {
        return Config.get("hud_" + id, 0) == 1;
    }

    public static int x(int i) {
        return Config.get("hudx_" + ITEMS[i][0], 130);
    }

    public static int y(int i) {
        return Config.get("hudy_" + ITEMS[i][0], 6 + i * 15);
    }

    private static String time(long ms) {
        long s = ms / 1000;
        return String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
    }

    public static String text(String id) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var me = mc.player;
        switch (id) {
            case "play": return "Süre: " + time(System.currentTimeMillis() - START);
            case "watch": return "Kronometre: " + time(watchSaved + (watchStart == 0 ? 0 : System.currentTimeMillis() - watchStart));
            case "tps": return String.format("TPS: %.1f", tps);
            case "pack": {
                String last = "Varsayılan";
                for (var p : mc.getResourcePackManager().getEnabledProfiles()) last = p.getDisplayName().getString();
                return "Paket: " + last;
            }
            case "sys": {
                Runtime r = Runtime.getRuntime();
                return "Bellek %" + (r.totalMemory() - r.freeMemory()) * 100 / r.maxMemory() + "  Çekirdek " + r.availableProcessors();
            }
            case "mouse": return (mc.options.attackKey.isPressed() ? "[SOL]" : " sol ") + "  "
                    + (mc.options.useKey.isPressed() ? "[SAĞ]" : " sağ ");
            case "item": {
                ItemStack s = me.getMainHandStack();
                if (s.isEmpty()) return "Eşya: -";
                return s.getName().getString() + (s.isDamageable() ? "  " + (s.getMaxDamage() - s.getDamage()) + "/" + s.getMaxDamage()
                        : " x" + s.getCount());
            }
            default: return String.format("Doygunluk: %.1f", me.getHungerManager().getSaturationLevel());
        }
    }

    public static void render(DrawContext c, boolean editing) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        for (int i = 0; i < ITEMS.length; i++) {
            if (!on(ITEMS[i][0])) continue;
            String t = text(ITEMS[i][0]);
            int w = mc.textRenderer.getWidth(Theme.t(t)) + 8;
            if (editing || Config.get("noframe", 0) == 0) c.fill(x(i), y(i), x(i) + w, y(i) + 13, editing ? 0xC0402080 : 0x90120A2A);
            c.drawText(mc.textRenderer, Theme.t(t), x(i) + 4, y(i) + 3, Looks.text(0xFFFFFFFF), false);
        }
    }
}
