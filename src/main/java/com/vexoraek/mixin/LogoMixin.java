package com.vexoraek.mixin;

import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.vexora.Ui", remap = false)
public class LogoMixin {
    /** One clean logo; the glow is part of the picture now. */
    @Inject(method = "logoGlow", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void clean(DrawContext c, int cx, int cy, int size, float alpha, float pulse, CallbackInfo ci) {
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        int n = com.vexoraek.Looks.neon(0);
        c.setShaderColor((n >> 16 & 255) / 255f, (n >> 8 & 255) / 255f, 1, Math.max(0, Math.min(1, alpha)));
        c.drawTexture(new net.minecraft.util.Identifier("vexora", "textures/logo.png"), cx - size / 2, cy - size / 2,
                size, size, 0, 0, 256, 256, 256, 256);
        c.setShaderColor(1, 1, 1, 1);
        ci.cancel();
    }
}
