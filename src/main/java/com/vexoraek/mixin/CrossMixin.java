package com.vexoraek.mixin;

import com.vexoraek.Config;
import com.vexoraek.Crosshair;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = net.minecraft.client.gui.hud.InGameHud.class, priority = 500)
public class CrossMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void cross(DrawContext c, CallbackInfo ci) {
        if (Config.get("cr_on", 0) != 1) return;
        if (net.minecraft.client.MinecraftClient.getInstance().options.getPerspective().isFirstPerson())
            Crosshair.draw(c, c.getScaledWindowWidth() / 2, c.getScaledWindowHeight() / 2);
        ci.cancel();
    }
}
