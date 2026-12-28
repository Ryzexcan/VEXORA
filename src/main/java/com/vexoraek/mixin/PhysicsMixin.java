package com.vexoraek.mixin;

import com.vexoraek.Config;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.render.entity.ItemEntityRenderer.class)
public class PhysicsMixin {
    @Redirect(method = "render(Lnet/minecraft/entity/ItemEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;sin(F)F"))
    private float noBob(float value) {
        return Config.get("physics", 0) == 1 ? -1f : net.minecraft.util.math.MathHelper.sin(value);
    }

    /** Dropped items lie flat instead of spinning. */
    @Redirect(method = "render(Lnet/minecraft/entity/ItemEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;multiply(Lorg/joml/Quaternionf;)V"))
    private void flat(MatrixStack m, org.joml.Quaternionf spin) {
        m.multiply(Config.get("physics", 0) == 1 ? net.minecraft.util.math.RotationAxis.POSITIVE_X.rotationDegrees(90) : spin);
    }
}
