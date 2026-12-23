package com.vexora.mixin;

import com.vexora.VexoraClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class ViewMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void hurt(MatrixStack matrices, float delta, CallbackInfo ci) {
        if (VexoraClient.on("Sarsıntı Kapat")) ci.cancel();
    }
}
