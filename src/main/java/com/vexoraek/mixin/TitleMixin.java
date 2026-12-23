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

    @Inject(method = "method_25426", at = @At("TAIL"), remap = false)
    private void noServers(CallbackInfo ci) {
        quickServers.clear();
    }

    @Redirect(method = "method_25394", require = 0, remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/vexora/Ui;boxBorder(Lnet/minecraft/class_332;IIIIIII)V"))
    private void noDock(DrawContext c, int x, int y, int w, int h, int top, int bottom, int border) {
        if (x == 10 && w == 30) return;
        try {
            var m = Class.forName("com.vexora.Ui").getMethod("boxBorder", DrawContext.class, int.class, int.class,
                    int.class, int.class, int.class, int.class, int.class);
            m.invoke(null, c, x, y, w, h, top, bottom, border);
        } catch (ReflectiveOperationException e) {
            c.fill(x, y, x + w, y + h, top);
        }
    }
}
