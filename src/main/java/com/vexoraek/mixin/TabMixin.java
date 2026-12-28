package com.vexoraek.mixin;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.vexora.MenuScreen", remap = false)
public class TabMixin {
    @Shadow(remap = false) @Final private static String[] TABS;

    @Inject(method = "<clinit>", at = @At("TAIL"), remap = false)
    private static void rename(CallbackInfo ci) {
        TABS[6] = "Fps/ModPack";
    }
}
