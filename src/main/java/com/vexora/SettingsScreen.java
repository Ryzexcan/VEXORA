package com.vexora;

import com.vexora.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;

public class SettingsScreen extends Screen {
    private static final String[][] OPTIONS = {{"scale", "Boyut", "Normal", "Büyük", "Çok büyük", "Küçük"},
            {"tint", "Yazı rengi", "Mor", "Beyaz", "Mavi", "Yeşil", "Pembe"}, {"bg", "Arka plan", "Açık", "Kapalı"}};
    private final Screen parent;
    private final String module;

    public SettingsScreen(Screen parent, String module) {
        super(Ui.t(module + " Ayarları"));
        this.parent = parent;
        this.module = module;
    }

    @Override
    protected void init() {
        for (int i = 0; i < OPTIONS.length; i++) {
            String[] o = OPTIONS[i];
            String key = module + "." + o[0];
            addDrawableChild(ButtonWidget.builder(Ui.t(o[1] + ": " + o[2 + VexoraClient.index(key)]), b -> {
                VexoraClient.config.setProperty(key, "" + (VexoraClient.index(key) + 1) % (o.length - 2));
                VexoraClient.save();
                clearAndInit();
            }).dimensions(width / 2 - 90, 40 + i * 24, 180, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Ui.t("Konumu sıfırla"), b -> {
            VexoraClient.config.remove(module + ".x");
            VexoraClient.config.remove(module + ".y");
            VexoraClient.save();
        }).dimensions(width / 2 - 90, 112, 180, 20).build());
        addDrawableChild(ButtonWidget.builder(Ui.t("Geri"), b -> close()).dimensions(width / 2 - 90, 140, 180, 20).build());
    }

    @Override
    public void render(net.minecraft.client.util.math.MatrixStack matrices_, int mx, int my, float delta) {
        var c = new com.vexora.DrawContext(matrices_);
        renderBackgroundTexture(c.getMatrices());
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFF);
        super.render(c.getMatrices(), mx, my, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
