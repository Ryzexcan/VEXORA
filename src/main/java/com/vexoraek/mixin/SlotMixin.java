package com.vexoraek.mixin;

import com.vexoraek.Config;
import com.vexoraek.Slots;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public class SlotMixin {
    @Inject(method = "drawSlot", at = @At("HEAD"))
    private void tint(DrawContext c, Slot slot, CallbackInfo ci) {
        if (Config.get("sl_on", 0) == 1) Slots.paint(c, slot.x, slot.y, slot.getStack());
    }
}
