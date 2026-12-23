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

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class VexoraClient implements ClientModInitializer {
    public static final String[] MODS = {"FPS", "CPS", "Koordinat", "Yön", "Ping", "Hız", "Saat", "Gün",
            "Sunucu", "RAM", "Tuşlar", "Zırh", "Efektler", "Koşu Yazısı",
            "Otomatik Koşu", "Otomatik Eğilme", "Parlak Görüş", "Sarsıntı Kapat", "Ateş Kapat", "Zoom", "Yağmur Kapat"};
    public static final String[][] CHOICES = {
            {"time", "Zaman", "Normal", "Gündüz", "Gün Batımı", "Gece"},
            {"cross", "Nişangah", "Normal", "Artı", "Nokta", "Kare"},
            {"color", "Renk", "Beyaz", "Mor", "Mavi", "Yeşil", "Kırmızı"},
            {"size", "Boyut", "Küçük", "Orta", "Büyük"}};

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
        boolean def = !(name.startsWith("Otomatik") || name.endsWith("Kapat") || name.equals("Parlak Görüş"));
        return Boolean.parseBoolean(config.getProperty(name, String.valueOf(def)));
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) { config.store(w, null); }
        catch (IOException e) { System.err.println("Ayar kaydedilemedi: " + e); }
    }

    public static void toggle(String name) {
        config.setProperty(name, String.valueOf(!on(name)));
        save();
    }

    @Override
    public void onInitializeClient() {
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) { config.load(r); }
            catch (IOException e) { System.err.println("Ayar okunamadı: " + e); }
        }
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("VEXORA Menü", GLFW.GLFW_KEY_RIGHT_SHIFT, "VEXORA CLIENT"));
        KeyBinding zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding("Zoom", GLFW.GLFW_KEY_C, "VEXORA CLIENT"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            zooming = on("Zoom") && zoom.isPressed();
            while (menu.wasPressed()) mc.setScreen(new MenuScreen(null));
            if (mc.player == null) return;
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
            }
        });

        HudRenderCallback.EVENT.register((ctx, delta) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden || mc.options.debugEnabled
                    || mc.currentScreen instanceof EditScreen) return;
            Hud.render(ctx);
        });
    }

    private static boolean hold(KeyBinding key, boolean want, boolean held) {
        if (want) key.setPressed(true);
        else if (held) key.setPressed(false);
        return want;
    }
}
