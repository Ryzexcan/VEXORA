package com.vexoraek;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.Items;
import org.lwjgl.glfw.GLFW;

import java.util.Set;

/** Touch screens have no mouse wheel, so VEXORA's lists get up and down buttons. */
public class Ek implements ClientModInitializer {
    private static final Set<String> LISTS = Set.of("com.vexora.MenuScreen", "com.vexora.AccountScreen", "com.vexora.PacksScreen");

    @Override
    public void onInitializeClient() {
        KeyBinding[] keys = new KeyBinding[Macros.COUNT];
        for (int i = 0; i < keys.length; i++)
            keys[i] = KeyBindingHelper.registerKeyBinding(new KeyBinding("Makro " + (i + 1), GLFW.GLFW_KEY_UNKNOWN, "VEXORA CLIENT"));
        KeyBinding panel = KeyBindingHelper.registerKeyBinding(new KeyBinding("Makro Menüsü", GLFW.GLFW_KEY_M, "VEXORA CLIENT"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (panel.wasPressed()) mc.setScreen(new MacroScreen(null));
            for (int i = 0; i < keys.length; i++)
                while (keys[i].wasPressed()) Macros.send(i);
        });
        KeyBinding cam = KeyBindingHelper.registerKeyBinding(new KeyBinding("Serbest Kamera (Ek)", GLFW.GLFW_KEY_V, "VEXORA CLIENT"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (cam.wasPressed()) FreeCam.toggle();
            if (mc.world == null || mc.player == null || mc.player.hurtTime > 0) FreeCam.on = false;
        });
        HudRenderCallback.EVENT.register((c, delta) -> {
            var mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
            if (Config.get("doll", 0) == 1) InventoryScreen.drawEntity(c, 26, h - 40, 24, 30f, 0f, mc.player);
            if (Config.get("arrows", 0) == 1)
                c.drawTextWithShadow(mc.textRenderer, "Ok: " + mc.player.getInventory().count(Items.ARROW), w / 2 + 96, h - 16, 0xC9B8FF);
        });
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            String name = screen.getClass().getName();
            if (name.equals("com.vexora.MenuScreen") || name.equals("com.vexora.VexoraPauseScreen") || screen instanceof GameMenuScreen)
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("VEXORA Ek"),
                        x -> mc.setScreen(new SettingsScreen(screen))).dimensions(2, h - 22, 70, 20).build());
            if (name.equals("com.vexora.MenuScreen") || name.equals("com.vexora.VexoraPauseScreen") || screen instanceof GameMenuScreen)
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("Makrolar"),
                        x -> mc.setScreen(new MacroScreen(screen))).dimensions(74, h - 22, 60, 20).build());
            if (!LISTS.contains(screen.getClass().getName())) return;
            Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("▲"),
                    b -> screen.mouseScrolled(w / 2.0, h / 2.0, 1)).dimensions(w - 26, h / 2 - 28, 24, 24).build());
            Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("▼"),
                    b -> screen.mouseScrolled(w / 2.0, h / 2.0, -1)).dimensions(w - 26, h / 2 + 4, 24, 24).build());
        });
    }
}
