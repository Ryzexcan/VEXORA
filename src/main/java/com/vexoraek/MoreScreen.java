package com.vexoraek;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.Function;

public class MoreScreen extends Screen {
    private final Screen parent;
    private int row;

    public MoreScreen(Screen parent) {
        super(Text.literal("Daha Fazla"));
        this.parent = parent;
    }

    private void entry(String label, Function<Screen, Screen> target) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> client.setScreen(target.apply(this)))
                .dimensions(width / 2 - 100, 30 + row++ * 24, 200, 20).build());
    }

    @Override
    protected void init() {
        row = 0;
        entry("Yeni HUD göstergeleri", s -> new HudScreen(s, false));
        entry("View Model", s -> new SliderScreen(s, "View Model", SliderScreen.VIEW));
        entry("Atmosfer", s -> new SliderScreen(s, "Atmosfer", SliderScreen.AIR));
        entry("Nişangah", s -> new SliderScreen(s, "Nişangah", SliderScreen.CROSS));
        entry("Makrolar", MacroScreen::new);
        entry("Doku paketleri", PackScreen::new);
        entry("Diğer ayarlar", SettingsScreen::new);
        addDrawableChild(ButtonWidget.builder(Text.literal("Geri"), b -> close())
                .dimensions(width / 2 - 60, 34 + row * 24, 120, 20).build());
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c);
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xC9B8FF);
        super.render(c, mx, my, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
