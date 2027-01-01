package com.ryzex.mixin;

import com.ryzex.Ryzex;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.gui.hud.InGameOverlayRenderer.class)
public class OverlayMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true)
    private static void ryzexrenderFireOverlay(MinecraftClient client, MatrixStack m, CallbackInfo ci) {
        if (Ryzex.get("fire", 0) == 1) ci.cancel();
    }
    @Inject(method = "renderUnderwaterOverlay", at = @At("HEAD"), cancellable = true)
    private static void ryzexrenderUnderwaterOverlay(MinecraftClient client, MatrixStack m, CallbackInfo ci) {
        if (Ryzex.get("water", 0) == 1) ci.cancel();
    }
    @Inject(method = "renderInWallOverlay", at = @At("HEAD"), cancellable = true)
    private static void ryzexrenderInWallOverlay(net.minecraft.client.texture.Sprite s, MatrixStack m, CallbackInfo ci) {
        if (Ryzex.get("wall", 0) == 1) ci.cancel();
    }
}
