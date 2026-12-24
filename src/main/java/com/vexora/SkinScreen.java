package com.vexora;

import com.vexora.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;

public class SkinScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget field;

    public SkinScreen(Screen parent) {
        super(Ui.t("Skin ve Pelerin"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        field = addDrawableChild(new TextFieldWidget(textRenderer, width / 2 - 90, 40, 180, 20, Ui.t("Oyuncu adı")));
        addDrawableChild(ButtonWidget.builder(Ui.t("Skini tak"), b -> Skins.load(field.getText().trim()))
                .dimensions(width / 2 - 90, 66, 180, 20).build());
        addDrawableChild(ButtonWidget.builder(Ui.t("Kendi skinime dön"), b -> {
            Skins.skin = null;
            VexoraClient.config.remove("skin");
            VexoraClient.save();
        }).dimensions(width / 2 - 90, 90, 180, 20).build());
        addDrawableChild(ButtonWidget.builder(Ui.t("VEXORA pelerini: " + (VexoraClient.index("cape") == 1 ? "Açık" : "Kapalı")), b -> {
            VexoraClient.config.setProperty("cape", "" + (1 - VexoraClient.index("cape")));
            VexoraClient.save();
            clearAndInit();
        }).dimensions(width / 2 - 90, 114, 180, 20).build());
        addDrawableChild(ButtonWidget.builder(Ui.t("Geri"), b -> close()).dimensions(width / 2 - 90, 142, 180, 20).build());
    }

    @Override
    public void tick() {
        field.tick();
    }

    @Override
    public void render(net.minecraft.client.util.math.MatrixStack matrices_, int mx, int my, float delta) {
        var c = new com.vexora.DrawContext(matrices_);
        renderBackgroundTexture(c.getMatrices());
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer, Ui.t(Skins.status), width / 2, 172, 0xC9B8FF);
        super.render(c.getMatrices(), mx, my, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
