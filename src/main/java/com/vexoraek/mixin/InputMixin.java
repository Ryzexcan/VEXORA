package com.vexoraek.mixin;

import com.vexoraek.Config;
import com.vexoraek.FreeCam;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.input.KeyboardInput.class)
public class InputMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void stand(boolean slow, float factor, CallbackInfo ci) {
        if (!FreeCam.on) return;
        var in = (net.minecraft.client.input.Input) (Object) this;
        in.movementForward = 0;
        in.movementSideways = 0;
        in.jumping = false;
        in.sneaking = false;
        in.pressingForward = in.pressingBack = in.pressingLeft = in.pressingRight = false;
    }
}
