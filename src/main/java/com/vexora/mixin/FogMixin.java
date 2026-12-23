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
        if (VexoraClient.on("Sis Kapat")) {
            com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(100000f);
            com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(110000f);
        }
    }
}
