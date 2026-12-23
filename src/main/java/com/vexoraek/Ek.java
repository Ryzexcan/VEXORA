package com.vexoraek;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.Set;

/** Touch screens have no mouse wheel, so VEXORA's lists get up and down buttons. */
public class Ek implements ClientModInitializer {
    private static final Set<String> LISTS = Set.of("com.vexora.MenuScreen", "com.vexora.AccountScreen", "com.vexora.PacksScreen");

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (screen.getClass().getName().equals("com.vexora.MenuScreen"))
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("El/Sohbet"),
                        b -> mc.setScreen(new SettingsScreen(screen))).dimensions(2, h - 22, 70, 20).build());
            if (!LISTS.contains(screen.getClass().getName())) return;
            Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("▲"),
                    b -> screen.mouseScrolled(w / 2.0, h / 2.0, 1)).dimensions(w - 26, h / 2 - 28, 24, 24).build());
            Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("▼"),
                    b -> screen.mouseScrolled(w / 2.0, h / 2.0, -1)).dimensions(w - 26, h / 2 + 4, 24, 24).build());
        });
    }
}
