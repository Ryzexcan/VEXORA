package com.vexoraek.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "com.vexora.MenuScreen", remap = false)
public class DragMixin {
    @Unique private double vexoraPulled;

    /** mouseDragged: the right edge behaves as a scroll bar, the rest like a touch list. */
    public boolean method_25403(double mx, double my, int button, double dx, double dy) {
        Screen screen = (Screen) (Object) this;
        boolean bar = mx > MinecraftClient.getInstance().getWindow().getScaledWidth() - 34;
        vexoraPulled += bar ? -dy : dy;
        while (Math.abs(vexoraPulled) >= 18) {
            double step = Math.signum(vexoraPulled);
            screen.mouseScrolled(mx, my, step);
            vexoraPulled -= step * 18;
        }
        return true;
    }
}
