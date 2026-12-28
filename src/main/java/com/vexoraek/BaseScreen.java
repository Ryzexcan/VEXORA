package com.vexoraek;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public abstract class BaseScreen extends Screen {
    protected final Screen parent;
    protected String status = "";

    protected BaseScreen(Screen parent, String title) {
        super(Text.literal(title));
        this.parent = parent;
    }

    protected ButtonWidget button(String label, int x, int y, int w, Runnable action) {
        return addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run()).dimensions(x, y, w, 18).build());
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x90140A30);
        Theme.panel(c, 4, 4, width - 8, height - 8, title.getString());
        c.drawCenteredTextWithShadow(textRenderer, status, width / 2, height - 18, 0xC9B8FF);
        super.render(c, mx, my, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
