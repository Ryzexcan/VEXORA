package com.vexoraek;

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

    /** Changes a setting inside the main VEXORA mod. */
    public static void theirs(String key, String value) {
        try {
            var p = (java.util.Properties) Class.forName("com.vexora.VexoraClient").getField("config").get(null);
            p.setProperty(key, value);
        } catch (ReflectiveOperationException e) {
            System.err.println("VEXORA ayari degistirilemedi: " + e);
        }
    }

    private static Object field(Object o, String name) throws ReflectiveOperationException {
        var f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    /** The main mod has no options for these cards, so its empty settings screen is swapped for sliders. */
    private static void replaceSettings(MinecraftClient mc) {
        var s = mc.currentScreen;
        if (s != null && s.getClass().getName().equals("com.vexora.PacksScreen")) {
            try {
                mc.setScreen(new PackScreen((net.minecraft.client.gui.screen.Screen) field(s, "parent")));
            } catch (ReflectiveOperationException e) {
                System.err.println("VEXORA paket ekrani acilamadi: " + e);
            }
            return;
        }
        if (s == null || !s.getClass().getName().equals("com.vexora.SettingsScreen")) return;
        try {
            String module = (String) field(s, "module");
            var parent = (net.minecraft.client.gui.screen.Screen) field(s, "parent");
            if (module.equals("@time") || module.equals("@sat") || module.equals("@fog"))
                mc.setScreen(new SliderScreen(parent, "Atmosfer", SliderScreen.AIR));
            else if (module.equals("@cross") || module.equals("@color") || module.equals("@size"))
                mc.setScreen(new SliderScreen(parent, "Nişangah", SliderScreen.CROSS));
        } catch (ReflectiveOperationException e) {
            System.err.println("VEXORA ayar ekrani acilamadi: " + e);
        }
    }

    private static void serverIcon(net.minecraft.client.gui.DrawContext c) {
        var mc = MinecraftClient.getInstance();
        var server = mc.getCurrentServerEntry();
        if (server == null || mc.options.hudHidden || server.getFavicon() == null) return;
        try {
            var boxes = (java.util.Map<?, ?>) Class.forName("com.vexora.Hud").getField("boxes").get(null);
            int[] b = (int[]) boxes.get("Sunucu");
            if (b == null) return;
            if (!server.address.equals(iconFor)) {
                var image = net.minecraft.client.texture.NativeImage.read(new java.io.ByteArrayInputStream(server.getFavicon()));
                icon = new net.minecraft.util.Identifier("vexora_ek", "server_icon");
                mc.getTextureManager().registerTexture(icon, new net.minecraft.client.texture.NativeImageBackedTexture(image));
                iconFor = server.address;
            }
            int x = b[0] >= 18 ? b[0] - 17 : b[0] + b[2] + 1;
            c.drawTexture(icon, x, b[1] + b[3] / 2 - 8, 16, 16, 0, 0, 64, 64, 64, 64);
        } catch (ReflectiveOperationException | java.io.IOException e) {
            iconFor = server.address;
        }
    }

    @Override
    public void onInitializeClient() {
        ModTab.register();
        boolean[] started = {false};
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (started[0] || mc.getOverlay() != null) return;
            started[0] = true;
            if (Fresh.fresh) {
                for (String n : Theirs.mods())
                    Theirs.config().setProperty(n, String.valueOf(n.equals("FPS Modu") || n.equals("Özel Ana Menü")));
                Theirs.save();
            }
            if (Config.get("installed", 0) == 0) {
                Config.set("installed", 1);
                FontScreen.choose(mc, "font_poppins");
            }
        });
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (!screen.getClass().getName().equals("com.vexora.VexoraTitle")) return;
            ScreenEvents.afterRender(screen).register((s, c, mx, my, d) -> {
                boolean hot = mx >= 4 && mx < 70 && my >= h - 24 && my < h - 6;
                Theme.box(c, 4, h - 24, 66, 18, hot ? 0xF07C3AED : 0xC0150F2B, hot ? 0xF03B66F5 : 0xC0101838, 0);
                c.fill(10, h - 19, 18, h - 11, 0xFF000000 | (Looks.theme() == 0 ? Looks.neon(0) : Looks.accent(Looks.theme())));
                c.drawText(mc.textRenderer, Theme.t("Renk"), 24, h - 19, 0xFFFFFFFF, false);
                boolean fresh = mx >= 4 && mx < 84 && my >= h - 46 && my < h - 28;
                Theme.box(c, 4, h - 46, 80, 18, fresh ? 0xF07C3AED : 0xE04A22B0, fresh ? 0xF03B66F5 : 0xE02442A8, 0);
                c.drawText(mc.textRenderer, Theme.t("Yenilikler"), 16, h - 41, 0xFFFFFFFF, false);
            });
            ScreenMouseEvents.allowMouseClick(screen).register((s, mx, my, button) -> {
                if (mx >= 4 && mx < 84 && my >= h - 46 && my < h - 28) {
                    mc.setScreen(new NewScreen(s));
                    return false;
                }
                if (mx < 4 || mx >= 70 || my < h - 24 || my >= h - 6) return true;
                mc.setScreen(new ThemeScreen(s));
                return false;
            });
        });
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (!screen.getClass().getName().startsWith("com.vexora.")) return;
            for (var widget : Screens.getButtons(screen))
                if (widget instanceof net.minecraft.client.gui.widget.TextFieldWidget field) field.setY(field.getY() + 2);
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.getCurrentServerEntry() != null) lastServer = mc.getCurrentServerEntry();
        });
        HudRenderCallback.EVENT.register((c, delta) -> {
            var mc = MinecraftClient.getInstance();
            if (!mc.options.hudHidden && !mc.options.debugEnabled && !(mc.currentScreen instanceof HudScreen)) EkHud.render(c, false);
        });
        PackScreen.register();
        String[] lastFx = {""};
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            replaceSettings(mc);
            int filter = Config.get("filter", 0);
            String file = "f_" + filter + "_" + Config.get("power", 3);
            String want = mc.world == null || filter == 0 ? "" : file + mc.options.getPerspective();
            if (want.equals(lastFx[0])) return;
            lastFx[0] = want;
            if (want.isEmpty()) mc.gameRenderer.disablePostProcessor();
            else ((com.vexoraek.mixin.PostAccessor) mc.gameRenderer).vexoraEkLoad(
                    new net.minecraft.util.Identifier("vexora_ek", "shaders/post/" + file + ".json"));
        });
        HudRenderCallback.EVENT.register((c, delta) -> serverIcon(c));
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
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("Daha Fazla"),
                        x -> mc.setScreen(new MoreScreen(screen))).dimensions(2, h - 22, 76, 20).build());
            if (screen instanceof net.minecraft.client.gui.screen.DisconnectedScreen && lastServer != null) {
                var info = lastServer;
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("Tekrar Bağlan"),
                        x -> net.minecraft.client.gui.screen.ConnectScreen.connect(screen, mc,
                                net.minecraft.client.network.ServerAddress.parse(info.address), info, false))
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
