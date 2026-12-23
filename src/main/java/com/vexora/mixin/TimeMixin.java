package com.vexora.mixin;

import com.vexora.VexoraClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(net.minecraft.client.world.ClientWorld.Properties.class)
public class TimeMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void vexora(CallbackInfoReturnable<Long> cir) {
        long t = VexoraClient.time(); if (t >= 0) cir.setReturnValue(t);
    }
}
