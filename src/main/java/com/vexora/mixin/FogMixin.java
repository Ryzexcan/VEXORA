package com.vexora.mixin;

import com.vexora.VexoraClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(net.minecraft.client.render.BackgroundRenderer.class)
public class FogMixin {
    @Inject(method = "applyFog", at = @At("TAIL"), cancellable = true)
    private static void vexora(net.minecraft.client.render.Camera camera, net.minecraft.client.render.BackgroundRenderer.FogType type, float view, boolean thick, float delta, CallbackInfo ci) {
        int f = VexoraClient.index("fog");
        if (f == 0) return;
        float end = new float[]{0, 100000f, 24f, 64f, 160f}[f];
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(end * 0.2f);
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(end);
    }
}
