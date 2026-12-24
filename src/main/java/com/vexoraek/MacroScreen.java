package com.vexoraek;

import com.vexora.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class MacroScreen extends Screen {
    private final Screen parent;
    private final List<TextFieldWidget> fields = new ArrayList<>();

    public MacroScreen(Screen parent) {
        super(Text.literal("Komut Makroları"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        fields.clear();
        for (int i = 0; i < Macros.COUNT; i++) {
            int n = i, y = 30 + i * 24;
            var field = new TextFieldWidget(textRenderer, width / 2 - 140, y, 210, 20, Text.literal("Makro " + (i + 1)));
            field.setMaxLength(256);
            field.setText(Config.text("macro" + i));
            field.setChangedListener(v -> Config.setText("macro" + n, v));
            fields.add(addDrawableChild(field));
            addDrawableChild(ButtonWidget.builder(Text.literal("Gönder"), b -> {
                client.setScreen(null);
                Macros.send(n);
            }).dimensions(width / 2 + 76, y, 64, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Geri"), b -> close())
                .dimensions(width / 2 - 60, 180, 120, 20).build());
    }

    @Override
    public void tick() {
        fields.forEach(TextFieldWidget::tick);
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
