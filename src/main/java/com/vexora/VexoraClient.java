package com.vexora;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class VexoraClient implements ClientModInitializer {
    public static final String[] MODS = {"FPS", "CPS", "Koordinat", "Tuslar", "Zirh", "Ping", "Otomatik Kosu", "Parlak Gorus"};
    public static final Properties config = new Properties();
    public static final List<Long> left = new ArrayList<>(), right = new ArrayList<>();
    public static boolean zooming;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("vexora.properties");
    private boolean sprinted, bright;

    public static boolean on(String name) {
        return Boolean.parseBoolean(config.getProperty(name, "true"));
    }

    public static void toggle(String name) {
        config.setProperty(name, String.valueOf(!on(name)));
        try (Writer w = Files.newBufferedWriter(FILE)) { config.store(w, null); }
        catch (IOException e) { System.err.println("Ayar kaydedilemedi: " + e); }
    }

    @Override
    public void onInitializeClient() {
        config.setProperty("Otomatik Kosu", "false");
        config.setProperty("Parlak Gorus", "false");
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) { config.load(r); }
            catch (IOException e) { System.err.println("Ayar okunamadi: " + e); }
        }
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("VEXORA Menu", GLFW.GLFW_KEY_RIGHT_SHIFT, "VEXORA"));
        KeyBinding zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding("Zoom", GLFW.GLFW_KEY_C, "VEXORA"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            zooming = zoom.isPressed();
            while (menu.wasPressed()) mc.setScreen(new MenuScreen(null));
            if (mc.player == null) return;
            if (on("Otomatik Kosu")) {
                mc.options.sprintKey.setPressed(true);
                sprinted = true;
            } else if (sprinted) {
                mc.options.sprintKey.setPressed(false);
                sprinted = false;
            }
            if (on("Parlak Gorus")) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
                bright = true;
            } else if (bright) {
                mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
                bright = false;
            }
        });

        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (screen instanceof GameMenuScreen) {
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("VEXORA"),
                        b -> mc.setScreen(new MenuScreen(screen))).dimensions(5, 5, 90, 20).build());
            }
        });

        HudRenderCallback.EVENT.register((ctx, delta) -> draw(ctx));
    }

    private void draw(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.options.debugEnabled) return;
        long now = System.currentTimeMillis();
        left.removeIf(t -> now - t > 1000);
        right.removeIf(t -> now - t > 1000);
        int y = 5;
        if (on("FPS")) y = line(ctx, "FPS: " + mc.getCurrentFps(), y);
        if (on("CPS")) y = line(ctx, "CPS: " + left.size() + " | " + right.size(), y);
        if (on("Koordinat")) y = line(ctx, "XYZ: " + mc.player.getBlockPos().toShortString()
                + " " + mc.player.getHorizontalFacing().asString(), y);
        if (on("Ping") && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) y = line(ctx, "Ping: " + entry.getLatency() + " ms", y);
        }
        if (on("Tuslar")) {
            key(ctx, "W", mc.options.forwardKey, 27, y);
            key(ctx, "A", mc.options.leftKey, 5, y + 22);
            key(ctx, "S", mc.options.backKey, 27, y + 22);
            key(ctx, "D", mc.options.rightKey, 49, y + 22);
        }
        if (on("Zirh")) {
            int ay = ctx.getScaledWindowHeight() / 2 - 36;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack s = mc.player.getEquippedStack(slot);
                if (s.isEmpty()) continue;
                int x = ctx.getScaledWindowWidth() - 22;
                ctx.drawItem(s, x, ay);
                ctx.drawItemInSlot(mc.textRenderer, s, x, ay);
                ay += 18;
            }
        }
    }

    private int line(DrawContext ctx, String text, int y) {
        ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, 5, y, 0xFFFFFF);
        return y + 11;
    }

    private void key(DrawContext ctx, String label, KeyBinding k, int x, int y) {
        ctx.fill(x, y, x + 20, y + 20, k.isPressed() ? 0xC0FFFFFF : 0x80000000);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, label, x + 10, y + 6, 0xFFFFFF);
    }
}
