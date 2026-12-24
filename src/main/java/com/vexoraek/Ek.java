package com.vexoraek;

import com.vexora.DrawContext;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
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

    private static net.minecraft.client.network.ServerInfo lastServer;
    private static String iconFor = "";
    private static net.minecraft.util.Identifier icon;

    /** Changes a setting of the main client. */
    public static void theirs(String key, String value) {
        com.vexora.VexoraClient.config.setProperty(key, value);
    }

    private static net.minecraft.client.network.ServerInfo lastServer;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.getCurrentServerEntry() != null) lastServer = mc.getCurrentServerEntry();
        });
        HudRenderCallback.EVENT.register((ms_c, delta) -> {
            var c = new com.vexora.DrawContext(ms_c);
            var mc = MinecraftClient.getInstance();
            if (!mc.options.hudHidden && !mc.options.debugEnabled && !(mc.currentScreen instanceof HudScreen)) EkHud.render(c, false);
        });
        PackScreen.register();
        String[] lastFx = {""};
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            int filter = Config.get("filter", 0);
            String file = "f_" + filter + "_" + Config.get("power", 3);
            String want = mc.world == null || filter == 0 ? "" : file + mc.options.getPerspective();
            if (want.equals(lastFx[0])) return;
            lastFx[0] = want;
            if (want.isEmpty()) mc.gameRenderer.disablePostProcessor();
            else ((com.vexoraek.mixin.PostAccessor) mc.gameRenderer).vexoraEkLoad(
                    new net.minecraft.util.Identifier("vexora_ek", "shaders/post/" + file + ".json"));
        });
        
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
        HudRenderCallback.EVENT.register((ms_c, delta) -> {
            var c = new com.vexora.DrawContext(ms_c);
            var mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
            if (Config.get("doll", 0) == 1) InventoryScreen.drawEntity(c, 26, h - 40, 24, 30f, 0f, mc.player);
            if (Config.get("arrows", 0) == 1)
                c.drawTextWithShadow(mc.textRenderer, "Ok: " + mc.player.getInventory().count(Items.ARROW), w / 2 + 96, h - 16, 0xC9B8FF);
        });
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            String name = screen.getClass().getName();
            if (name.equals("com.vexora.MenuScreen") || screen instanceof GameMenuScreen || name.equals("com.vexora.VexoraTitle"))
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("Daha Fazla"),
                        x -> mc.setScreen(new MoreScreen(screen))).dimensions(2, h - 22, 76, 20).build());
            if (screen instanceof net.minecraft.client.gui.screen.DisconnectedScreen && lastServer != null) {
                var info = lastServer;
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("Tekrar Bağlan"),
                        x -> net.minecraft.client.gui.screen.ConnectScreen.connect(screen, mc,
                                net.minecraft.client.network.ServerAddress.parse(info.address), info))
                        .dimensions(w / 2 - 75, h - 30, 150, 20).build());
            }
            if (!LISTS.contains(screen.getClass().getName())) return;
            Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("▲"),
                    b -> screen.mouseScrolled(w / 2.0, h / 2.0, 1)).dimensions(w - 56, h - 22, 26, 20).build());
            Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("▼"),
                    b -> screen.mouseScrolled(w / 2.0, h / 2.0, -1)).dimensions(w - 28, h - 22, 26, 20).build());
        });
    }
}
