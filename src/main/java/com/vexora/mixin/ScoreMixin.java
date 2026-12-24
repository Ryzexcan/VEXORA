package com.vexora.mixin;


import com.vexora.VexoraClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(net.minecraft.client.gui.hud.InGameHud.class)
public class ScoreMixin {
    @Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void vexora(net.minecraft.client.util.math.MatrixStack ctx, net.minecraft.scoreboard.ScoreboardObjective o, CallbackInfo ci) {
        if (VexoraClient.on("Skor Kapat")) ci.cancel();
    }
}
