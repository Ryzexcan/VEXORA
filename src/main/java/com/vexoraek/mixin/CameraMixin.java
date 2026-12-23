package com.vexoraek.mixin;

import com.vexoraek.Config;
import com.vexoraek.FreeCam;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.render.Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setPos(double x, double y, double z);
    @Shadow private boolean thirdPerson;

    @Inject(method = "update", at = @At("TAIL"))
    private void fly(net.minecraft.world.BlockView area, net.minecraft.entity.Entity e, boolean third, boolean inverse, float delta, CallbackInfo ci) {
        if (!FreeCam.on) return;
        FreeCam.move();
        setPos(FreeCam.x, FreeCam.y, FreeCam.z);
        thirdPerson = true;
    }
}
