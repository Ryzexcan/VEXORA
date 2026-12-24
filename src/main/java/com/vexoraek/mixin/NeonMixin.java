package com.vexoraek.mixin;

import com.vexoraek.Config;
import com.vexoraek.Crosshair;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.vexora.Ui", remap = false)
public class NeonMixin {
    @Unique
    private static int vexoraNeon(int border) {
        // quiet outlines; only the selected or hovered element keeps a clear one
        double t = (Math.sin(System.currentTimeMillis() / 900.0) + 1) / 2;
        int rgb = (int) (165 - 90 * t) << 16 | (int) (90 + 40 * t) << 8 | 255;
        return ((border >>> 24) >= 0xF0 ? 0xE0000000 : 0x48000000) | rgb;
    }

    @Inject(method = {"box", "boxBorder", "pill"}, at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void noFrame(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if (com.vexoraek.EkHud.drawingTheirs && Config.get("noframe", 0) == 1) ci.cancel();
    }

    /** A faint light above and below the selected element. */
    @Inject(method = "boxBorder", at = @At("RETURN"), require = 0, remap = false)
    private static void glow(DrawContext c, int x, int y, int w, int h, int top, int bottom, int border,
                             org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if ((border >>> 24) < 0xC0 || w < 24) return;
        int inset = Math.min(10, h / 2);
        c.fill(x + inset, y - 1, x + w - inset, y, 0x508A6CFF);
        c.fill(x + inset, y + h, x + w - inset, y + h + 1, 0x504D7CFF);
    }

    @ModifyVariable(method = {"boxBorder", "pill"}, at = @At("HEAD"), argsOnly = true, ordinal = 6, remap = false)
    private static int neon(int border, DrawContext c, int x, int y, int w, int h, int top, int bottom, int original) {
        var screen = net.minecraft.client.MinecraftClient.getInstance().currentScreen;
        String name = screen == null ? "" : screen.getClass().getSimpleName();
        if (name.equals("VexoraTitle")) return 0;
        if ((name.equals("MenuScreen") && h <= 24) || (name.equals("AccountScreen") && h <= 30)) return 0;
        return vexoraNeon(border);
    }

    @Redirect(method = "drawText", require = 0, remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/class_332;method_27535(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;III)I"))
    private static int flat(DrawContext c, TextRenderer tr, Text text, int x, int y, int color) {
        return c.drawText(tr, text, x, y, color, false);
    }

    @Redirect(method = {"drawCenter", "drawScaledCenter"}, require = 0, remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/class_332;method_27534(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;III)V"))
    private static void flatCenter(DrawContext c, TextRenderer tr, Text text, int x, int y, int color) {
        c.drawText(tr, text, x - tr.getWidth(text) / 2, y, color, false);
    }
}
