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
                .dimensions(width / 2 - 100, 26 + row++ * 22, 200, 20).build());
    }

    private static Text frames() {
        return Text.literal("HUD çerçevesi: " + (Config.get("noframe", 0) == 0 ? "Açık" : "Kapalı"));
    }

    @Override
    protected void init() {
        row = 0;
        entry("Yeni HUD göstergeleri", s -> new HudScreen(s, false));
        entry("View Model", s -> new SliderScreen(s, "View Model", SliderScreen.VIEW));
        entry("Atmosfer", s -> new SliderScreen(s, "Atmosfer", SliderScreen.AIR));
        entry("Nişangah", s -> new SliderScreen(s, "Nişangah", SliderScreen.CROSS));
        entry("Makrolar", MacroScreen::new);
        entry("Slot renklendirme", s -> new SliderScreen(s, "Slot Rengi", SliderScreen.SLOT));
        entry("Doku paketleri", PackScreen::new);
        entry("Diğer ayarlar", SettingsScreen::new);
        addDrawableChild(ButtonWidget.builder(Text.literal("Renk teması: " + Looks.NAMES[Looks.theme()]), b -> {
            Config.set("theme", (Looks.theme() + 1) % Looks.NAMES.length);
            b.setMessage(Text.literal("Renk teması: " + Looks.NAMES[Looks.theme()]));
        }).dimensions(width / 2 - 100, 26 + row++ * 22, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(frames(), b -> {
            Config.set("noframe", 1 - Config.get("noframe", 0));
            b.setMessage(frames());
        }).dimensions(width / 2 - 100, 26 + row++ * 22, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Geri"), b -> close())
                .dimensions(width / 2 - 60, 28 + row * 22, 120, 20).build());
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x90140A30);
        Theme.panel(c, 4, 4, width - 8, height - 8, title.getString());
        super.render(c, mx, my, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
