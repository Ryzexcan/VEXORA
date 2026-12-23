package com.vexoraek.mixin;

import com.vexoraek.Config;
import com.vexoraek.Crosshair;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.vexora.MenuScreen", remap = false)
public class GearMixin {
    @Shadow(remap = false) @Final @Mutable private static java.util.Set<String> HAS_SETTINGS;

    @Inject(method = "<clinit>", at = @At("TAIL"), remap = false)
    private static void more(CallbackInfo ci) {
        var all = new java.util.HashSet<>(HAS_SETTINGS);
        all.addAll(java.util.List.of("@time", "@sat", "@fog", "@cross", "@color", "@size"));
        HAS_SETTINGS = all;
    }
}
