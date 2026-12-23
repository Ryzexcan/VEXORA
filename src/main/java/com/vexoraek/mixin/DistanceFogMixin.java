package com.vexoraek.mixin;

import com.vexoraek.Config;
import com.vexoraek.FreeCam;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.render.BackgroundRenderer.class)
public class DistanceFogMixin {
    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void fog(net.minecraft.client.render.Camera camera, net.minecraft.client.render.BackgroundRenderer.FogType type,
                            float view, boolean thick, float delta, CallbackInfo ci) {
        int d = Config.get("fog", 0);
        if (d == 0) return;
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(d * 4f);
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(d * 16f);
    }
}
