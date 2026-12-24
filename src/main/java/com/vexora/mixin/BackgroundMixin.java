package com.vexora.mixin;

import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class BackgroundMixin {
    @Inject(method = "renderBackgroundTexture", at = @At("HEAD"), cancellable = true)
    private void vexora(net.minecraft.client.util.math.MatrixStack c_, CallbackInfo ci) {
        var c = new com.vexora.DrawContext(c_);
        Screen s = (Screen) (Object) this;
        c.fillGradient(0, 0, s.width, s.height, 0xFF1A0B36, 0xFF0A1740);
        ci.cancel();
    }
}
