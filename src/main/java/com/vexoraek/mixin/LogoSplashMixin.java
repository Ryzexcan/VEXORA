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
    @Shadow private float progress;
    @Shadow private void renderProgressBar(DrawContext c, int x1, int y1, int x2, int y2, float opacity) {}
    @Unique private static Identifier vexoraLogo;
    @Unique private static long vexoraStart;
    @Unique private static Identifier vexoraWord;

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

    @Unique
    private static void vexoraPill(DrawContext c, int x, int y, int w, int h, int color) {
        float r = h / 2f;
        for (int row = 0; row < h; row++) {
            float off = Math.abs(row + 0.5f - r);
            int inset = Math.round(r - (float) Math.sqrt(Math.max(0, r * r - off * off)));
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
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
        float t = Math.min(1f, (now - vexoraStart) / 900f);
        float ease = 1 - (1 - t) * (1 - t) * (1 - t);
        int size = 96 + (int) (12 * ease);
        int cy = h / 2 - 20;
        int n = com.vexoraek.Looks.neon(0);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        c.setShaderColor((n >> 16 & 255) / 255f, (n >> 8 & 255) / 255f, 1, a * ease);
        c.drawTexture(vexoraLogo, w / 2 - size / 2, cy - size / 2, size, size, 0, 0, 256, 256, 256, 256);
        if (vexoraWord == null) {
            try (var in = LogoSplashMixin.class.getResourceAsStream("/assets/vexora_ek/word.png")) {
                if (in != null) {
                    var id = new Identifier("vexora_ek", "splash_word");
                    net.minecraft.client.MinecraftClient.getInstance().getTextureManager().registerTexture(id,
                            new net.minecraft.client.texture.NativeImageBackedTexture(net.minecraft.client.texture.NativeImage.read(in)));
                    vexoraWord = id;
                }
            } catch (java.io.IOException e) {
                System.err.println("VEXORA yazisi okunamadi: " + e);
            }
        }
        if (vexoraWord != null) {
            float late = Math.max(0f, Math.min(1f, (now - vexoraStart - 350) / 700f));
            c.setShaderColor((n >> 16 & 255) / 255f, (n >> 8 & 255) / 255f, 1, a * late);
            c.drawTexture(vexoraWord, w / 2 - 75, cy + size / 2 + (int) (8 * (1 - late)), 150, 28, 0, 0, 512, 96, 512, 96);
        }
        c.setShaderColor(1, 1, 1, 1);
        int half = (int) (Math.min(w * 0.75, h) * 0.5);
        int by = (int) (h * 0.8325);
        // a pill shaped bar, drawn at real screen pixels so the ends stay round
        float g = (float) net.minecraft.client.MinecraftClient.getInstance().getWindow().getScaleFactor();
        var m = c.getMatrices();
        m.push();
        m.scale(1 / g, 1 / g, 1);
        int left = (int) ((w / 2 - half) * g), top = (int) ((by - 4) * g), length = (int) (half * 2 * g), thick = (int) (8 * g);
        vexoraPill(c, left, top, length, thick, (int) (a * 90) << 24 | 0xFFFFFF);
        int filled = Math.max(thick, (int) (length * Math.min(1f, progress)));
        vexoraPill(c, left, top, filled, thick, (int) (a * 255) << 24 | n);
        m.pop();
    }
}
