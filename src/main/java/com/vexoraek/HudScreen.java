package com.vexoraek;

import com.vexora.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Toggles for the extra HUD items; in move mode they can be dragged. */
public class HudScreen extends Screen {
    private final Screen parent;
    private final boolean moving;
    private int held = -1;
    private double dx, dy;

    public HudScreen(Screen parent, boolean moving) {
        super(Text.literal("Yeni HUD"));
        this.parent = parent;
        this.moving = moving;
    }

    @Override
    protected void init() {
        if (moving) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Bitti"), b -> client.setScreen(new HudScreen(parent, false)))
                    .dimensions(width / 2 - 40, height - 50, 80, 20).build());
            return;
        }
        for (int i = 0; i < EkHud.ITEMS.length; i++) {
            String[] it = EkHud.ITEMS[i];
            addDrawableChild(ButtonWidget.builder(label(it), b -> {
                Config.set("hud_" + it[0], EkHud.on(it[0]) ? 0 : 1);
                b.setMessage(label(it));
            }).dimensions(width / 2 - 154 + i % 2 * 156, 30 + i / 2 * 24, 152, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Kronometre başlat/durdur"), b -> {
            long now = System.currentTimeMillis();
            if (EkHud.watchStart == 0) EkHud.watchStart = now;
            else {
                EkHud.watchSaved += now - EkHud.watchStart;
                EkHud.watchStart = 0;
            }
        }).dimensions(width / 2 - 154, 130, 152, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Kronometreyi sıfırla"), b -> EkHud.watchStart = EkHud.watchSaved = 0)
                .dimensions(width / 2 + 2, 130, 152, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Altyazılar aç/kapat"), b -> {
            var o = client.options.getShowSubtitles();
            o.setValue(!o.getValue());
            client.options.write();
        }).dimensions(width / 2 - 154, 154, 152, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Taşı"), b -> client.setScreen(new HudScreen(parent, true)))
                .dimensions(width / 2 + 2, 154, 152, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Geri"), b -> close()).dimensions(width / 2 - 60, 182, 120, 20).build());
    }

    private Text label(String[] it) {
        return Text.literal(it[1] + (EkHud.on(it[0]) ? ": Açık" : ": Kapalı"));
    }

    @Override
    public void render(net.minecraft.client.util.math.MatrixStack matrices_, int mx, int my, float delta) {
        var c = new com.vexora.DrawContext(matrices_);
        if (moving) {
            EkHud.render(c, true);
            c.drawCenteredTextWithShadow(textRenderer, "Kutuları sürükle", width / 2, height / 2, 0xFFFFFF);
        } else {
            c.fill(0, 0, width, height, 0x90140A30);
            Theme.panel(c, 4, 4, width - 8, height - 8, title.getString());
        }
        super.render(c.getMatrices(), mx, my, delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        held = -1;
        if (!moving) return false;
        for (int i = 0; i < EkHud.ITEMS.length; i++) {
            if (!EkHud.on(EkHud.ITEMS[i][0]) || client.player == null) continue;
            int w = textRenderer.getWidth(EkHud.text(EkHud.ITEMS[i][0])) + 8;
            if (mx >= EkHud.x(i) && mx < EkHud.x(i) + w && my >= EkHud.y(i) && my < EkHud.y(i) + 13) {
                held = i;
                dx = mx - EkHud.x(i);
                dy = my - EkHud.y(i);
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double ddx, double ddy) {
        if (held < 0) return super.mouseDragged(mx, my, button, ddx, ddy);
        Config.set("hudx_" + EkHud.ITEMS[held][0], Math.max(0, Math.min(width - 20, (int) (mx - dx))));
        Config.set("hudy_" + EkHud.ITEMS[held][0], Math.max(0, Math.min(height - 13, (int) (my - dy))));
        return true;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
