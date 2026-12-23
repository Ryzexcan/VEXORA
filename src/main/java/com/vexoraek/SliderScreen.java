package com.vexoraek;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

/** A panel of sliders. It does not dim the world, so changes are visible at once. */
public class SliderScreen extends Screen {
    public static final Object[][] VIEW = {{"x", "Sağ / sol", -10, 10, 0}, {"y", "Yukarı / aşağı", -10, 10, 0},
            {"z", "Uzaklık", -10, 10, 0}, {"size", "Boyut", 3, 20, 10}, {"rx", "Döndür X", -18, 18, 0},
            {"ry", "Döndür Y", -18, 18, 0}, {"rz", "Döndür Z", -18, 18, 0}};
    public static final Object[][] AIR = {{"hour", "Saat (-1 kapalı)", -1, 23, -1}, {"sat", "Renk canlılığı (-1 kapalı)", -1, 20, -1},
            {"fog", "Sis mesafesi (0 kapalı)", 0, 12, 0}};
    public static final Object[][] CROSS = {{"cr_on", "Özel nişangah (0/1)", 0, 1, 0}, {"cr_style", "Şekil (artı/nokta/kare/daire)", 0, 3, 0},
            {"cr_len", "Uzunluk", 1, 15, 4}, {"cr_gap", "Boşluk", 0, 10, 2}, {"cr_th", "Kalınlık", 1, 5, 1},
            {"cr_r", "Kırmızı", 0, 255, 170}, {"cr_g", "Yeşil", 0, 255, 90}, {"cr_b", "Mavi", 0, 255, 255},
            {"cr_dot", "Orta nokta (0/1)", 0, 1, 0}, {"cr_out", "Siyah kenar (0/1)", 0, 1, 1}};
    private final Screen parent;
    private final Object[][] rows;

    public SliderScreen(Screen parent, String title, Object[][] rows) {
        super(Text.literal(title));
        this.parent = parent;
        this.rows = rows;
    }

    @Override
    protected void init() {
        for (int i = 0; i < rows.length; i++) {
            Object[] r = rows[i];
            addDrawableChild(new Slider(8 + i / 8 * 154, 28 + i % 8 * 22, 150, (String) r[0], (String) r[1],
                    (int) r[2], (int) r[3], (int) r[4]));
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Sıfırla"), b -> {
            for (Object[] r : rows) Config.set((String) r[0], (int) r[4]);
            clearAndInit();
        }).dimensions(8, 210, 72, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Geri"), b -> close()).dimensions(86, 210, 72, 20).build());
    }

    private static class Slider extends SliderWidget {
        private final String key, label;
        private final int min, max;

        Slider(int x, int y, int w, String key, String label, int min, int max, int def) {
            super(x, y, w, 20, Text.empty(), (Config.get(key, def) - min) / (double) (max - min));
            this.key = key;
            this.label = label;
            this.min = min;
            this.max = max;
            updateMessage();
        }

        private int number() {
            return (int) Math.round(min + value * (max - min));
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(label + ": " + number()));
        }

        @Override
        protected void applyValue() {
            Config.set(key, number());
            if (key.equals("cr_on") && number() == 1) Ek.theirs("cross", "0");
        }
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.drawTextWithShadow(textRenderer, title, 10, 12, 0xC9B8FF);
        if (rows == CROSS) {
            c.fill(width - 74, 24, width - 14, 84, 0x80100820);
            Crosshair.draw(c, width - 44, 54);
        }
        super.render(c, mx, my, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
