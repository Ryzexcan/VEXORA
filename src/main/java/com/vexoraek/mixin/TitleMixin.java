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

@Pseudo
@Mixin(targets = "com.vexora.VexoraTitle", remap = false)
public class TitleMixin {
    @Shadow(remap = false) @Final private java.util.List<?> quickServers;
    @org.spongepowered.asm.mixin.Unique private static boolean vexoraTip;

    @Redirect(method = "method_25394", require = 0, remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/vexora/Ui;drawCenter(Lnet/minecraft/class_332;Lnet/minecraft/class_327;Ljava/lang/String;III)V"))
    private void version(DrawContext c, net.minecraft.client.font.TextRenderer tr, String s, int x, int y, int color) {
        var t = com.vexoraek.Theme.t(s.replace("8.2", "9.4"));
        c.drawText(tr, t, x - tr.getWidth(t) / 2, y, color, false);
    }

    @Redirect(method = "method_25394", require = 0, remap = false, at = @At(value = "INVOKE", remap = false, target = "Ljava/lang/Math;sin(D)D"))
    private double still(double value) {
        return 0;
    }

    @Redirect(method = {"method_25394", "method_25402"}, require = 0, remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/vexora/Ui;hit(DDIIII)Z"))
    private boolean accountHit(double mx, double my, int x, int y, int w, int h) {
        boolean account = y == 10 && h == 20 && w >= 76;
        if (account) x = 10;
        boolean hit = mx >= x && mx < x + w && my >= y && my < y + h;
        if (account) vexoraTip = hit;
        return hit;
    }

    @Redirect(method = "method_25394", require = 0, remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/vexora/Ui;drawAvatar(Lnet/minecraft/class_332;IIILjava/lang/String;)V"))
    private void face(DrawContext c, int x, int y, int size, String name) {
        try {
            Class.forName("com.vexora.Ui").getMethod("drawAvatar", DrawContext.class, int.class, int.class, int.class, String.class)
                    .invoke(null, c, 14, y, size, name);
        } catch (ReflectiveOperationException e) {
            c.fill(14, y, 14 + size, y + size, 0xFF6D3BE0);
        }
    }

    @Redirect(method = "method_25394", require = 0, remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/vexora/Ui;drawClipped(Lnet/minecraft/class_332;Lnet/minecraft/class_327;Ljava/lang/String;IIII)V"))
    private void name(DrawContext c, net.minecraft.client.font.TextRenderer tr, String s, int x, int y, int max, int color) {
        c.drawText(tr, com.vexoraek.Theme.t(s), y == 16 ? 32 : x, y, color, false);
    }

    @Redirect(method = "method_25394", require = 0, remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/vexora/Ui;drawText(Lnet/minecraft/class_332;Lnet/minecraft/class_327;Ljava/lang/String;III)V"))
    private void tip(DrawContext c, net.minecraft.client.font.TextRenderer tr, String s, int x, int y, int color) {
        if (vexoraTip && y == 37) return;
        c.drawText(tr, com.vexoraek.Theme.t(s), x, y, color, false);
    }

    @Inject(method = "method_25426", at = @At("TAIL"), remap = false)
    private void noServers(CallbackInfo ci) {
        quickServers.clear();
    }

    @Redirect(method = "method_25394", require = 0, remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/vexora/Ui;boxBorder(Lnet/minecraft/class_332;IIIIIII)V"))
    private void noDock(DrawContext c, int x, int y, int w, int h, int top, int bottom, int border) {
        if (x == 10 && w == 30) return;
        if (vexoraTip && y == 34 && h == 14) return;
        if (y == 10 && h == 20 && w >= 76) x = 10;
        try {
            var m = Class.forName("com.vexora.Ui").getMethod("boxBorder", DrawContext.class, int.class, int.class,
                    int.class, int.class, int.class, int.class, int.class);
            m.invoke(null, c, x, y, w, h, top, bottom, border);
        } catch (ReflectiveOperationException e) {
            c.fill(x, y, x + w, y + h, top);
        }
    }
}
