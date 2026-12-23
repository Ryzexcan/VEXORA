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
        for (String[] p : PACKS)
            ResourceManagerHelper.registerBuiltinResourcePack(new Identifier("vexora_ek", p[0]), mod,
                    Text.literal("VEXORA " + p[1]), ResourcePackActivationType.NORMAL);
    }

    public PackScreen(Screen parent) {
        super(Text.literal("Daha Fazla Paket"));
        this.parent = parent;
    }

    private Text label(String[] p) {
        boolean on = client.getResourcePackManager().getEnabledNames().contains("vexora_ek:" + p[0]);
        return Text.literal(p[1] + (on ? ": Açık" : ": Kapalı"));
    }

    @Override
    protected void init() {
        for (int i = 0; i < PACKS.length; i++) {
            String[] p = PACKS[i];
            addDrawableChild(ButtonWidget.builder(label(p), b -> {
                var manager = client.getResourcePackManager();
                var names = new ArrayList<>(manager.getEnabledNames());
                if (!names.remove("vexora_ek:" + p[0])) names.add("vexora_ek:" + p[0]);
                manager.setEnabledProfiles(names);
                client.options.refreshResourcePacks(manager);
            }).dimensions(width / 2 - 154 + i % 2 * 156, 30 + i / 2 * 24, 152, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Geri"), b -> close())
                .dimensions(width / 2 - 60, 34 + (PACKS.length + 1) / 2 * 24, 120, 20).build());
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
