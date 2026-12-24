package com.vexoraek.mixin;

import com.vexora.DrawContext;

import com.vexoraek.Config;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(InGameHud.class)
public class HotbarMixin {
    @Unique private float vexoraX = Float.NaN;
    @Unique private long vexoraLast;

    @ModifyArg(method = "renderHotbar", require = 0, index = 1, at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/minecraft/client/gui/hud/InGameHud;drawTexture(Lnet/minecraft/client/util/math/MatrixStack;IIIIII)V"))
    private int glide(int x) {
        int speed = Config.get("hotbar", 3);
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - vexoraLast) / 1e9f);
        vexoraLast = now;
        if (speed == 0 || Float.isNaN(vexoraX) || Math.abs(x - vexoraX) > 200) vexoraX = x;
        else vexoraX += (x - vexoraX) * (1 - (float) Math.exp(-dt * speed * 7));
        return Math.round(vexoraX);
    }
}
