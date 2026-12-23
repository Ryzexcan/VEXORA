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
        return (border >>> 24) >= 0xF0 ? 0xFF9F85FF : 0x228B7BD8;
    }

    @ModifyVariable(method = {"boxBorder", "pill"}, at = @At("HEAD"), argsOnly = true, ordinal = 6, remap = false)
    private static int neon(int border) {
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
