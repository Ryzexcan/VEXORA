package com.vexoraek;

import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;

public class PackScreen extends Screen {
    private static final String[][] PACKS = {
            {"rushcraft", "RushCraft"}, {"navelya", "Navelya"}, {"avenor", "AvenorCraft"}, {"boxpvp", "BoxPvP"}, {"elybox", "ElyBox"},
            {"sw_red", "Kızıl Kılıçlar"},
            {"sw_blue", "Buz Kılıçlar"},
            {"sw_green", "Zümrüt Kılıçlar"},
            {"sw_pink", "Pembe Kılıçlar"},
            {"sw_gold", "Altın Kılıçlar"},
            {"bl_neon", "Neon Yün"},
            {"bl_soft", "Pastel Yün"},
            {"it_neon", "Neon PvP Eşyaları"}};
    private final Screen parent;

    public static void register() {
        var mod = FabricLoader.getInstance().getModContainer("vexora_ek").orElseThrow();
        for (String[] f : FontScreen.FONTS)
            ResourceManagerHelper.registerBuiltinResourcePack(new Identifier("vexora_ek", f[0]), mod,
                    Text.literal("VEXORA " + f[1]), ResourcePackActivationType.NORMAL);
        for (String[] p : PACKS)
            ResourceManagerHelper.registerBuiltinResourcePack(new Identifier("vexora_ek", p[0]), mod,
                    Text.literal("VEXORA " + p[1]), ResourcePackActivationType.NORMAL);
    }

    public PackScreen(Screen parent) {
        super(Text.literal("Daha Fazla Paket"));
        this.parent = parent;
    }

    private static int page;

    /** Every VEXORA pack, from the main mod and from this one. */
    private java.util.List<net.minecraft.resource.ResourcePackProfile> packs() {
        var first = java.util.List.of("vexora_ek:navelya", "vexora_ek:rushcraft", "vexora_ek:avenor", "vexora_ek:boxpvp", "vexora_ek:elybox");
        return client.getResourcePackManager().getProfiles().stream().filter(p -> p.getName().startsWith("vexora") && !p.getName().contains(":font_"))
                .sorted(java.util.Comparator.comparingInt(p -> first.contains(p.getName()) ? first.indexOf(p.getName()) : first.size()))
                .toList();
    }

    private Text label(net.minecraft.resource.ResourcePackProfile p) {
        boolean on = client.getResourcePackManager().getEnabledNames().contains(p.getName());
        String name = p.getDisplayName().getString().replace("VEXORA ", "");
        return Text.literal((on ? "✓ " : "") + name);
    }

    @Override
    protected void init() {
        var all = packs();
        int pages = Math.max(1, (all.size() + 11) / 12);
        page = Math.floorMod(page, pages);
        for (int i = 0; i < 12 && page * 12 + i < all.size(); i++) {
            var p = all.get(page * 12 + i);
            addDrawableChild(ButtonWidget.builder(label(p), b -> {
                var manager = client.getResourcePackManager();
                var names = new ArrayList<>(manager.getEnabledNames());
                if (!names.remove(p.getName())) names.add(p.getName());
                manager.setEnabledProfiles(names);
                client.options.refreshResourcePacks(manager);
                clearAndInit();
            }).dimensions(width / 2 - 154 + i % 2 * 156, 30 + i / 2 * 24, 152, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Sayfa " + (page + 1) + "/" + pages), b -> {
            page++;
            clearAndInit();
        }).dimensions(width / 2 + 2, 178, 152, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Geri"), b -> close()).dimensions(width / 2 - 154, 178, 152, 20).build());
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
