package com.vexora.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.PressableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PressableWidget.class)
public class ButtonMixin {
    @Inject(method = "renderButton", at = @At("HEAD"), cancellable = true)
    private void vexora(net.minecraft.client.util.math.MatrixStack matrices, int mx, int my, float delta, CallbackInfo ci) {
        var c = new com.vexora.DrawContext(matrices);
        PressableWidget b = (PressableWidget) (Object) this;
        int x = b.getX(), y = b.getY(), w = b.getWidth(), h = b.getHeight();
        boolean hot = b.active && b.isSelected();
        c.fillGradient(x, y, x + w, y + h, com.vexoraek.Looks.color(hot ? 0xF07C3AED : 0xD0170F30),
                com.vexoraek.Looks.color(hot ? 0xF03B66F5 : 0xD0111A3C));
        if (hot) c.drawBorder(x, y, w, h, 0x709F85FF);
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, b.getMessage(), x + w / 2, y + (h - 8) / 2,
                b.active ? 0xFFFFFF : 0x77708F);
        ci.cancel();
    }
}
