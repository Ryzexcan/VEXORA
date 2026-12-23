package com.vexora.mixin;

import com.vexora.VexoraClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class ClickMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void click(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action == 1 && button == 0) VexoraClient.left.add(System.currentTimeMillis());
        if (action == 1 && button == 1) VexoraClient.right.add(System.currentTimeMillis());
    }
}
