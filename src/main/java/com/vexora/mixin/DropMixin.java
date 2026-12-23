package com.vexora.mixin;

import com.vexora.VexoraClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(net.minecraft.client.network.ClientPlayerEntity.class)
public class DropMixin {
    @Inject(method = "dropSelectedItem", at = @At("HEAD"), cancellable = true)
    private void vexora(boolean all, CallbackInfoReturnable<Boolean> cir) {
        if (VexoraClient.on("Düşürme Kilidi")) cir.setReturnValue(false);
    }
}
