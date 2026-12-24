package com.vexora;

import com.vexora.DrawContext;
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

    private static long start;

    private static float intro() {
        if (start == 0) start = System.currentTimeMillis();
        return (System.currentTimeMillis() - start) / 1000f;
    }

    /** Glow that fades in behind a logo that grows into place, then a loading line. */
    private void drawIntro(DrawContext c, float t) {
        c.fillGradient(0, 0, width, height, 0xFF12062A, 0xFF060F30);
        float in = Math.min(1f, t / 1.2f);
        float ease = 1 - (1 - in) * (1 - in) * (1 - in);
        float pulse = 0.5f + 0.5f * (float) Math.sin(t * 5);
        int size = (int) (60 + 60 * ease), cx = width / 2 - size / 2, cy = height / 2 - size / 2 - 20;
        for (int i = 3; i > 0; i--)
            Ui.logo(c, cx - i * 3, cy - i * 3, size + i * 6, 0.55f, 0.35f, 1f, ease * 0.12f * (0.6f + pulse));
        Ui.logo(c, cx, cy, size, 1, 1, 1, ease);
        if (t > 0.9f) c.drawCenteredTextWithShadow(textRenderer, Ui.t("§dVEXORA §9CLIENT"), width / 2, height / 2 + 50, 0xFFFFFF);
        int bar = (int) (140 * Math.min(1f, t / 2.6f));
        c.fill(width / 2 - 70, height / 2 + 68, width / 2 + 70, height / 2 + 70, 0x40FFFFFF);
        c.fillGradient(width / 2 - 70, height / 2 + 68, width / 2 - 70 + bar, height / 2 + 70, 0xFFB26BFF, 0xFF4D8CFF);
    }

    public VexoraTitle() {
        super(Text.literal("VEXORA CLIENT"));
    }

    @Override
    public void render(net.minecraft.client.util.math.MatrixStack matrices_, int mx, int my, float delta) {
        var c = new com.vexora.DrawContext(matrices_);
        float t = intro();
        if (t < 2.8f) {
            drawIntro(c, t);
            return;
        }
        sky.render(delta, 1f);
        c.fillGradient(0, 0, width, height, 0xB01A0838, 0xD0081440);
        int bob = (int) (Math.sin(System.currentTimeMillis() / 500.0) * 2);
        Ui.logo(c, width / 2 - 34, height / 2 - 120 + bob, 68, 1, 1, 1, 1);
        c.drawCenteredTextWithShadow(textRenderer, Ui.t("§dVEXORA §9CLIENT"), width / 2, height / 2 - 48, 0xFFFFFF);
        for (int i = 0; i < ITEMS.length; i++) {
            int x = width / 2 - 80, y = height / 2 - 34 + i * 24;
            boolean hover = mx >= x && mx < x + 160 && my >= y && my < y + 20;
            c.fillGradient(x, y, x + 160, y + 20, hover ? 0xF07C3AED : 0xC0150F2B, hover ? 0xF03B66F5 : 0xC0101838);
            c.drawBorder(x, y, 160, 20, 0x805B4BB5);
            c.drawCenteredTextWithShadow(textRenderer, Ui.t(ITEMS[i]), width / 2, y + 6, 0xFFFFFF);
        }
        c.drawTextWithShadow(textRenderer, "VEXORA CLIENT 1.19.4", 4, height - 12, 0x8E86B8);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (intro() < 2.8f) {
            start -= 3000;
            return true;
        }
        for (int i = 0; i < ITEMS.length; i++) {
            int y = height / 2 - 34 + i * 24;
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
