package com.vexoraek;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class SettingsScreen extends Screen {
    /** key, label, min, max, default */
    private static final Object[][] ROWS = {{"x", "El sağ/sol", -10, 10, 0}, {"y", "El yukarı/aşağı", -10, 10, 0},
            {"z", "El uzaklığı", -10, 10, 0}, {"size", "El boyutu (%)", 4, 15, 10},
            {"chat", "Akıcı sohbet hızı (0=kapalı)", 0, 5, 3}, {"hotbar", "Akıcı geçiş hızı (0=kapalı)", 0, 5, 3}};
    private final Screen parent;

    public SettingsScreen(Screen parent) {
        super(Text.literal("VEXORA Ek Ayarlar"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        for (int i = 0; i < ROWS.length; i++) {
            String key = (String) ROWS[i][0];
            int min = (int) ROWS[i][2], max = (int) ROWS[i][3], def = (int) ROWS[i][4], y = 30 + i * 22;
            addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> Config.set(key, Math.max(min, Config.get(key, def) - 1)))
                    .dimensions(width / 2 - 130, y, 30, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> Config.set(key, Math.min(max, Config.get(key, def) + 1)))
                    .dimensions(width / 2 + 100, y, 30, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Geri"), b -> close())
                .dimensions(width / 2 - 60, 166, 120, 20).build());
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c);
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xC9B8FF);
        for (int i = 0; i < ROWS.length; i++) {
            int v = Config.get((String) ROWS[i][0], (int) ROWS[i][4]);
            String shown = ROWS[i][0].equals("size") ? "" + v * 10 : "" + v;
            c.drawCenteredTextWithShadow(textRenderer, ROWS[i][1] + ": " + shown, width / 2, 36 + i * 22, 0xFFFFFF);
        }
        super.render(c, mx, my, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
