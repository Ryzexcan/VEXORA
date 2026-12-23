package com.vexora;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private final Screen parent;

    public MenuScreen(Screen parent) {
        super(Text.literal("VEXORA"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        for (int i = 0; i < VexoraClient.MODS.length; i++) {
            String name = VexoraClient.MODS[i];
            addDrawableChild(ButtonWidget.builder(label(name), b -> {
                VexoraClient.toggle(name);
                b.setMessage(label(name));
            }).dimensions(width / 2 - 155 + (i % 2) * 160, 40 + (i / 2) * 24, 150, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Geri"), b -> close())
                .dimensions(width / 2 - 75, 145, 150, 20).build());
    }

    private Text label(String name) {
        return Text.literal(name + ": " + (VexoraClient.on(name) ? "Acik" : "Kapali"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFFFFFF);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
