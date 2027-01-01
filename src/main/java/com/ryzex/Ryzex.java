package com.ryzex;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

public class Ryzex implements ClientModInitializer {
    public static final String[][] PACKS = {{"navelya", "Navelya"}, {"avenor", "AvenorCraft"}, {"rush", "RushCraft"}};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("ryzex.properties");
    private static final Properties P = new Properties();

    public static int get(String key, int def) {
        try {
            return Integer.parseInt(P.getProperty(key, "" + def));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static void set(String key, int value) {
        P.setProperty(key, "" + value);
        try (Writer out = Files.newBufferedWriter(FILE)) {
            P.store(out, null);
        } catch (IOException e) {
            System.err.println("Ryzex ayar kaydedilemedi: " + e);
        }
    }

    /** Purple to blue light that moves along the letters. */
    public static int neon(float offset) {
        double k = (Math.sin(System.currentTimeMillis() / 600.0 + offset) + 1) / 2;
        return (int) (200 - 130 * k) << 16 | (int) (90 + 70 * k) << 8 | 255;
    }

    public static Text plain(String s) {
        return Text.literal(s).setStyle(Style.EMPTY.withFont(new Identifier("ryzex", "ui")));
    }

    public static Text glow(String s) {
        MutableText all = Text.empty();
        for (int i = 0; i < s.length(); i++) {
            int color = neon(i * 0.3f);
            all.append(Text.literal(String.valueOf(s.charAt(i)))
                    .setStyle(Style.EMPTY.withFont(new Identifier("ryzex", "ui")).withColor(color)));
        }
        return all;
    }

    public static String hudText(String id) {
        if (id.equals("date")) return LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        var server = MinecraftClient.getInstance().getCurrentServerEntry();
        return server == null ? "Tek oyunculu" : server.address;
    }

    public static void hud(MatrixStack m) {
        var font = MinecraftClient.getInstance().textRenderer;
        String[] ids = {"ip", "date"};
        for (int i = 0; i < ids.length; i++)
            if (get(ids[i], 1) == 1)
                font.drawWithShadow(m, glow(hudText(ids[i])), get(ids[i] + "x", 5), get(ids[i] + "y", 5 + i * 12), 0xFFFFFF);
    }

    @Override
    public void onInitializeClient() {
        if (Files.exists(FILE)) {
            try (Reader in = Files.newBufferedReader(FILE)) {
                P.load(in);
            } catch (IOException e) {
                System.err.println("Ryzex ayar okunamadi: " + e);
            }
        }
        var mod = FabricLoader.getInstance().getModContainer("ryzex").orElseThrow();
        for (String[] pack : PACKS)
            ResourceManagerHelper.registerBuiltinResourcePack(new Identifier("ryzex", pack[0]), mod, Text.literal(pack[1]),
                    ResourcePackActivationType.NORMAL);
        KeyBinding key = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("Ryzex Menü", GLFW.GLFW_KEY_RIGHT_SHIFT, "Ryzex Community"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.wasPressed()) mc.setScreen(new Menu());
        });
        HudRenderCallback.EVENT.register((m, delta) -> {
            var mc = MinecraftClient.getInstance();
            if (!mc.options.hudHidden && !mc.options.debugEnabled && !(mc.currentScreen instanceof Menu)) hud(m);
        });
    }
}
