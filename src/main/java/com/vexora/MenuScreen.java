package com.vexora;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private final Screen parent;
    private int cw, x0;
    private static int page;

    public MenuScreen(Screen parent) {
        super(Text.literal("VEXORA CLIENT"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        cw = Math.min(100, (width - 20) / 5);
        x0 = width / 2 - cw * 5 / 2;
    }

    private void card(DrawContext ctx, String label, int x, int y, int w, boolean lit) {
        ctx.fillGradient(x, y, x + w, y + 24, lit ? 0xF07B3FF2 : 0xE01C1433, lit ? 0xF03B6BF5 : 0xE0141A38);
        ctx.drawBorder(x, y, w, 24, lit ? 0xFFB9A2FF : 0xFF3A2D66);
        ctx.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + 8, lit ? 0xFFFFFF : 0x8F88B0);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xE0160A30, 0xE0081840);
        ctx.drawCenteredTextWithShadow(textRenderer, "§d§lVEXORA §9§lCLIENT", width / 2, 10, 0xFFFFFF);
        for (int i = 0; i < 25 && page * 25 + i < VexoraClient.MODS.length; i++) {
            String n = VexoraClient.MODS[page * 25 + i];
            card(ctx, n, x0 + i % 5 * cw + 2, 28 + i / 5 * 27, cw - 4, VexoraClient.on(n));
        }
        for (int i = 0; i < VexoraClient.CHOICES.length; i++) {
            String[] c = VexoraClient.CHOICES[i];
            card(ctx, c[1] + ": " + c[2 + VexoraClient.index(c[0])], x0 + i * cw + 2 + cw / 2, 165, cw - 4, true);
        }
        card(ctx, "HUD Taşı", width / 2 - 102, 192, 100, true);
        card(ctx, "Sayfa " + (page + 1) + "/2", width - 68, 2, 66, true);
        card(ctx, "Geri", width / 2 + 2, 192, 100, true);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (mx >= width - 68 && my < 26) {
            page = 1 - page;
            return true;
        }
        for (int i = 0; i < 25 && page * 25 + i < VexoraClient.MODS.length; i++) {
            int x = x0 + i % 5 * cw, y = 28 + i / 5 * 27;
            if (mx >= x && mx < x + cw && my >= y && my < y + 24) {
                VexoraClient.toggle(VexoraClient.MODS[page * 25 + i]);
                return true;
            }
        }
        for (int i = 0; i < VexoraClient.CHOICES.length; i++) {
            int x = x0 + i * cw + cw / 2;
            if (mx >= x && mx < x + cw && my >= 165 && my < 189) {
                String[] c = VexoraClient.CHOICES[i];
                VexoraClient.config.setProperty(c[0], "" + (VexoraClient.index(c[0]) + 1) % (c.length - 2));
                VexoraClient.save();
                return true;
            }
        }
        if (my >= 192 && my < 216) {
            if (mx >= width / 2 - 102 && mx < width / 2 - 2 && client.player != null) client.setScreen(new EditScreen(this));
            else if (mx >= width / 2 + 2 && mx < width / 2 + 102) close();
        }
        return true;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
