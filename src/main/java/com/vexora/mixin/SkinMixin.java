package com.vexora.mixin;

import com.vexora.Skins;
import com.vexora.VexoraClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class SkinMixin {
    private boolean vexoraSelf() {
        return (Object) this == MinecraftClient.getInstance().player;
    }

    @Inject(method = "getSkinTexture", at = @At("HEAD"), cancellable = true)
    private void skin(CallbackInfoReturnable<Identifier> cir) {
        if (Skins.skin != null && vexoraSelf()) cir.setReturnValue(Skins.skin);
    }

    @Inject(method = "getModel", at = @At("HEAD"), cancellable = true)
    private void model(CallbackInfoReturnable<String> cir) {
        if (Skins.skin != null && vexoraSelf()) cir.setReturnValue(Skins.slim ? "slim" : "default");
    }

    @Inject(method = "getCapeTexture", at = @At("HEAD"), cancellable = true)
    private void cape(CallbackInfoReturnable<Identifier> cir) {
        if (VexoraClient.index("cape") == 1 && vexoraSelf())
            cir.setReturnValue(new Identifier("vexora", "textures/cape.png"));
    }
}
