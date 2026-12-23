package com.vexora;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

import java.time.LocalTime;
import java.util.*;

public class Hud {
    /** name -> {x, y, width, height} of what was drawn last */
    public static final Map<String, int[]> boxes = new LinkedHashMap<>();
    private static final int BG = 0x90120A2A;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        long now = System.currentTimeMillis();
        VexoraClient.left.removeIf(t -> now - t > 1000);
        VexoraClient.right.removeIf(t -> now - t > 1000);
        boxes.clear();
        int y = 30;
        for (String name : VexoraClient.MODS) {
            if (!VexoraClient.on(name)) continue;
            String text = text(mc, name);
            if (text != null) {
                int[] p = pos(name, 5, y);
                float k = new float[]{1f, 1.25f, 1.5f, 0.75f}[VexoraClient.index(name + ".scale")];
                int color = new int[]{0xC9B8FF, 0xFFFFFF, 0x6FA8FF, 0x6FFF9A, 0xFF8AD8}[VexoraClient.index(name + ".tint")];
                var label = Ui.t(text);
                int w = mc.textRenderer.getWidth(label) + 10;
                var m = ctx.getMatrices();
                m.push();
                m.translate(p[0], p[1], 0);
                m.scale(k, k, 1);
                if (VexoraClient.index(name + ".bg") == 0) Ui.box(ctx, 0, 0, w, 13, BG, BG);
                ctx.drawTextWithShadow(mc.textRenderer, label, 5, 2, color);
                m.pop();
                boxes.put(name, new int[]{p[0], p[1], (int) (w * k), (int) (13 * k)});
                y += 14;
            }
        }
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        if (VexoraClient.on("Saldırı Göstergesi")) {
            int[] p = pos("Saldırı Göstergesi", sw / 2 - 30, sh / 2 + 16);
            float c = mc.player.getAttackCooldownProgress(0);
            ctx.fill(p[0], p[1], p[0] + 60, p[1] + 4, BG);
            ctx.fillGradient(p[0], p[1], p[0] + (int) (60 * c), p[1] + 4, 0xFF9D5BFF, 0xFF4D7BFF);
            boxes.put("Saldırı Göstergesi", new int[]{p[0], p[1], 60, 4});
        }
        if (VexoraClient.on("Tuşlar")) {
            int[] p = pos("Tuşlar", sw - 72, 5);
            key(ctx, "W", mc.options.forwardKey, p[0] + 22, p[1], 20);
            key(ctx, "A", mc.options.leftKey, p[0], p[1] + 22, 20);
            key(ctx, "S", mc.options.backKey, p[0] + 22, p[1] + 22, 20);
            key(ctx, "D", mc.options.rightKey, p[0] + 44, p[1] + 22, 20);
            key(ctx, "___", mc.options.jumpKey, p[0], p[1] + 44, 64);
            boxes.put("Tuşlar", new int[]{p[0], p[1], 64, 64});
        }
        if (VexoraClient.on("Zırh")) {
            int[] p = pos("Zırh", sw - 50, sh / 2 - 45);
            int i = 0;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND}) {
                ItemStack s = mc.player.getEquippedStack(slot);
                if (s.isEmpty()) continue;
                int ry = p[1] + i++ * 18;
                ctx.fill(p[0], ry, p[0] + 46, ry + 18, BG);
                ctx.drawItem(s, p[0] + 1, ry + 1);
                String d = s.isDamageable() ? String.valueOf(s.getMaxDamage() - s.getDamage()) : "x" + s.getCount();
                ctx.drawTextWithShadow(mc.textRenderer, d, p[0] + 20, ry + 5, 0xFFFFFF);
            }
            boxes.put("Zırh", new int[]{p[0], p[1], 46, Math.max(i, 1) * 18});
        }
        if (VexoraClient.on("Efektler")) {
            int[] p = pos("Efektler", sw / 2 + 60, 5);
            int i = 0;
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                if (!e.shouldShowIcon()) continue;
                int s = e.getDuration() / 20;
                String t = e.getEffectType().getName().getString() + " " + (e.getAmplifier() + 1)
                        + (e.isInfinite() ? "" : String.format("  %d:%02d", s / 60, s % 60));
                ctx.drawTextWithShadow(mc.textRenderer, t, p[0], p[1] + i++ * 11, 0x9DC4FF);
            }
            boxes.put("Efektler", new int[]{p[0], p[1], 90, Math.max(i, 1) * 11});
        }
    }

    public static void crosshair(DrawContext ctx) {
        int x = ctx.getScaledWindowWidth() / 2, y = ctx.getScaledWindowHeight() / 2;
        int c = new int[]{0xFFFFFFFF, 0xFFB26BFF, 0xFF4D8CFF, 0xFF55FF55, 0xFFFF5555}[VexoraClient.index("color")];
        int s = 3 + VexoraClient.index("size") * 2;
        switch (VexoraClient.index("cross")) {
            case 1 -> {
                ctx.fill(x - s, y, x + s + 1, y + 1, c);
                ctx.fill(x, y - s, x + 1, y + s + 1, c);
            }
            case 2 -> ctx.fill(x - s / 3, y - s / 3, x + s / 3 + 1, y + s / 3 + 1, c);
            default -> ctx.drawBorder(x - s, y - s, s * 2 + 1, s * 2 + 1, c);
        }
    }

    private static String text(MinecraftClient mc, String name) {
        var me = mc.player;
        switch (name) {
            case "FPS": return "FPS: " + mc.getCurrentFps();
            case "Tıklama Hızı": return "CPS: " + VexoraClient.left.size() + " | " + VexoraClient.right.size();
            case "Koordinat": return "XYZ: " + me.getBlockPos().toShortString();
            case "Yön": return "Yön: " + me.getHorizontalFacing().asString();
            case "Gecikme": {
                var h = mc.getNetworkHandler();
                var e = h == null ? null : h.getPlayerListEntry(me.getUuid());
                return e == null ? null : "Ping: " + e.getLatency() + " ms";
            }
            case "Hız": return String.format("Hız: %.1f b/s", Math.hypot(me.getX() - me.prevX, me.getZ() - me.prevZ) * 20);
            case "Saat": return String.format("%02d:%02d", LocalTime.now().getHour(), LocalTime.now().getMinute());
            case "Gün": return "Gün: " + mc.world.getTimeOfDay() / 24000;
            case "Sunucu": return mc.getCurrentServerEntry() == null ? "Tek oyunculu" : mc.getCurrentServerEntry().address;
            case "Bellek": {
                Runtime r = Runtime.getRuntime();
                return "RAM: " + (r.totalMemory() - r.freeMemory()) / 1048576 + " MB";
            }
            case "Koşu Yazısı": return me.isSneaking() ? "[Eğiliyor]" : me.isSprinting() ? "[Koşuyor]" : "[Yürüyor]";
            case "Hedef Canı": return mc.targetedEntity instanceof LivingEntity t
                    ? String.format("%s: %.1f / %.0f", t.getName().getString(), t.getHealth(), t.getMaxHealth()) : null;
            case "Blok Adı": return mc.crosshairTarget instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK
                    ? mc.world.getBlockState(b.getBlockPos()).getBlock().getName().getString() : null;
            case "TNT Sayacı": {
                var list = mc.world.getEntitiesByClass(TntEntity.class, me.getBoundingBox().expand(32), t -> true);
                if (list.isEmpty()) return null;
                return String.format("TNT: %.1f sn", list.stream().mapToInt(TntEntity::getFuse).min().getAsInt() / 20.0);
            }
            case "Totem Sayacı": {
                int n = me.getInventory().count(Items.TOTEM_OF_UNDYING);
                return n == 0 ? null : "Totem: " + n;
            }
            case "Eşya Sayacı": return me.getMainHandStack().isEmpty() ? null
                    : "Eşya: " + me.getInventory().count(me.getMainHandStack().getItem());
            case "Ölüm Bilgisi": return VexoraClient.death == null ? null : "Son ölüm: " + VexoraClient.death;
            case "İşaret Noktası": {
                String w = VexoraClient.config.getProperty("waypoint");
                if (w == null) return null;
                String[] c = w.split(" ");
                double d = Math.sqrt(me.squaredDistanceTo(Integer.parseInt(c[0]), Integer.parseInt(c[1]), Integer.parseInt(c[2])));
                return "İşaret: " + w + " (" + (int) d + " m)";
            }
            case "At Bilgisi": return me.getVehicle() instanceof AbstractHorseEntity h
                    ? String.format("At: %.1f b/s, can %.0f", h.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) * 43.17, h.getHealth()) : null;
            case "Zırh Barı": return "Zırh: " + me.getArmor() + " / 20";
            default: return null;
        }
    }

    private static int[] pos(String name, int x, int y) {
        return new int[]{Integer.parseInt(VexoraClient.config.getProperty(name + ".x", "" + x)),
                Integer.parseInt(VexoraClient.config.getProperty(name + ".y", "" + y))};
    }

    private static void key(DrawContext ctx, String label, KeyBinding k, int x, int y, int w) {
        ctx.fill(x, y, x + w, y + 20, k.isPressed() ? 0xE07B4DFF : BG);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, label, x + w / 2, y + 6, 0xFFFFFF);
    }
}
