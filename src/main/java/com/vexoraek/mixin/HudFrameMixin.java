package com.vexoraek.mixin;

import com.vexoraek.Config;
import com.vexoraek.EkHud;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.vexora.Hud", remap = false)
public class HudFrameMixin {
    @Inject(method = "render", at = @At("HEAD"), remap = false)
    private static void start(CallbackInfo ci) {
        EkHud.drawingTheirs = true;
    }

    @Inject(method = "render", at = @At("RETURN"), remap = false)
    private static void end(CallbackInfo ci) {
        EkHud.drawingTheirs = false;
    }

    /** Skips see-through background rectangles when frames are off; solid bars stay. */
    @Redirect(method = {"render", "key"}, require = 0, remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/class_332;method_25294(IIIII)V"))
    private static void fill(DrawContext c, int x1, int y1, int x2, int y2, int color) {
        if (Config.get("noframe", 0) == 0 || (color >>> 24) >= 0xE0) c.fill(x1, y1, x2, y2, color);
    }
}
