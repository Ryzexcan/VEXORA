package com.vexoraek.mixin;

import com.vexoraek.Config;
import com.vexoraek.FreeCam;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.gui.screen.ingame.HandledScreen.class)
public class SwapMixin {
    @Unique private final java.util.Map<net.minecraft.screen.slot.Slot, net.minecraft.item.ItemStack> vexoraSeen = new java.util.HashMap<>();
    /** destination slot -> {x offset, y offset, start time} */
    @Unique private final java.util.Map<net.minecraft.screen.slot.Slot, long[]> vexoraMoves = new java.util.HashMap<>();

    @Inject(method = "render", at = @At("HEAD"))
    private void track(DrawContext c, int mx, int my, float delta, CallbackInfo ci) {
        var slots = ((net.minecraft.client.gui.screen.ingame.HandledScreen<?>) (Object) this).getScreenHandler().slots;
        var lost = new java.util.ArrayList<net.minecraft.screen.slot.Slot>();
        var gained = new java.util.ArrayList<net.minecraft.screen.slot.Slot>();
        for (var s : slots) {
            var old = vexoraSeen.get(s);
            var now = s.getStack();
            if (old == null || net.minecraft.item.ItemStack.areEqual(old, now)) continue;
            if (!old.isEmpty() && (now.isEmpty() || !now.isOf(old.getItem()))) lost.add(s);
            if (!now.isEmpty() && (old.isEmpty() || !old.isOf(now.getItem()))) gained.add(s);
        }
        for (var to : gained)
            for (var from : lost)
                if (from != to && vexoraSeen.get(from).isOf(to.getStack().getItem())) {
                    vexoraMoves.put(to, new long[]{from.x - to.x, from.y - to.y, System.currentTimeMillis()});
                    break;
                }
        for (var s : slots) {
            var old = vexoraSeen.get(s);
            if (old == null || !net.minecraft.item.ItemStack.areEqual(old, s.getStack())) vexoraSeen.put(s, s.getStack().copy());
        }
    }

    @Inject(method = "drawSlot", at = @At("HEAD"))
    private void slide(DrawContext c, net.minecraft.screen.slot.Slot slot, CallbackInfo ci) {
        c.getMatrices().push();
        long[] m = vexoraMoves.get(slot);
        int speed = Config.get("swap", 3);
        if (m == null || speed == 0) return;
        float t = Math.min(1f, (System.currentTimeMillis() - m[2]) / (600f / speed));
        float left = (1 - t) * (1 - t);
        c.getMatrices().translate(m[0] * left, m[1] * left, 0);
        if (t >= 1) vexoraMoves.remove(slot);
    }

    @Inject(method = "drawSlot", at = @At("RETURN"))
    private void done(DrawContext c, net.minecraft.screen.slot.Slot slot, CallbackInfo ci) {
        c.getMatrices().pop();
    }
}
