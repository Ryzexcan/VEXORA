package com.vexoraek;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

import java.nio.file.*;
import java.util.ArrayList;

/** A resource pack the player builds in game: item swaps and hand painted item pictures. */
public class MyPack extends BaseScreen {
    private static final int[] PALETTE = {0, 0xFFFFFFFF, 0xFF101018, 0xFF808890, 0xFFE0303C, 0xFFFF8A20, 0xFFFFD83C, 0xFF35C860,
            0xFF20E0E8, 0xFF3A6CFF, 0xFF8A3CFF, 0xFFFF5CC0, 0xFF7A4A20};
    private static final int[] pixels = new int[256];
    private static String from;
    private int color = 1;

    public MyPack(Screen parent) {
        super(parent, "Kendi Paketim");
    }

    private static Path root() {
        return FabricLoader.getInstance().getGameDir().resolve("resourcepacks").resolve("vexora_benim");
    }

    private String held() {
        ItemStack s = client.player == null ? ItemStack.EMPTY : client.player.getMainHandStack();
        return s.isEmpty() ? null : Registries.ITEM.getId(s.getItem()).getPath();
    }

    @Override
    protected void init() {
        int x = width - 164;
        button("Elimdekini değiştir (1)", x, 26, 150, () -> {
            from = held();
            status = from == null ? "Elinde eşya yok" : from + " seçildi. Şimdi görüneceği eşyayı eline al, 2'ye bas";
        });
        button("Elimdeki gibi görünsün (2)", x, 46, 150, () -> {
            String to = held();
            if (from == null || to == null || from.equals(to)) status = "Önce 1, sonra başka bir eşyayla 2";
            else save("models/item/" + from + ".json", "{\"parent\":\"minecraft:item/" + to + "\"}");
        });
        button("Çizimi elimdeki eşyaya uygula", x, 70, 150, this::paint);
        button("Tuvali temizle", x, 90, 150, () -> java.util.Arrays.fill(pixels, 0));
        button("Hazır kılıç şekli", x, 110, 150, () -> {
            java.util.Arrays.fill(pixels, 0);
            for (int i = 4; i < 15; i++) pixels[(15 - i) * 16 + i] = PALETTE[color == 0 ? 1 : color];
            for (int i = 2; i < 7; i++) pixels[(i + 7) * 16 + i] = 0xFF7A4A20;
            pixels[14 * 16 + 1] = pixels[13 * 16 + 2] = 0xFF7A4A20;
        });
        button("Paketimi sıfırla", x, 134, 150, this::reset);
        button("Geri", x, 154, 150, this::close);
    }

    private void write(Path file, String text) throws java.io.IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }

    private void save(String path, String json) {
        try {
            write(root().resolve("assets/minecraft/" + path), json);
            apply();
        } catch (java.io.IOException e) {
            status = "Kaydedilemedi";
        }
    }

    private void paint() {
        String item = held();
        if (item == null) {
            status = "Çizimi uygulamak için eline bir eşya al";
            return;
        }
        try (NativeImage image = new NativeImage(16, 16, true)) {
            for (int i = 0; i < 256; i++) {
                int p = pixels[i];
                image.setColor(i % 16, i / 16, p & 0xFF00FF00 | (p & 255) << 16 | p >> 16 & 255);
            }
            Path png = root().resolve("assets/minecraft/textures/vexora_my/" + item + ".png");
            Files.createDirectories(png.getParent());
            image.writeTo(png);
            save("models/item/" + item + ".json", "{\"parent\":\"minecraft:item/handheld\",\"textures\":{\"layer0\":\"minecraft:vexora_my/" + item + "\"}}");
            write(root().resolve("assets/minecraft/atlases/blocks.json"),
                    "{\"sources\":[{\"type\":\"directory\",\"source\":\"vexora_my\",\"prefix\":\"vexora_my/\"}]}");
            apply();
        } catch (java.io.IOException e) {
            status = "Kaydedilemedi";
        }
    }

    private void apply() throws java.io.IOException {
        write(root().resolve("pack.mcmeta"), "{\"pack\":{\"pack_format\":15,\"description\":\"Benim Paketim\"}}");
        var manager = client.getResourcePackManager();
        manager.scanPacks();
        var names = new ArrayList<>(manager.getEnabledNames());
        names.remove("file/vexora_benim");
        names.add("file/vexora_benim");
        manager.setEnabledProfiles(names);
        client.options.refreshResourcePacks(manager);
        client.reloadResources();
        status = "Paket kaydedildi";
    }

    private void reset() {
        try (var walk = Files.exists(root()) ? Files.walk(root()) : java.util.stream.Stream.<Path>empty()) {
            walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        } catch (java.io.IOException e) {
            status = "Silinemedi";
            return;
        }
        var manager = client.getResourcePackManager();
        manager.scanPacks();
        var names = new ArrayList<>(manager.getEnabledNames());
        names.remove("file/vexora_benim");
        manager.setEnabledProfiles(names);
        client.options.refreshResourcePacks(manager);
        status = "Paket sıfırlandı";
    }

    private int cell() {
        return Math.max(6, Math.min(10, (height - 70) / 16));
    }

    private boolean draw(double mx, double my) {
        int s = cell(), gx = (int) Math.floor((mx - 14) / s), gy = (int) Math.floor((my - 26) / s);
        if (gx >= 0 && gx < 16 && gy >= 0 && gy < 16) {
            pixels[gy * 16 + gx] = PALETTE[color];
            return true;
        }
        int px = 14 + 16 * s + 8;
        if (mx >= px && mx < px + 14 && my >= 26 && my < 26 + PALETTE.length * 12) {
            color = (int) (my - 26) / 12;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        return super.mouseClicked(mx, my, button) || draw(mx, my);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        return draw(mx, my) || super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        int s = cell();
        for (int i = 0; i < 256; i++) {
            int x = 14 + i % 16 * s, y = 26 + i / 16 * s;
            c.fill(x, y, x + s, y + s, pixels[i] != 0 ? pixels[i] : (i % 16 + i / 16) % 2 == 0 ? 0xFF4A5060 : 0xFF3A4050);
        }
        for (int i = 0; i < PALETTE.length; i++) {
            int x = 14 + 16 * s + 8, y = 26 + i * 12;
            if (i == color) c.fill(x - 2, y - 1, x + 16, y + 11, 0xFFFFFFFF);
            c.fill(x, y, x + 14, y + 10, i == 0 ? 0xFF3A4050 : PALETTE[i]);
        }
    }
}
