package com.vexoraek.mixin;

import com.vexoraek.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TextFieldWidget.class)
public class HintMixin {
    @Redirect(method = "renderButton", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;III)I"))
    private int hint(DrawContext c, TextRenderer font, String text, int x, int y, int color) {
        var screen = MinecraftClient.getInstance().currentScreen;
        if (screen == null || !screen.getClass().getName().startsWith("com.vexora")) return c.drawTextWithShadow(font, text, x, y, color);
        return c.drawText(font, Theme.t(text), x + 2, y, color, false);
    }
}
