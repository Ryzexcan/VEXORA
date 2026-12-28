package com.vexoraek.mixin;

import com.vexoraek.Config;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.render.entity.EntityRenderDispatcher.class)
public class ClearBoxMixin {
    /** Only the box: no eye line and no look arrow. */
    @Inject(method = "renderHitbox", at = @At("HEAD"), cancellable = true)
    private static void clear(MatrixStack m, net.minecraft.client.render.VertexConsumer v, net.minecraft.entity.Entity e, float delta, CallbackInfo ci) {
        if (Config.get("clearbox", 0) != 1) return;
        var box = e.getBoundingBox().offset(-e.getX(), -e.getY(), -e.getZ());
        net.minecraft.client.render.WorldRenderer.drawBox(m, v, box, 1f, 1f, 1f, 1f);
        ci.cancel();
    }
}
