package com.vexoraek;

import com.vexora.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ThemeScreen extends Screen {
    private final Screen parent;

    public ThemeScreen(Screen parent) {
        super(Text.literal("Client Rengi"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        for (int i = 0; i < Looks.NAMES.length; i++) {
            int n = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(Looks.NAMES[i]), b -> Config.set("theme", n))
                    .dimensions(width / 2 - 166 + i % 4 * 84, 28 + i / 4 * 24, 80, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Kendi rengini karıştır"),
                b -> client.setScreen(new SliderScreen(this, "Kendi Rengin", SliderScreen.THEME)))
                .dimensions(width / 2 - 100, 128, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Geri"), b -> close()).dimensions(width / 2 - 60, 152, 120, 20).build());
    }

    @Override
    public void render(net.minecraft.client.util.math.MatrixStack matrices_, int mx, int my, float delta) {
        var c = new com.vexora.DrawContext(matrices_);
        c.fill(0, 0, width, height, 0xA0100820);
        Theme.panel(c, width / 2 - 176, 6, 352, 176, "Client Rengi");
        super.render(c.getMatrices(), mx, my, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
