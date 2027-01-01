package com.ryzex.mixin;

import com.ryzex.Ryzex;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.render.BackgroundRenderer.class)
public class FogMixin {
    @Inject(method = "applyFog", at = @At("TAIL"), cancellable = true)
    private static void ryzexapplyFog(net.minecraft.client.render.Camera camera, net.minecraft.client.render.BackgroundRenderer.FogType type, float view, boolean thick, float delta, CallbackInfo ci) {
        int color = Ryzex.get("fogcolor", 0), far = Ryzex.get("fog", 0);
        if (color > 0) {
            int rgb = new int[]{0, 0x8A3CFF, 0x3A6CFF, 0xE0303C, 0x35C860, 0xFF5CC0, 0xF0F0F0, 0x08080C}[color];
            com.mojang.blaze3d.systems.RenderSystem.setShaderFogColor((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f);
        }
        if (far == 0) return;
        float end = far == 13 ? 1000000f : far * 16f;
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(end * 0.25f);
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(end);
    }
}
