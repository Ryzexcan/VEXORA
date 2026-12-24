package com.vexora.mixin;


import com.vexora.VexoraClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(net.minecraft.client.gui.hud.InGameHud.class)
public class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void vexora(net.minecraft.client.util.math.MatrixStack ctx_, CallbackInfo ci) {
        var ctx = new com.vexora.DrawContext(ctx_);
        if (VexoraClient.index("cross") > 0 && net.minecraft.client.MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) { com.vexora.Hud.crosshair(ctx); ci.cancel(); }
    }
}
