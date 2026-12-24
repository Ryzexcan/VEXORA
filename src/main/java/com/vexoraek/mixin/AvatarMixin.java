package com.vexoraek.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.vexora.Ui", remap = false)
public class AvatarMixin {
    /** Draws the face row by row so that its corners come out round. */
    @Redirect(method = "drawAvatar", require = 0, remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/class_332;method_25293(Lnet/minecraft/class_2960;IIIIFFIIII)V"))
    private static void round(DrawContext c, Identifier tex, int x, int y, int w, int h, float u, float v, int rw, int rh, int tw, int th) {
        var window = net.minecraft.client.MinecraftClient.getInstance().getWindow();
        double g = window.getScaleFactor();
        int size = (int) (w * g), left = (int) (x * g), top = (int) (y * g);
        float r = size * 0.3f;
        c.draw();
        for (int row = 0; row < size; row++) {
            float edge = Math.min(row, size - 1 - row) + 0.5f;
            int inset = edge >= r ? 0 : Math.round(r - (float) Math.sqrt(r * r - (r - edge) * (r - edge)));
            com.mojang.blaze3d.systems.RenderSystem.enableScissor(left + inset, window.getFramebufferHeight() - top - row - 1,
                    size - 2 * inset, 1);
            c.drawTexture(tex, x, y, w, h, u, v, rw, rh, tw, th);
            c.draw();
        }
        com.mojang.blaze3d.systems.RenderSystem.disableScissor();
    }
}
