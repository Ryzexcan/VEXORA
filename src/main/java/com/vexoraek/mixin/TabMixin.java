package com.vexoraek.mixin;

import com.vexoraek.Cards;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.vexora.MenuScreen", remap = false)
public class TabMixin {
    @Shadow(remap = false) @Final private static String[] TABS;
    @Shadow(remap = false) @Final private static String[][] CARDS;
    @Shadow(remap = false) @Final private static int[][] ICON_ID;
    @Unique private static boolean vexoraOpener;

    @Inject(method = "<clinit>", at = @At("TAIL"), remap = false)
    private static void more(CallbackInfo ci) {
        TABS[6] = "Fps/ModPack";
        Cards.add(CARDS, ICON_ID);
    }

    @Inject(method = "label", at = @At("HEAD"), cancellable = true, remap = false)
    private void name(String n, CallbackInfoReturnable<String> cir) {
        if (n.startsWith("+")) cir.setReturnValue(Cards.label(n));
    }

    @Redirect(method = "method_25394", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/vexora/VexoraClient;on(Ljava/lang/String;)Z"))
    private boolean lit(String n) {
        vexoraOpener = n.startsWith("+") && Cards.setting(n) == null;
        return n.startsWith("+") ? Cards.lit(n) : Cards.theirOn(n);
    }

    @Redirect(method = "method_25394", require = 0, remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/vexora/Ui;drawScaledCenter(Lnet/minecraft/class_332;Lnet/minecraft/class_327;Ljava/lang/String;IIFI)V"))
    private void state(net.minecraft.client.gui.DrawContext c, net.minecraft.client.font.TextRenderer tr, String s, int x, int y, float k, int color) {
        if (vexoraOpener && s.equals("Açık")) {
            s = "Aç";
            vexoraOpener = false;
        }
        Cards.centered(c, tr, s, x, y, k, color);
    }

    @Redirect(method = "method_25402", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/vexora/VexoraClient;toggle(Ljava/lang/String;)V"))
    private void press(String n) {
        if (n.startsWith("+")) Cards.press(n);
        else Cards.theirToggle(n);
    }
}
