package com.ryzex;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import java.util.ArrayList;

/** Text only menu: no boxes, no frames, no pictures. */
public class Menu extends Screen {
    private static final String[][] LEFT = {{"fire", "Ateş"}, {"water", "Su altı"}, {"wall", "Blok içi"}, {"pumpkin", "Balkabağı"},
            {"snow", "Toz kar"}, {"vignette", "Kenar gölgesi"}, {"portal", "Portal"}, {"hurt", "Hasar sarsıntısı"}};
    private static final String[] COLORS = {"Normal", "Mor", "Mavi", "Kırmızı", "Yeşil", "Pembe", "Beyaz", "Siyah"};
    private String held;
    private double dx, dy;

    public Menu() {
        super(Text.literal("Ryzex Community"));
    }

    private int left() {
        return width / 2 - 110;
    }

    private int right() {
        return width / 2 + 110;
    }

    private void line(MatrixStack m, String text, int x, int y, boolean lit, int mx, int my) {
        var t = lit ? Ryzex.glow(text) : Ryzex.plain(text);
        int w = textRenderer.getWidth(t);
        boolean hot = Math.abs(mx - x) < 70 && my >= y - 3 && my < y + 12;
        textRenderer.drawWithShadow(m, t, x - w / 2f, y, hot ? 0xFFFFFF : 0x77718F);
    }

    @Override
    public void render(MatrixStack m, int mx, int my, float delta) {
        fillGradient(m, 0, 0, width, height, 0xC0140828, 0xC0081438);
        var title = Ryzex.glow("Ryzex Community");
        m.push();
        m.translate(width / 2f, 14, 0);
        m.scale(1.8f, 1.8f, 1);
        textRenderer.drawWithShadow(m, title, -textRenderer.getWidth(title) / 2f, 0, 0xFFFFFF);
        m.pop();
        line(m, "NoOverlay", left(), 44, true, -999, -999);
        for (int i = 0; i < LEFT.length; i++) {
            boolean off = Ryzex.get(LEFT[i][0], 0) == 1;
            line(m, LEFT[i][1] + (off ? ": Gizli" : ": Açık"), left(), 60 + i * 15, off, mx, my);
        }
        line(m, "Sis", right(), 44, true, -999, -999);
        int fog = Ryzex.get("fog", 0), color = Ryzex.get("fogcolor", 0);
        line(m, "<  Mesafe: " + (fog == 0 ? "Normal" : fog == 13 ? "Yok" : fog * 16 + " blok") + "  >", right(), 60, fog > 0, mx, my);
        line(m, "<  Renk: " + COLORS[color] + "  >", right(), 75, color > 0, mx, my);
        line(m, "Gösterge", right(), 98, true, -999, -999);
        line(m, "Sunucu IP: " + (Ryzex.get("ip", 1) == 1 ? "Açık" : "Kapalı"), right(), 114, Ryzex.get("ip", 1) == 1, mx, my);
        line(m, "Tarih: " + (Ryzex.get("date", 1) == 1 ? "Açık" : "Kapalı"), right(), 129, Ryzex.get("date", 1) == 1, mx, my);
        line(m, "Paketler", width / 2, 186, true, -999, -999);
        var on = client.getResourcePackManager().getEnabledNames();
        for (int i = 0; i < Ryzex.PACKS.length; i++) {
            boolean lit = on.contains("ryzex:" + Ryzex.PACKS[i][0]);
            line(m, Ryzex.PACKS[i][1], width / 2 + (i - 1) * 110, 202, lit, mx, my);
        }
        Ryzex.hud(m);
    }

    private boolean at(double mx, double my, int x, int y) {
        return Math.abs(mx - x) < 70 && my >= y - 3 && my < y + 12;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        held = null;
        for (String id : new String[]{"ip", "date"}) {
            if (Ryzex.get(id, 1) == 0) continue;
            int x = Ryzex.get(id + "x", 5), y = Ryzex.get(id + "y", id.equals("ip") ? 5 : 17);
            if (mx >= x && mx < x + textRenderer.getWidth(Ryzex.plain(Ryzex.hudText(id))) && my >= y && my < y + 10) {
                held = id;
                dx = mx - x;
                dy = my - y;
                return true;
            }
        }
        for (int i = 0; i < LEFT.length; i++)
            if (at(mx, my, left(), 60 + i * 15)) Ryzex.set(LEFT[i][0], 1 - Ryzex.get(LEFT[i][0], 0));
        int step = mx < right() ? -1 : 1;
        if (at(mx, my, right(), 60)) Ryzex.set("fog", Math.floorMod(Ryzex.get("fog", 0) + step, 14));
        if (at(mx, my, right(), 75)) Ryzex.set("fogcolor", Math.floorMod(Ryzex.get("fogcolor", 0) + step, COLORS.length));
        if (at(mx, my, right(), 114)) Ryzex.set("ip", 1 - Ryzex.get("ip", 1));
        if (at(mx, my, right(), 129)) Ryzex.set("date", 1 - Ryzex.get("date", 1));
        for (int i = 0; i < Ryzex.PACKS.length; i++) {
            if (Math.abs(mx - (width / 2 + (i - 1) * 110)) >= 50 || my < 199 || my >= 214) continue;
            var manager = client.getResourcePackManager();
            var names = new ArrayList<>(manager.getEnabledNames());
            String id = "ryzex:" + Ryzex.PACKS[i][0];
            boolean was = names.contains(id);
            // the three packs change the same items, so only one is on at a time
            names.removeIf(n -> n.startsWith("ryzex:"));
            if (!was) names.add(id);
            manager.setEnabledProfiles(names);
            client.options.refreshResourcePacks(manager);
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double ddx, double ddy) {
        if (held != null) {
            Ryzex.set(held + "x", Math.max(0, Math.min(width - 20, (int) (mx - dx))));
            Ryzex.set(held + "y", Math.max(0, Math.min(height - 10, (int) (my - dy))));
        }
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
