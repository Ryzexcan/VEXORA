package com.vexoraek.mixin;

import com.vexoraek.Config;
import com.vexoraek.FreeCam;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.world.ClientWorld.Properties.class)
public class HourMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void hour(CallbackInfoReturnable<Long> cir) {
        int h = Config.get("hour", -1);
        if (h >= 0) cir.setReturnValue((h + 18) % 24 * 1000L);
    }
}
