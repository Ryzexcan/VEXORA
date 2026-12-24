package com.vexora;

import com.vexora.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class EditScreen extends Screen {
    private final Screen parent;
    private String held;
    private double dx, dy;

    public EditScreen(Screen parent) {
        super(Text.literal("HUD Düzenle"));
        this.parent = parent;
    }

    @Override
    public void render(net.minecraft.client.util.math.MatrixStack matrices_, int mx, int my, float delta) {
        var ctx = new com.vexora.DrawContext(matrices_);
        Hud.render(ctx);
        for (int[] b : Hud.boxes.values()) ctx.drawBorder(b[0], b[1], b[2], b[3], 0xFF9D6BFF);
        ctx.drawCenteredTextWithShadow(textRenderer, "Kutuları sürükle, bitince buraya dokun", width / 2, height / 2, 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        held = null;
        for (var e : Hud.boxes.entrySet()) {
            int[] b = e.getValue();
            if (mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3]) {
                held = e.getKey();
                dx = mx - b[0];
                dy = my - b[1];
            }
        }
        if (held == null && Math.abs(my - height / 2.0) < 12 && Math.abs(mx - width / 2.0) < 120) close();
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double ddx, double ddy) {
        if (held != null) {
            VexoraClient.config.setProperty(held + ".x", "" + Math.max(0, Math.min(width - 10, (int) (mx - dx))));
            VexoraClient.config.setProperty(held + ".y", "" + Math.max(0, Math.min(height - 10, (int) (my - dy))));
        }
        return true;
    }

    @Override
    public void close() {
        VexoraClient.save();
        client.setScreen(parent);
    }
}
