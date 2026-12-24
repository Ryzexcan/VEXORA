package com.vexora;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.WorldRenderer;

import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.minecraft.util.Identifier;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class VexoraClient implements ClientModInitializer {
    public static final String[] MODS = {"FPS", "Tıklama Hızı", "Koordinat", "Yön", "Gecikme", "Hız", "Saat", "Gün",
            "Sunucu", "Bellek", "Tuşlar", "Zırh", "Efektler", "Koşu Yazısı",
            "Otomatik Koşu", "Otomatik Eğilme", "Parlak Görüş", "Sarsıntı Kapat", "Ateş Kapat", "Yakınlaştır", "Yağmur Kapat",
            "Hedef Canı", "Blok Adı", "TNT Sayacı", "Totem Sayacı", "Eşya Sayacı", "Ölüm Bilgisi", "İşaret Noktası", "At Bilgisi",
            "Vuruş Kutusu", "Blok Çerçevesi", "Düşürme Kilidi", "Sis Kapat", "Bildirim Kapat", "Boss Bar Kapat", "Skor Kapat",
            "Saldırı Göstergesi", "Zırh Barı", "Otomatik HUD Gizle", "Zırh Gizle", "Elitra Gizle", "Hareket Bulanıklığı", "FPS Modu", "Serbest Kamera", "Özel Ana Menü"};
    private static final Set<String> OFF = Set.of("Vuruş Kutusu", "Blok Çerçevesi", "Düşürme Kilidi", "İşaret Noktası", "Yağmur Kapat",
            "Zırh Gizle", "Elitra Gizle", "Hareket Bulanıklığı", "FPS Modu", "Serbest Kamera", "Otomatik HUD Gizle", "Zırh Barı");
    public static String death;
    private boolean boxes;
    public static final String[][] CHOICES = {
            {"time", "Zaman", "Normal", "Gündüz", "Gün Batımı", "Gece"},
            {"cross", "Nişangah", "Normal", "Artı", "Nokta", "Kare"},
            {"color", "Renk", "Beyaz", "Mor", "Mavi", "Yeşil", "Kırmızı"},
            {"size", "Boyut", "Küçük", "Orta", "Büyük"},
            {"sat", "Renkler", "Normal", "Soluk", "Canlı"},
            {"fog", "Sis", "Normal", "Kapalı", "Yakın", "Orta", "Uzak"}};

    public static int index(String key) {
        return Integer.parseInt(config.getProperty(key, "0"));
    }

    public static long time() {
        return new long[]{-1, 6000, 12500, 18000}[index("time")];
    }
    public static final Properties config = new Properties();
    public static final List<Long> left = new ArrayList<>(), right = new ArrayList<>();
    public static boolean zooming;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("vexora.properties");
    private boolean sprinted, sneaked, bright;

    public static boolean on(String name) {
        boolean def = !(OFF.contains(name) || name.startsWith("Otomatik") || name.endsWith("Kapat") || name.equals("Parlak Görüş"));
        return Boolean.parseBoolean(config.getProperty(name, String.valueOf(def)));
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) { config.store(w, null); }
        catch (IOException e) { System.err.println("Ayar kaydedilemedi: " + e); }
    }

    public static void toggle(String name) {
        config.setProperty(name, String.valueOf(!on(name)));
        var me = MinecraftClient.getInstance().player;
        if (name.equals("İşaret Noktası") && on(name) && me != null)
            config.setProperty("waypoint", me.getBlockPos().getX() + " " + me.getBlockPos().getY() + " " + me.getBlockPos().getZ());
        save();
    }

    @Override
    public void onInitializeClient() {
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) { config.load(r); }
            catch (IOException e) { System.err.println("Ayar okunamadı: " + e); }
        }
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("VEXORA Menü", GLFW.GLFW_KEY_RIGHT_SHIFT, "VEXORA CLIENT"));
        KeyBinding zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding("Yakınlaştır", GLFW.GLFW_KEY_C, "VEXORA CLIENT"));

        for (String id : new String[]{"swords", "items", "blocks"})
            ResourceManagerHelper.registerBuiltinResourcePack(new Identifier("vexora", id),
                    FabricLoader.getInstance().getModContainer("vexora").orElseThrow(), Text.literal("VEXORA " + id),
                    ResourcePackActivationType.NORMAL);
        if (config.getProperty("skin") != null) Skins.load(config.getProperty("skin"));
        config.setProperty("Serbest Kamera", "false");
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (on("Özel Ana Menü") && mc.currentScreen != null && mc.currentScreen.getClass() == TitleScreen.class)
                mc.setScreen(new VexoraTitle());
            Extras.tick(mc);
            zooming = on("Yakınlaştır") && zoom.isPressed();
            while (menu.wasPressed()) mc.setScreen(new MenuScreen(null));
            if (mc.player == null) return;
            if (mc.player.isDead()) death = mc.player.getBlockPos().toShortString();
            if (on("Vuruş Kutusu") != boxes) {
                boxes = on("Vuruş Kutusu");
                mc.getEntityRenderDispatcher().setRenderHitboxes(boxes);
            }
            sprinted = hold(mc.options.sprintKey, on("Otomatik Koşu"), sprinted);
            sneaked = hold(mc.options.sneakKey, on("Otomatik Eğilme"), sneaked);
            if (on("Parlak Görüş")) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
                bright = true;
            } else if (bright) {
                mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
                bright = false;
            }
        });

        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (screen instanceof GameMenuScreen || screen instanceof TitleScreen) {
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("§dVEXORA §9CLIENT"),
                        b -> mc.setScreen(new MenuScreen(screen))).dimensions(5, 5, 100, 20).build());
                if (screen instanceof GameMenuScreen)
                    ScreenEvents.afterRender(screen).register((s, c, mx, my, d) -> Ui.logo(new DrawContext(c), 31, 30, 48, 1, 1, 1, 0.95f));
            }
        });

        WorldRenderEvents.BLOCK_OUTLINE.register((world, o) -> {
            if (!on("Blok Çerçevesi")) return true;
            var shape = o.blockState().getOutlineShape(world.world(), o.blockPos());
            if (shape.isEmpty()) return true;
            var box = shape.getBoundingBox().offset(o.blockPos()).offset(-o.cameraX(), -o.cameraY(), -o.cameraZ()).expand(0.002);
            WorldRenderer.drawBox(world.matrixStack(), world.consumers().getBuffer(RenderLayer.getLines()), box, 0.65f, 0.4f, 1f, 1f);
            return false;
        });

        HudRenderCallback.EVENT.register((ms_ctx, delta) -> {
            var ctx = new com.vexora.DrawContext(ms_ctx);
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden || mc.options.debugEnabled
                    || mc.currentScreen instanceof EditScreen
                    || (on("Otomatik HUD Gizle") && mc.currentScreen != null)) return;
            Hud.render(ctx);
        });
    }

    private static boolean hold(KeyBinding key, boolean want, boolean held) {
        if (want) key.setPressed(true);
        else if (held) key.setPressed(false);
        return want;
    }
}
