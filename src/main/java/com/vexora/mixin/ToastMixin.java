package com.vexora.mixin;

import com.vexora.VexoraClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(net.minecraft.client.toast.ToastManager.class)
public class ToastMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void vexora(net.minecraft.client.toast.Toast toast, CallbackInfo ci) {
        if (VexoraClient.on("Bildirim Kapat")) ci.cancel();
    }
}
