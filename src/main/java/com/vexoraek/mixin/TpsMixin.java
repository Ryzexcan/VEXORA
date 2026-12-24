package com.vexoraek.mixin;

import com.vexoraek.EkHud;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class TpsMixin {
    @Inject(method = "onWorldTimeUpdate", at = @At("TAIL"))
    private void tps(WorldTimeUpdateS2CPacket packet, CallbackInfo ci) {
        long now = System.currentTimeMillis();
        long ticks = packet.getTime() - EkHud.lastTime;
        if (now > EkHud.lastAt && ticks > 0 && ticks < 200)
            EkHud.tps = Math.min(20f, ticks * 1000f / (now - EkHud.lastAt));
        EkHud.lastTime = packet.getTime();
        EkHud.lastAt = now;
    }
}
