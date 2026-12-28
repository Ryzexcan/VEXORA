package com.vexoraek;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

import java.util.Arrays;

/** The extra cards inside the mod menu, each in its category. */
public class Cards {
    /** id, label, category, icon */
    private static final Object[][] LIST = {{"+hud", "Yeni Göstergeler", 0, 10}, {"+clearbox", "Sade Hitbox", 1, 19},
            {"+view", "View Model", 3, 26}, {"+physics", "Eşya Fiziği", 3, 40}, {"+font", "Yazı Tipi", 3, 32}, {"+slot", "Slot Rengi", 3, 38},
            {"+theme", "Client Rengi", 3, 27}, {"+glint", "Eşya Parlatıcı", 3, 45}, {"+modpack", "ModPack Kur", 4, 35},
            {"+macro", "Makrolar", 5, 32}, {"+profile", "Profil Kodu", 5, 42}, {"+mypack", "Kendi Paketim", 6, 46}};

    public static void add(String[][] cards, int[][] icons) {
        for (Object[] e : LIST) {
            int t = (int) e[2], n = cards[t].length;
            cards[t] = Arrays.copyOf(cards[t], n + 1);
            cards[t][n] = (String) e[0];
            int m = icons[t].length;
            icons[t] = Arrays.copyOf(icons[t], Math.max(m, n + 1));
            icons[t][n] = (int) e[3];
        }
    }

    public static String label(String id) {
        for (Object[] e : LIST)
            if (e[0].equals(id)) return (String) e[1];
        return id;
    }

    /** The on/off setting behind a card, or null when the card opens a screen. */
    public static String setting(String id) {
        return id.equals("+clearbox") ? "clearbox" : id.equals("+physics") ? "physics" : null;
    }

    public static boolean lit(String id) {
        String key = setting(id);
        return key == null || Config.get(key, 0) == 1;
    }

    public static boolean theirOn(String n) {
        String v = Theirs.config().getProperty(n);
        try {
            return (boolean) Class.forName("com.vexora.VexoraClient").getMethod("on", String.class).invoke(null, n);
        } catch (ReflectiveOperationException e) {
            return "true".equals(v);
        }
    }

    public static void theirToggle(String n) {
        try {
            Class.forName("com.vexora.VexoraClient").getMethod("toggle", String.class).invoke(null, n);
        } catch (ReflectiveOperationException e) {
            System.err.println("VEXORA ayari degismedi: " + e);
        }
    }

    public static void centered(DrawContext c, TextRenderer tr, String s, int x, int y, float k, int color) {
        var t = Theme.t(s);
        var m = c.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(k, k, 1);
        c.drawText(tr, t, -tr.getWidth(t) / 2, 0, color, false);
        m.pop();
    }

    public static void press(String id) {
        MinecraftClient mc = MinecraftClient.getInstance();
        String key = setting(id);
        if (key != null) {
            Config.set(key, 1 - Config.get(key, 0));
            return;
        }
        Screen back = mc.currentScreen;
        mc.setScreen(switch (id) {
            case "+hud" -> new HudScreen(back, false);
            case "+view" -> new SliderScreen(back, "View Model", SliderScreen.VIEW);
            case "+font" -> new FontScreen(back);
            case "+slot" -> new SliderScreen(back, "Slot Rengi", SliderScreen.SLOT);
            case "+theme" -> new ThemeScreen(back);
            case "+glint" -> new SliderScreen(back, "Eşya ve Görüş", SliderScreen.ITEM);
            case "+modpack" -> new ModPacks(back);
            case "+macro" -> new MacroScreen(back);
            case "+profile" -> new ProfileScreen(back);
            default -> new MyPack(back);
        });
    }
}
