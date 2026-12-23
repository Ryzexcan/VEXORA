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

@Mixin(net.minecraft.client.gui.screen.SplashOverlay.class)
public abstract class LogoSplashMixin {
    @Shadow private long reloadCompleteTime;
    @Shadow private void renderProgressBar(DrawContext c, int x1, int y1, int x2, int y2, float opacity) {}
    @Unique private static Identifier vexoraLogo;
    @Unique private static long vexoraStart;

    /** Mojang's red background becomes purple blue, also while it fades. */
    @Redirect(method = "render", require = 0, at = @At(value = "INVOKE", remap = false,
            target = "Ljava/util/function/IntSupplier;getAsInt()I"))
    private int brand(java.util.function.IntSupplier supplier) {
        return 0xFF231474;
    }

    /** Hides the Mojang logo; the loading bar stays. */
    @Redirect(method = "render", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lnet/minecraft/util/Identifier;IIIIFFIIII)V"))
    private void noMojang(DrawContext c, Identifier id, int x, int y, int w, int h, float u, float v, int rw, int rh, int tw, int th) {
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void splash(DrawContext c, int mx, int my, float delta, CallbackInfo ci) {
        long now = net.minecraft.util.Util.getMeasuringTimeMs();
        float a = reloadCompleteTime < 0 ? 1f : Math.max(0f, 1f - (now - reloadCompleteTime) / 1000f);
        if (a <= 0.02f) {
            vexoraStart = 0;
            return;
        }
        if (vexoraLogo == null) {
            try (var in = LogoSplashMixin.class.getResourceAsStream("/assets/vexora/textures/logo.png")) {
                if (in == null) return;
                var id = new Identifier("vexora_ek", "splash_logo");
                net.minecraft.client.MinecraftClient.getInstance().getTextureManager().registerTexture(id,
                        new net.minecraft.client.texture.NativeImageBackedTexture(net.minecraft.client.texture.NativeImage.read(in)));
                vexoraLogo = id;
            } catch (java.io.IOException e) {
                return;
            }
        }
        if (vexoraStart == 0) vexoraStart = now;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        int alpha = (int) (a * 255) << 24;
        c.fillGradient(0, 0, w, h, alpha | 0x3A1078, alpha | 0x0A2A8C);
        float t = Math.min(1f, (now - vexoraStart) / 1400f);
        float back = 1 + 2.7f * (float) Math.pow(t - 1, 3) + 1.7f * (float) Math.pow(t - 1, 2);
        int size = Math.max(1, (int) (110 * back));
        float pulse = 0.5f + 0.5f * (float) Math.sin(now / 250.0);
        int cy = h / 2 - 20 + (int) ((1 - t) * 30);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        for (int i = 3; i > 0; i--) {
            int s = size + i * 8;
            c.setShaderColor(0.6f, 0.4f, 1f, a * t * 0.1f * (0.5f + pulse));
            c.drawTexture(vexoraLogo, w / 2 - s / 2, cy - s / 2, s, s, 0, 0, 256, 256, 256, 256);
        }
        c.setShaderColor(1, 1, 1, a * t);
        c.drawTexture(vexoraLogo, w / 2 - size / 2, cy - size / 2, size, size, 0, 0, 256, 256, 256, 256);
        c.setShaderColor(1, 1, 1, 1);
        int half = (int) (Math.min(w * 0.75, h) * 0.5);
        int by = (int) (h * 0.8325);
        renderProgressBar(c, w / 2 - half, by - 5, w / 2 + half, by + 5, a);
    }
}
