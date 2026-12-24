package com.vexoraek.mixin;

import com.vexoraek.Config;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatHud.class)
public class ChatSlideMixin {
    @Unique private long vexoraAdded;

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;ILnet/minecraft/client/gui/hud/MessageIndicator;Z)V",
            at = @At("TAIL"))
    private void added(Text text, MessageSignatureData sig, int ticks, MessageIndicator ind, boolean refresh, CallbackInfo ci) {
        if (!refresh) vexoraAdded = System.currentTimeMillis();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void push(net.minecraft.client.util.math.MatrixStack c_, int tick, int mx, int my, CallbackInfo ci) {
        var c = new com.vexora.DrawContext(c_);
        int speed = Config.get("chat", 3);
        float t = speed == 0 ? 1 : Math.min(1f, (System.currentTimeMillis() - vexoraAdded) / (600f / speed));
        c.getMatrices().push();
        c.getMatrices().translate(0, (1 - t) * (1 - t) * 9, 0);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void pop(net.minecraft.client.util.math.MatrixStack c_, int tick, int mx, int my, CallbackInfo ci) {
        var c = new com.vexora.DrawContext(c_);
        c.getMatrices().pop();
    }
}
