package com.vexora.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.PressableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PressableWidget.class)
public class ButtonMixin {
    @Inject(method = "renderButton", at = @At("HEAD"), cancellable = true)
    private void vexora(DrawContext c, int mx, int my, float delta, CallbackInfo ci) {
        PressableWidget b = (PressableWidget) (Object) this;
        int x = b.getX(), y = b.getY(), w = b.getWidth(), h = b.getHeight();
        boolean hot = b.active && b.isSelected();
        c.fillGradient(x, y, x + w, y + h, hot ? 0xF07C3AED : 0xD0170F30, hot ? 0xF03B66F5 : 0xD0111A3C);
        c.drawBorder(x, y, w, h, hot ? 0xFFC3ADFF : 0xA05B4BB5);
        var tr = MinecraftClient.getInstance().textRenderer;
        var msg = b.getMessage();
        tr.drawWithShadow(c, msg, x + (w - tr.getWidth(msg)) / 2f, y + (h - 8) / 2f, b.active ? 0xFFFFFFFF : 0xFF77708F);
        ci.cancel();
    }
}
