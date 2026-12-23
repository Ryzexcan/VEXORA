package com.vexoraek.mixin;

import com.vexoraek.Config;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HandMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void move(AbstractClientPlayerEntity p, float delta, float pitch, Hand hand, float swing, ItemStack item,
                      float equip, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        m.push();
        float side = hand == Hand.MAIN_HAND ? 1 : -1;
        m.translate(side * Config.get("x", 0) * 0.05f, Config.get("y", 0) * 0.05f, Config.get("z", 0) * 0.05f);
        float s = Config.get("size", 10) / 10f;
        m.translate(side * 0.56f, -0.52f, -0.72f);
        m.scale(s, s, s);
        m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotationDegrees(Config.get("rx", 0) * 10f));
        m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(side * Config.get("ry", 0) * 10f));
        m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(side * Config.get("rz", 0) * 10f));
        m.translate(side * -0.56f, 0.52f, 0.72f);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void restore(AbstractClientPlayerEntity p, float delta, float pitch, Hand hand, float swing, ItemStack item,
                         float equip, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        m.pop();
    }
}
