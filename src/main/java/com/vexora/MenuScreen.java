package com.vexora;

import com.vexora.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"HUD", "PvP", "Atmosfer", "Görünüm", "FPS", "Araçlar", "Dokular"};
    /** An entry starting with @ is a multi-choice setting. */
    private static final String[][] CARDS = {
            {"FPS", "Tıklama Hızı", "Koordinat", "Yön", "Gecikme", "Hız", "Saat", "Gün", "Sunucu", "Bellek", "Tuşlar", "Efektler", "Blok Adı", "Eşya Sayacı", "Ölüm Bilgisi", "At Bilgisi"},
            {"Zırh", "Zırh Barı", "Saldırı Göstergesi", "Vuruş Kutusu", "Hedef Canı", "TNT Sayacı", "Totem Sayacı", "@cross", "@color", "@size"},
            {"@time", "@sat", "@fog", "Yağmur Kapat", "Parlak Görüş", "Hareket Bulanıklığı"},
            {"Zırh Gizle", "Elitra Gizle", "Blok Çerçevesi", "Boss Bar Kapat", "Skor Kapat", "Bildirim Kapat", "Sarsıntı Kapat", "Ateş Kapat", "Otomatik HUD Gizle", "Özel Ana Menü"},
            {"FPS Modu"},
            {"Yakınlaştır", "Serbest Kamera", "Otomatik Koşu", "Otomatik Eğilme", "Koşu Yazısı", "İşaret Noktası", "Düşürme Kilidi"},
            {"#swords", "#items", "#blocks", "!store", "!skin"}};
    private static final Item[][] ICONS = {
            {Items.CLOCK, Items.STONE_BUTTON, Items.MAP, Items.COMPASS, Items.REPEATER, Items.FEATHER, Items.CLOCK, Items.SUNFLOWER, Items.ENDER_PEARL, Items.REDSTONE, Items.LEVER, Items.POTION, Items.GRASS_BLOCK, Items.CHEST, Items.SKELETON_SKULL, Items.SADDLE},
            {Items.DIAMOND_CHESTPLATE, Items.IRON_CHESTPLATE, Items.DIAMOND_SWORD, Items.GLASS, Items.APPLE, Items.TNT, Items.TOTEM_OF_UNDYING, Items.TARGET, Items.AMETHYST_SHARD, Items.STICK},
            {Items.CLOCK, Items.PINK_DYE, Items.WHITE_WOOL, Items.WATER_BUCKET, Items.GLOWSTONE, Items.ENDER_EYE},
            {Items.LEATHER_CHESTPLATE, Items.ELYTRA, Items.AMETHYST_BLOCK, Items.DRAGON_HEAD, Items.PAPER, Items.BOOK, Items.SHIELD, Items.CAMPFIRE, Items.GLASS_PANE, Items.PAINTING},
            {Items.FIREWORK_ROCKET},
            {Items.SPYGLASS, Items.ENDER_EYE, Items.IRON_BOOTS, Items.GOLDEN_BOOTS, Items.OAK_SIGN, Items.RED_BANNER, Items.BARRIER},
            {Items.NETHERITE_SWORD, Items.GOLDEN_APPLE, Items.PURPLE_WOOL, Items.ENDER_CHEST, Items.PLAYER_HEAD}};
    private final Screen parent;
    private static int tab;
    private int left, top, cw, ch;
    private net.minecraft.client.gui.widget.TextFieldWidget search;
    private static final java.util.Set<String> HUD_TEXT = java.util.Set.of("FPS", "Tıklama Hızı", "Koordinat", "Yön", "Gecikme",
            "Hız", "Saat", "Gün", "Sunucu", "Bellek", "Blok Adı", "Eşya Sayacı", "Ölüm Bilgisi", "At Bilgisi", "Zırh Barı",
            "Hedef Canı", "TNT Sayacı", "Totem Sayacı", "Koşu Yazısı", "İşaret Noktası");

    private String label(String n) {
        if (n.equals("!store")) return "Mod Mağazası";
        if (n.equals("!skin")) return "Skin ve Pelerin";
        if (n.startsWith("#")) return n.equals("#swords") ? "Kılıçlar" : n.equals("#items") ? "PvP Eşyaları" : "Bloklar";
        for (String[] o : VexoraClient.CHOICES)
            if (n.equals("@" + o[0])) return o[1];
        return n;
    }

    /** {tab, index} of the cards on screen: the current tab, or every match while searching. */
    private java.util.List<int[]> shown() {
        var list = new java.util.ArrayList<int[]>();
        var tr = java.util.Locale.forLanguageTag("tr");
        String q = search == null ? "" : search.getText().toLowerCase(tr);
        for (int t = 0; t < CARDS.length; t++)
            for (int i = 0; i < CARDS[t].length && list.size() < 16; i++)
                if (q.isEmpty() ? t == tab : label(CARDS[t][i]).toLowerCase(tr).contains(q)) list.add(new int[]{t, i});
        return list;
    }

    public MenuScreen(Screen parent) {
        super(Text.literal("VEXORA CLIENT"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int w = Math.min(width - 8, 440), h = Math.min(height - 8, 270);
        left = (width - w) / 2;
        top = (height - h) / 2;
        cw = (w - 92) / 4;
        ch = (h - 36) / 4;
        String old = search == null ? "" : search.getText();
        search = addDrawableChild(new net.minecraft.client.gui.widget.TextFieldWidget(textRenderer,
                left + cw * 4 - 92, top + 5, 90, 16, Ui.t("Ara")));
        search.setSuggestion(old.isEmpty() ? "Ara..." : "");
        search.setText(old);
        search.setChangedListener(v -> search.setSuggestion(v.isEmpty() ? "Ara..." : ""));
    }

    private static void panel(DrawContext c, int x, int y, int w, int h, int a, int b) {
        Ui.box(c, x, y, w, h, a, b);
    }

    @Override
    public void render(net.minecraft.client.util.math.MatrixStack matrices_, int mx, int my, float delta) {
        var c = new com.vexora.DrawContext(matrices_);
        c.fillGradient(0, 0, width, height, 0x90180A38, 0x90081C48);
        int w = cw * 4 + 92, h = ch * 4 + 36;
        panel(c, left, top, w, h, 0xF4100B1F, 0xF40B1026);
        c.drawTextWithShadow(textRenderer, Ui.t("§dVEXORA"), left + 26, top + 9, 0xFFFFFF);
        panel(c, left + 90 + 0, top + 4, 62, 18, 0xFF6D3BE0, 0xFF3A5BE0);
        c.drawCenteredTextWithShadow(textRenderer, Ui.t("HUD Taşı"), left + 121, top + 9, 0xFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer, "✕", left + w - 13, top + 9, 0xFF8FA8);
        for (int i = 0; i < TABS.length; i++) {
            int y = top + 28 + i * 24;
            if (i == tab) panel(c, left + 5, y, 80, 21, 0xFF7C3AED, 0xFF3B66F5);
            c.drawTextWithShadow(textRenderer, Ui.t(TABS[i]), left + 13, y + 7, i == tab ? 0xFFFFFF : 0x8E86B8);
        }
        Ui.logo(c, left + 5, top + 4, 18, 1, 1, 1, 1);
        var cards = shown();
        for (int i = 0; i < cards.size(); i++) {
            int t = cards.get(i)[0], k = cards.get(i)[1];
            String n = CARDS[t][k], label = label(n), state;
            boolean lit = true;
            if (n.equals("!store")) {
                state = "Aç";
            } else if (n.equals("!skin")) {
                state = "Aç";
            } else if (n.startsWith("#")) {
                lit = client.getResourcePackManager().getEnabledNames().contains("vexora:" + n.substring(1));
                state = lit ? "Açık" : "Kapalı";
            } else if (n.startsWith("@")) {
                state = "";
                for (String[] o : VexoraClient.CHOICES)
                    if (o[0].equals(n.substring(1))) state = o[2 + VexoraClient.index(o[0])];
            } else {
                lit = VexoraClient.on(n);
                state = lit ? "Açık" : "Kapalı";
            }
            int x = left + 90 + i % 4 * cw, y = top + 28 + i / 4 * ch;
            panel(c, x, y, cw - 4, ch - 4, 0xFF1A1433, 0xFF141B38);
            if (ch >= 50) c.drawItem(new ItemStack(ICONS[t][k]), x + cw / 2 - 10, y + 4);
            var m = c.getMatrices();
            m.push();
            float s = Math.min(1f, (cw - 8f) / textRenderer.getWidth(Ui.t(label)));
            m.translate(x + (cw - 4) / 2f, y + ch - 28, 0);
            m.scale(s, s, 1);
            c.drawCenteredTextWithShadow(textRenderer, Ui.t(label), 0, 0, 0xEDE9FF);
            m.pop();
            if (HUD_TEXT.contains(n)) c.drawTextWithShadow(textRenderer, "⚙", x + cw - 14, y + 3, 0xC9B8FF);
            panel(c, x + 4, y + ch - 18, cw - 12, 12, lit ? 0xFF6D3BE0 : 0xFF2A2545, lit ? 0xFF3A5BE0 : 0xFF232040);
            c.drawCenteredTextWithShadow(textRenderer, Ui.t(state), x + (cw - 4) / 2, y + ch - 16, lit ? 0xFFFFFF : 0x8E86B8);
        }
        super.render(c.getMatrices(), mx, my, delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        setFocused(null);
        int w = cw * 4 + 92;
        if (my >= top && my < top + 24) {
            if (mx >= left + w - 22) close();
            else if (mx >= left + 90 && mx < left + 152 && client.player != null) client.setScreen(new EditScreen(this));
            return true;
        }
        for (int i = 0; i < TABS.length; i++)
            if (mx >= left && mx < left + 88 && my >= top + 28 + i * 24 && my < top + 49 + i * 24) {
                tab = i;
                search.setText("");
            }
        var cards = shown();
        for (int i = 0; i < cards.size(); i++) {
            int x = left + 90 + i % 4 * cw, y = top + 28 + i / 4 * ch;
            if (mx < x || mx >= x + cw - 4 || my < y || my >= y + ch - 4) continue;
            String n = CARDS[cards.get(i)[0]][cards.get(i)[1]];
            if (HUD_TEXT.contains(n) && mx >= x + cw - 20 && my < y + 16) {
                client.setScreen(new SettingsScreen(this, n));
                return true;
            }
            if (n.equals("!skin")) {
                client.setScreen(new SkinScreen(this));
                return true;
            }
            if (n.equals("!store")) client.setScreen(new ModStore(this));
            else if (n.startsWith("#")) {
                var packs = client.getResourcePackManager();
                var names = new java.util.ArrayList<>(packs.getEnabledNames());
                String id = "vexora:" + n.substring(1);
                if (!names.remove(id)) names.add(id);
                packs.setEnabledProfiles(names);
                client.options.refreshResourcePacks(packs);
            } else if (!n.startsWith("@")) VexoraClient.toggle(n);
            else for (String[] o : VexoraClient.CHOICES)
                if (o[0].equals(n.substring(1))) {
                    VexoraClient.config.setProperty(o[0], "" + (VexoraClient.index(o[0]) + 1) % (o.length - 2));
                    VexoraClient.save();
                }
        }
        return true;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
