package com.vexoraek;

import com.vexora.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class SettingsScreen extends Screen {
    /** key, label, min, max, default. Each tap goes up by one and wraps around. */
    private static final Object[][] ROWS = {{"x", "El sağ/sol", -5, 5, 0}, {"y", "El yukarı/aşağı", -5, 5, 0},
            {"z", "El uzaklığı", -5, 5, 0}, {"size", "El boyutu", 5, 15, 10}, {"chat", "Akıcı sohbet", 0, 5, 3},
            {"hotbar", "Akıcı hotbar", 0, 5, 3}, {"swap", "Akıcı envanter", 0, 5, 3}, {"hour", "Saat (-1 kapalı)", -1, 23, -1},
            {"fog", "Sis mesafesi (0 kapalı)", 0, 12, 0}, {"fly", "Kamera hızı", 1, 8, 3}, {"doll", "Karakter gösterimi", 0, 1, 0},
            {"arrows", "Ok sayacı", 0, 1, 0}};
    private final Screen parent;

    public SettingsScreen(Screen parent) {
        super(Text.literal("VEXORA Ek Ayarlar"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        for (int i = 0; i < ROWS.length; i++) {
            Object[] r = ROWS[i];
            String key = (String) r[0];
            int min = (int) r[2], max = (int) r[3], def = (int) r[4];
            addDrawableChild(ButtonWidget.builder(Text.literal(r[1] + ": " + Config.get(key, def)), b -> {
                int v = Config.get(key, def) + 1;
                Config.set(key, v > max ? min : v);
                b.setMessage(Text.literal(r[1] + ": " + Config.get(key, def)));
            }).dimensions(width / 2 - 154 + i / 6 * 156, 30 + i % 6 * 22, 152, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Serbest Kamera: " + (FreeCam.on ? "Açık" : "Kapalı")), b -> {
            FreeCam.toggle();
            client.setScreen(null);
        }).dimensions(width / 2 - 154, 166, 152, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Parça sınırlarını göster"), b -> {
            client.debugRenderer.toggleShowChunkBorder();
        }).dimensions(width / 2 + 2, 166, 152, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Geri"), b -> close())
                .dimensions(width / 2 - 60, 192, 120, 20).build());
    }

    @Override
    public void render(net.minecraft.client.util.math.MatrixStack matrices_, int mx, int my, float delta) {
        var c = new com.vexora.DrawContext(matrices_);
        c.fill(0, 0, width, height, 0x90140A30);
        Theme.panel(c, 4, 4, width - 8, height - 8, title.getString());
        super.render(c.getMatrices(), mx, my, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
