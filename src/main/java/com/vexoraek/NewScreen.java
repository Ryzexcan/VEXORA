package com.vexoraek;

import net.minecraft.client.gui.screen.Screen;

/** Everything added lately, one tap from the main menu. */
public class NewScreen extends BaseScreen {
    public NewScreen(Screen parent) {
        super(parent, "Yenilikler");
    }

    private void entry(int i, String label, java.util.function.Function<Screen, Screen> target) {
        button(label, width / 2 - 154 + i % 2 * 156, 28 + i / 2 * 22, 152, () -> client.setScreen(target.apply(this)));
    }

    @Override
    protected void init() {
        entry(0, "FPS ve PvP ModPack", ModPacks::new);
        entry(1, "Kendi Paketim", MyPack::new);
        entry(2, "Yazı tipi", FontScreen::new);
        entry(3, "Profil kodu", ProfileScreen::new);
        entry(4, "Fizik ve hitbox", s -> new SliderScreen(s, "Oynanış", SliderScreen.PLAY));
        entry(5, "Tüm diğer ayarlar", MoreScreen::new);
        button("Her şeyi kapat (FPS Modu açık kalır)", width / 2 - 154, 100, 308, () -> {
            for (String n : Theirs.mods())
                Theirs.config().setProperty(n, String.valueOf(n.equals("FPS Modu") || n.equals("Özel Ana Menü")));
            Theirs.save();
            status = "Hepsi kapatıldı";
        });
        button("Geri", width / 2 - 60, 124, 120, this::close);
    }
}
