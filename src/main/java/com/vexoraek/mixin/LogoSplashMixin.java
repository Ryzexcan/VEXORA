package com.vexoraek.mixin;

import com.vexoraek.Config;
import com.vexoraek.FreeCam;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.gui.screen.SplashOverlay.class)
public class LogoSplashMixin {
    @Shadow private long reloadCompleteTime;
    @Unique private static net.minecraft.util.Identifier vexoraLogo;

    @Inject(method = "render", at = @At("TAIL"))
    private void logo(DrawContext c, int mx, int my, float delta, CallbackInfo ci) {
        if (vexoraLogo == null) {
            try (var in = LogoSplashMixin.class.getResourceAsStream("/assets/vexora/textures/logo.png")) {
                if (in == null) return;
                var id = new net.minecraft.util.Identifier("vexora_ek", "splash_logo");
                net.minecraft.client.MinecraftClient.getInstance().getTextureManager().registerTexture(id,
                        new net.minecraft.client.texture.NativeImageBackedTexture(net.minecraft.client.texture.NativeImage.read(in)));
                vexoraLogo = id;
            } catch (java.io.IOException e) {
                System.err.println("VEXORA logo okunamadi: " + e);
                return;
            }
        }
        float a = reloadCompleteTime < 0 ? 1f
                : Math.max(0f, 1f - (net.minecraft.util.Util.getMeasuringTimeMs() - reloadCompleteTime) / 900f);
        if (a <= 0.02f) return;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight(), size = 96;
        int bg = (int) (a * 255) << 24;
        c.fill(0, 0, w, h - 40, bg | 0x140830);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        c.setShaderColor(1, 1, 1, a);
        c.drawTexture(vexoraLogo, (w - size) / 2, (h - 40 - size) / 2, size, size, 0, 0, 256, 256, 256, 256);
        c.setShaderColor(1, 1, 1, 1);
    }
}
