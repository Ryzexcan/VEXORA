package com.vexora;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** 1.19.4 draws with a MatrixStack; this gives it the calls that the 1.20 code uses. */
public class DrawContext extends DrawableHelper {
    private final MatrixStack m;

    public DrawContext(MatrixStack matrices) { m = matrices; }
    public MatrixStack getMatrices() { return m; }
    public void draw() { }
    public int getScaledWindowWidth() { return MinecraftClient.getInstance().getWindow().getScaledWidth(); }
    public int getScaledWindowHeight() { return MinecraftClient.getInstance().getWindow().getScaledHeight(); }
    public void fill(int x1, int y1, int x2, int y2, int color) { DrawableHelper.fill(m, x1, y1, x2, y2, color); }
    public void fillGradient(int x1, int y1, int x2, int y2, int top, int bottom) { super.fillGradient(m, x1, y1, x2, y2, top, bottom); }
    public void drawBorder(int x, int y, int w, int h, int color) {
        fill(x, y, x + w, y + 1, color);
        fill(x, y + h - 1, x + w, y + h, color);
        fill(x, y + 1, x + 1, y + h - 1, color);
        fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }
    public void drawText(TextRenderer tr, Text t, int x, int y, int color, boolean shadow) {
        if (shadow) tr.drawWithShadow(m, t, x, y, color); else tr.draw(m, t, x, y, color);
    }
    public void drawText(TextRenderer tr, String t, int x, int y, int color, boolean shadow) {
        drawText(tr, Text.literal(t), x, y, color, shadow);
    }
    public void drawTextWithShadow(TextRenderer tr, Text t, int x, int y, int color) { tr.drawWithShadow(m, t, x, y, color); }
    public void drawTextWithShadow(TextRenderer tr, String t, int x, int y, int color) { tr.drawWithShadow(m, t, x, y, color); }
    public void drawCenteredTextWithShadow(TextRenderer tr, Text t, int x, int y, int color) {
        tr.drawWithShadow(m, t, x - tr.getWidth(t) / 2, y, color);
    }
    public void drawCenteredTextWithShadow(TextRenderer tr, String t, int x, int y, int color) {
        tr.drawWithShadow(m, t, x - tr.getWidth(t) / 2, y, color);
    }
    public void drawTexture(Identifier id, int x, int y, int w, int h, float u, float v, int rw, int rh, int tw, int th) {
        RenderSystem.setShaderTexture(0, id);
        RenderSystem.enableBlend();
        DrawableHelper.drawTexture(m, x, y, w, h, u, v, rw, rh, tw, th);
    }
    public void drawTexture(Identifier id, int x, int y, int u, int v, int w, int h, int tw, int th) {
        drawTexture(id, x, y, w, h, u, v, w, h, tw, th);
    }
    public void setShaderColor(float r, float g, float b, float a) { RenderSystem.setShaderColor(r, g, b, a); }
    public void drawItem(ItemStack s, int x, int y) { MinecraftClient.getInstance().getItemRenderer().renderGuiItemIcon(m, s, x, y); }
    public void drawItemInSlot(TextRenderer tr, ItemStack s, int x, int y) {
        MinecraftClient.getInstance().getItemRenderer().renderGuiItemOverlay(m, tr, s, x, y);
    }
}
