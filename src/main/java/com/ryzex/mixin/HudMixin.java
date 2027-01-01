package com.ryzex.mixin;

import com.ryzex.Ryzex;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.gui.hud.InGameHud.class)
public class HudMixin {
    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true)
    private void ryzexrenderOverlay(MatrixStack m, net.minecraft.util.Identifier texture, float opacity, CallbackInfo ci) {
        String p = texture.getPath();
        if (p.contains("pumpkin") && Ryzex.get("pumpkin", 0) == 1 || p.contains("powder_snow") && Ryzex.get("snow", 0) == 1) ci.cancel();
    }
    @Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true)
    private void ryzexrenderVignetteOverlay(MatrixStack m, net.minecraft.entity.Entity e, CallbackInfo ci) {
        if (Ryzex.get("vignette", 0) != 1) return;
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        ci.cancel();
    }
    @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
    private void ryzexrenderPortalOverlay(MatrixStack m, float strength, CallbackInfo ci) {
        if (Ryzex.get("portal", 0) == 1) ci.cancel();
    }
}
