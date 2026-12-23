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

@Mixin(net.minecraft.client.render.GameRenderer.class)
public interface PostAccessor {
    @org.spongepowered.asm.mixin.gen.Invoker("loadPostProcessor")
    void vexoraEkLoad(Identifier id);
}
