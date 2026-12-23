package com.vexora;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.RotatingCubeMapRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public class VexoraTitle extends Screen {
    private static final String[] ITEMS = {"Tek Oyunculu", "Çok Oyunculu", "Mod Menüsü", "Ayarlar", "Oyundan Çık"};
    private final RotatingCubeMapRenderer sky = new RotatingCubeMapRenderer(TitleScreen.PANORAMA_CUBE_MAP);

    public VexoraTitle() {
        super(Text.literal("VEXORA CLIENT"));
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        sky.render(delta, 1f);
        c.fillGradient(0, 0, width, height, 0xB01A0838, 0xD0081440);
        var m = c.getMatrices();
        m.push();
        m.translate(width / 2f, height / 2f - 90, 0);
        m.scale(3, 3, 1);
        c.drawCenteredTextWithShadow(textRenderer, "§d§lVEXORA", 0, 0, 0xFFFFFF);
        m.pop();
        c.drawCenteredTextWithShadow(textRenderer, "§9C L I E N T", width / 2, height / 2 - 60, 0xFFFFFF);
        for (int i = 0; i < ITEMS.length; i++) {
            int x = width / 2 - 80, y = height / 2 - 40 + i * 24;
            boolean hover = mx >= x && mx < x + 160 && my >= y && my < y + 20;
            c.fillGradient(x, y, x + 160, y + 20, hover ? 0xF07C3AED : 0xC0150F2B, hover ? 0xF03B66F5 : 0xC0101838);
            c.drawBorder(x, y, 160, 20, 0x805B4BB5);
            c.drawCenteredTextWithShadow(textRenderer, ITEMS[i], width / 2, y + 6, 0xFFFFFF);
        }
        c.drawTextWithShadow(textRenderer, "VEXORA CLIENT 1.20.1", 4, height - 12, 0x8E86B8);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < ITEMS.length; i++) {
            int y = height / 2 - 40 + i * 24;
            if (mx < width / 2 - 80 || mx >= width / 2 + 80 || my < y || my >= y + 20) continue;
            switch (i) {
                case 0 -> client.setScreen(new SelectWorldScreen(this));
                case 1 -> client.setScreen(new MultiplayerScreen(this));
                case 2 -> client.setScreen(new MenuScreen(this));
                case 3 -> client.setScreen(new OptionsScreen(this, client.options));
                default -> client.scheduleStop();
            }
        }
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
