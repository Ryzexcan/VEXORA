package com.vexoraek.mixin;

import com.vexoraek.Config;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class GlintMixin {
    /** Only the look changes; the item itself is not enchanted. */
    @Inject(method = "hasGlint", at = @At("HEAD"), cancellable = true)
    private void shine(CallbackInfoReturnable<Boolean> cir) {
        int mode = Config.get("glint", 0);
        ItemStack stack = (ItemStack) (Object) this;
        if (mode == 2 && !stack.isEmpty() || mode == 1 && stack.isDamageable()) cir.setReturnValue(true);
    }
}
