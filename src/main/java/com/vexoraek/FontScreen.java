package com.vexoraek;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;

public class FontScreen extends BaseScreen {
    public static final String[][] FONTS = {{"font_poppins", "Düz (Poppins)"}, {"font_ubuntu", "Ubuntu"}, {"font_rajdhani", "Keskin (Rajdhani)"}, {"font_bebas", "Büyük Harf (Bebas)"}, {"font_pacifico", "El Yazısı (Pacifico)"}, {"font_hand", "Kalem (Patrick Hand)"}, {"font_mono", "Teknik (Share Tech)"}};

    public FontScreen(Screen parent) {
        super(parent, "Oyun Yazı Tipi");
    }

    /** At most one font pack is on; an empty id means the Minecraft font. */
    public static void choose(MinecraftClient mc, String id) {
        var manager = mc.getResourcePackManager();
        var names = new ArrayList<>(manager.getEnabledNames());
        names.removeIf(n -> n.startsWith("vexora_ek:font_"));
        if (!id.isEmpty()) names.add("vexora_ek:" + id);
        manager.setEnabledProfiles(names);
        mc.options.refreshResourcePacks(manager);
    }

    @Override
    protected void init() {
        button("Normal Minecraft", width / 2 - 154, 28, 152, () -> choose(client, ""));
        for (int i = 0; i < FONTS.length; i++) {
            String[] f = FONTS[i];
            int n = i + 1;
            button(f[1], width / 2 - 154 + n % 2 * 156, 28 + n / 2 * 22, 152, () -> choose(client, f[0]));
        }
        button("Geri", width / 2 - 60, 140, 120, this::close);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, "Örnek: Vexora 123 ğüşıöç", width / 2, 168, 0xFFFFFF);
    }
}
