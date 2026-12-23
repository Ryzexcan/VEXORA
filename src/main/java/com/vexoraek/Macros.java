package com.vexoraek;

import net.minecraft.client.MinecraftClient;

public class Macros {
    public static final int COUNT = 6;
    private static long last;

    /** Sends one line per press; the one second gap keeps it from spamming a server. */
    public static void send(int i) {
        MinecraftClient mc = MinecraftClient.getInstance();
        String line = Config.text("macro" + i).trim();
        long now = System.currentTimeMillis();
        if (mc.player == null || line.isEmpty() || now - last < 1000) return;
        last = now;
        if (line.startsWith("/")) mc.player.networkHandler.sendChatCommand(line.substring(1));
        else mc.player.networkHandler.sendChatMessage(line);
    }
}
