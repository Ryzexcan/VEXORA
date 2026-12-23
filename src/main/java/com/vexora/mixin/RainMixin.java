package com.vexora.mixin;

import com.vexora.VexoraClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(net.minecraft.world.World.class)
public class RainMixin {
    @Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
    private void vexora(float delta, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof net.minecraft.client.world.ClientWorld && VexoraClient.on("Yağmur Kapat")) cir.setReturnValue(0f);
    }
}
