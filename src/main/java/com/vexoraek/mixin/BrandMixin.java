package com.vexoraek.mixin;

import com.vexoraek.Looks;
import com.vexoraek.Theme;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.vexora.Ui", remap = false)
public class BrandMixin {
    /** The name glows with a purple to blue wave running through the letters. */
    @Inject(method = "brand", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void neonName(CallbackInfoReturnable<Text> cir) {
        MutableText all = Text.empty();
        String name = "VEXORA CLIENT";
        for (int i = 0; i < name.length(); i++) {
            int color = Looks.neon(i * 0.35f);
            all.append(Theme.t(String.valueOf(name.charAt(i))).copy().styled(s -> s.withColor(color)));
        }
        cir.setReturnValue(all);
    }

    @ModifyVariable(method = "logo", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0, remap = false)
    private static float red(float v) {
        return v * (Looks.neon(0) >> 16 & 255) / 255f;
    }

    @ModifyVariable(method = "logo", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0, remap = false)
    private static float green(float v) {
        return v * (Looks.neon(0) >> 8 & 255) / 255f;
    }
}
