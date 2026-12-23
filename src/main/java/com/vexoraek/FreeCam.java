package com.vexoraek;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/** A camera that flies on its own while the player stands still. Single player only. */
public class FreeCam {
    public static boolean on;
    public static double x, y, z;
    private static long last;

    public static void toggle() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        if (!on && !mc.isInSingleplayer()) {
            mc.player.sendMessage(Text.literal("Serbest kamera sadece tek oyunculuda çalışır"), true);
            return;
        }
        on = !on;
        var eye = mc.player.getEyePos();
        x = eye.x;
        y = eye.y;
        z = eye.z;
        last = System.nanoTime();
    }

    public static void move() {
        MinecraftClient mc = MinecraftClient.getInstance();
        long now = System.nanoTime();
        double step = Math.min(0.1, (now - last) / 1e9) * Config.get("fly", 3) * 4;
        last = now;
        var o = mc.options;
        double f = (o.forwardKey.isPressed() ? 1 : 0) - (o.backKey.isPressed() ? 1 : 0);
        double s = (o.leftKey.isPressed() ? 1 : 0) - (o.rightKey.isPressed() ? 1 : 0);
        double yaw = Math.toRadians(mc.player.getYaw());
        x += (-Math.sin(yaw) * f + Math.cos(yaw) * s) * step;
        z += (Math.cos(yaw) * f + Math.sin(yaw) * s) * step;
        y += ((o.jumpKey.isPressed() ? 1 : 0) - (o.sneakKey.isPressed() ? 1 : 0)) * step;
    }
}
