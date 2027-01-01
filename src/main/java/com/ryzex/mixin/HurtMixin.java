package com.ryzex.mixin;

import com.ryzex.Ryzex;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.render.GameRenderer.class)
public class HurtMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void ryzextiltViewWhenHurt(MatrixStack m, float delta, CallbackInfo ci) {
        if (Ryzex.get("hurt", 0) == 1) ci.cancel();
    }
}
