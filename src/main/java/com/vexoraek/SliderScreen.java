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
    private static final String[] FILTERS = {"Kapalı", "Soluk", "Canlı", "Neon", "Mavi", "Kırmızı", "Mor", "Yeşil", "Pembe",
            "Sıcak", "Soğuk", "Siyah-Beyaz", "Sepya", "Gece"};
    private static final String[] FOGS = {"Normal", "Mavi", "Kırmızı", "Mor", "Yeşil", "Pembe", "Turuncu", "Beyaz", "Siyah", "Camgöbeği"};
    public static final Object[][] AIR = {{"hour", "Saat (-1 kapalı)", -1, 23, -1}, {"filter", "Renk filtresi", 0, 13, 0, FILTERS},
            {"power", "Filtre gücü", 1, 5, 3}, {"fog", "Sis mesafesi (0 kapalı)", 0, 12, 0}, {"fogc", "Sis rengi", 0, 9, 0, FOGS}};
    private static final String[] SHAPES = {"Artı", "Nokta", "Kare", "Daire", "Oval", "Oval + nokta", "Dolu oval", "Ok ucu", "Çarpı"};
    private static final String[] EDGES = {"Yok", "Siyah", "Beyaz", "Mor", "Mavi"};
    public static final Object[][] CROSS = {{"cr_on", "Özel nişangah (0/1)", 0, 1, 0}, {"cr_style", "Şekil", 0, 8, 0, SHAPES},
            {"cr_len", "Uzunluk", 1, 15, 4}, {"cr_gap", "Boşluk", 0, 10, 2}, {"cr_th", "Kalınlık", 1, 5, 1},
            {"cr_rx", "Oval genişlik", 2, 20, 7}, {"cr_ry", "Oval yükseklik", 2, 20, 4}, {"cr_a", "Saydamlık", 2, 10, 10},
            {"cr_r", "Kırmızı", 0, 255, 170}, {"cr_g", "Yeşil", 0, 255, 90}, {"cr_b", "Mavi", 0, 255, 255},
            {"cr_dot", "Orta nokta (0/1)", 0, 1, 0}, {"cr_out", "Kenar", 0, 4, 1, EDGES}};
    public static final Object[][] SLOT = {{"sl_on", "Slot rengi (0/1)", 0, 1, 0}, {"sl_bar", "Alt barda da (0/1)", 0, 1, 1},
            {"sl_empty", "Boş slotlar (0/1)", 0, 1, 0}, {"sl_r", "Kırmızı", 0, 255, 140}, {"sl_g", "Yeşil", 0, 255, 80},
            {"sl_b", "Mavi", 0, 255, 255}, {"sl_a", "Yoğunluk", 1, 10, 4}};
    public static final Object[][] THEME = {{"th_r", "Kırmızı", 0, 255, 140}, {"th_g", "Yeşil", 0, 255, 80},
            {"th_b", "Mavi", 0, 255, 255}, {"th_a", "Panel koyuluğu (saydamlık)", 2, 10, 10}};
    private static final String[] GLINT = {"Kapalı", "Kılıç ve aletler", "Tüm eşyalar"};
    public static final Object[][] ITEM = {{"glint", "Eşya parlatıcı", 0, 2, 0, GLINT}, {"fovfx", "Dinamik FOV (0 kapalı)", 0, 10, 10}};
    public static final Object[][] PLAY = {{"physics", "Eşya fiziği (0/1)", 0, 1, 0}, {"clearbox", "Sade hitbox (0/1)", 0, 1, 0}};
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
                    (int) r[2], (int) r[3], (int) r[4], r.length > 5 ? (String[]) r[5] : null));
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
        private final String[] names;

        Slider(int x, int y, int w, String key, String label, int min, int max, int def, String[] names) {
            
            super(x, y, w, 20, Text.empty(), (Config.get(key, def) - min) / (double) (max - min));
            this.key = key;
            this.label = label;
            this.min = min;
            this.max = max;
            this.names = names;
            updateMessage();
        }

        private int number() {
            return (int) Math.round(min + value * (max - min));
        }

        @Override
        public void renderButton(DrawContext c, int mx, int my, float delta) {
            Theme.box(c, getX(), getY(), width, height, 0xF0171130, 0xF0121736, isSelected() ? 0xFF9F85FF : 0x506C5BD0);
            int fill = (int) ((width - 6) * value);
            if (fill > 2) Theme.box(c, getX() + 3, getY() + 3, Math.max(height - 6, fill), height - 6, 0xD07C3AED, 0xD03B66F5, 0);
            var font = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
            var m = Theme.t(getMessage().getString());
            c.drawText(font, m, getX() + (width - font.getWidth(m)) / 2, getY() + 6, 0xFFFFFFFF, false);
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(label + ": " + (names == null ? "" + number() : names[number()])));
        }

        @Override
        protected void applyValue() {
            Config.set(key, number());
            if (key.equals("th_r") || key.equals("th_g") || key.equals("th_b")) Config.set("theme", Looks.CUSTOM);
            if (key.equals("fovfx")) {
                var options = net.minecraft.client.MinecraftClient.getInstance().options;
                options.getFovEffectScale().setValue(number() / 10.0);
                options.write();
            }
            if (key.equals("cr_on") && number() == 1) Ek.theirs("cross", "0");
        }
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        // without a world nothing redraws the screen, so old frames would show through
        if (client.world == null) renderBackgroundTexture(c);
        if (rows != CROSS) Preview.draw(c, rows, width - 170, 30);
        Theme.panel(c, 4, 4, rows.length > 8 ? 312 : 158, 232, title.getString());
        if (rows == CROSS) {
            int px = width - 140, py = 36;
            Theme.box(c, px - 3, py - 3, 126, 126, 0xFF8A3CFF, 0xFF3A6CFF, 0xFFC3ADFF);
            for (int i = 0; i < 100; i++)
                c.fill(px + i % 10 * 12, py + i / 10 * 12, px + i % 10 * 12 + 12, py + i / 10 * 12 + 12,
                        (i % 10 + i / 10) % 2 == 0 ? 0xFF6A7A8C : 0xFF4A5666);
            var m = c.getMatrices();
            m.push();
            m.translate(px + 60, py + 60, 0);
            m.scale(2.5f, 2.5f, 1);
            Crosshair.draw(c, 0, 0);
            m.pop();
        }
        super.render(c, mx, my, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
