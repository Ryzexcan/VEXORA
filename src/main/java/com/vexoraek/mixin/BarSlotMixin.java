package com.vexoraek.mixin;

import com.vexoraek.Config;
import com.vexoraek.Slots;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class BarSlotMixin {
    @Inject(method = "renderHotbarItem", at = @At("HEAD"))
    private void tint(DrawContext c, int x, int y, float delta, PlayerEntity player, ItemStack stack, int seed, CallbackInfo ci) {
        if (Config.get("sl_on", 0) == 1 && Config.get("sl_bar", 1) == 1) Slots.paint(c, x, y, stack);
    }
}
