package com.vexoraek;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

/** Downloads mods from Modrinth into the mods folder and remembers which files it added. */
public class ModPacks extends BaseScreen {
    private static final String[][] FPS = {{"lithium", "lithium"}, {"ferrite-core", "ferritecore"},
            {"entityculling", "entityculling"}, {"immediatelyfast", "immediatelyfast"}};
    private static final String[][] SODIUM = {{"sodium", "sodium"}};
    private static final String[][] PVP = {{"appleskin", "appleskin"}, {"shulkerboxtooltip", "shulkerboxtooltip"}};
    private volatile String state = "Modlar oyunu kapatıp açınca çalışır";
    private volatile boolean busy;

    public ModPacks(Screen parent) {
        super(parent, "Fps/ModPack");
    }

    private static final String[][] SHOWN = {{"sodium", "sodium", "Sodium", "Daha yüksek FPS"},
            {"lithium", "lithium", "Lithium", "Oyun mantığını hızlandırır"}, {"ferrite-core", "ferritecore", "FerriteCore", "Daha az bellek"},
            {"entityculling", "entityculling", "Entity Culling", "Görünmeyeni çizmez"}, {"immediatelyfast", "immediatelyfast", "ImmediatelyFast", "Hızlı HUD"},
            {"appleskin", "appleskin", "AppleSkin", "Doygunluk gösterir"}, {"shulkerboxtooltip", "shulkerboxtooltip", "Shulker İpucu", "Kutu içini gösterir"},
            {"zoomify", "zoomify", "Zoomify", "Yakınlaştırma"}, {"iris", "iris", "Iris", "Shader desteği"}, {"modmenu", "modmenu", "Mod Menu", "Mod listesi"}};

    private static net.minecraft.item.Item picture(int i) {
        var items = new net.minecraft.item.Item[]{net.minecraft.item.Items.FIREWORK_ROCKET, net.minecraft.item.Items.REDSTONE,
                net.minecraft.item.Items.IRON_INGOT, net.minecraft.item.Items.ENDER_EYE, net.minecraft.item.Items.CLOCK,
                net.minecraft.item.Items.GOLDEN_APPLE, net.minecraft.item.Items.SHULKER_BOX, net.minecraft.item.Items.SPYGLASS,
                net.minecraft.item.Items.PRISMARINE_CRYSTALS, net.minecraft.item.Items.BOOK};
        return items[i];
    }

    @Override
    protected void init() {
        for (int i = 0; i < SHOWN.length; i++) {
            String[] mod = SHOWN[i];
            boolean have = FabricLoader.getInstance().isModLoaded(mod[1]);
            button(have ? "Kurulu" : "Kur", width / 2 - 154 + i % 2 * 156 + 110, 28 + i / 2 * 26, 40,
                    () -> install(new String[][]{{mod[0], mod[1]}})).active = !have;
        }
        button("FPS paketi", width / 2 - 154, 160, 74, () -> {
            Theirs.config().setProperty("FPS Modu", "true");
            Theirs.save();
            install(FPS);
        });
        button("PvP paketi", width / 2 - 76, 160, 74, () -> {
            for (String n : new String[]{"Tuşlar", "Zırh", "Efektler", "Tıklama Hızı", "Otomatik Koşu"}) Theirs.config().setProperty(n, "true");
            Theirs.save();
            install(PVP);
        });
        button("Kurduklarımı sil", width / 2 + 2, 160, 74, this::remove);
        button("Geri", width / 2 + 80, 160, 74, this::close);
    }

    private void remove() {
        var mods = FabricLoader.getInstance().getGameDir().resolve("mods");
        int count = 0;
        for (String file : Config.text("pack_files").split("/")) {
            try {
                if (!file.isEmpty() && Files.deleteIfExists(mods.resolve(file))) count++;
            } catch (java.io.IOException e) {
                state = "Silinemedi: " + file;
                return;
            }
        }
        Config.setText("pack_files", "");
        state = count + " mod silindi";
    }

    private void install(String[][] list) {
        if (busy) return;
        busy = true;
        new Thread(() -> {
            StringBuilder failed = new StringBuilder();
            for (String[] mod : list) {
                state = "İndiriliyor: " + mod[0];
                try {
                    if (!FabricLoader.getInstance().isModLoaded(mod[1])) fetch(mod[0], new HashSet<>());
                } catch (Exception e) {
                    failed.append(' ').append(mod[0]);
                }
            }
            state = failed.length() == 0 ? "Bitti. Oyunu kapatıp aç." : "İndirilemedi:" + failed;
            busy = false;
        }).start();
    }

    private static InputStream open(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) URI.create(url).toURL().openConnection();
        c.setRequestProperty("User-Agent", "Ryzexcan/VEXORA");
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        return c.getInputStream();
    }

    private static void fetch(String id, Set<String> done) throws Exception {
        if (!done.add(id)) return;
        String url = "https://api.modrinth.com/v2/project/" + id + "/version?loaders="
                + URLEncoder.encode("[\"fabric\"]", StandardCharsets.UTF_8) + "&game_versions="
                + URLEncoder.encode("[\"1.20.1\"]", StandardCharsets.UTF_8);
        JsonArray versions;
        try (InputStream in = open(url)) {
            versions = JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonArray();
        }
        JsonObject version = versions.get(0).getAsJsonObject();
        for (JsonElement d : version.getAsJsonArray("dependencies")) {
            JsonObject dep = d.getAsJsonObject();
            if (dep.get("dependency_type").getAsString().equals("required") && !dep.get("project_id").isJsonNull()
                    && !dep.get("project_id").getAsString().equals("P7dR8mSH")) fetch(dep.get("project_id").getAsString(), done);
        }
        JsonObject file = version.getAsJsonArray("files").get(0).getAsJsonObject();
        for (JsonElement f : version.getAsJsonArray("files"))
            if (f.getAsJsonObject().get("primary").getAsBoolean()) file = f.getAsJsonObject();
        String name = Path.of(file.get("filename").getAsString()).getFileName().toString();
        Path target = FabricLoader.getInstance().getGameDir().resolve("mods").resolve(name);
        if (!name.endsWith(".jar") || Files.exists(target)) return;
        byte[] data;
        try (InputStream in = open(file.get("url").getAsString())) {
            data = in.readAllBytes();
        }
        String sha = String.format("%040x", new java.math.BigInteger(1, MessageDigest.getInstance("SHA-1").digest(data)));
        if (!sha.equals(file.getAsJsonObject("hashes").get("sha1").getAsString())) throw new java.io.IOException("bozuk");
        Files.write(target, data);
        Config.setText("pack_files", Config.text("pack_files") + name + "/");
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        status = state;
        c.fill(0, 0, width, height, 0x90140A30);
        Theme.panel(c, 4, 4, width - 8, height - 8, "Mod Kurulumu");
        for (int i = 0; i < SHOWN.length; i++) {
            int x = width / 2 - 154 + i % 2 * 156, y = 26 + i / 2 * 26;
            Theme.box(c, x, y, 152, 23, 0xF01C1438, 0xF0121834, 0);
            c.drawItem(new net.minecraft.item.ItemStack(picture(i)), x + 4, y + 3);
            c.drawText(textRenderer, Theme.t(SHOWN[i][2]), x + 24, y + 3, 0xFFFFFFFF, false);
            var m = c.getMatrices();
            m.push();
            m.translate(x + 24, y + 14, 0);
            m.scale(0.7f, 0.7f, 1);
            c.drawText(textRenderer, Theme.t(SHOWN[i][3]), 0, 0, 0xFF9A90C0, false);
            m.pop();
        }
        c.drawCenteredTextWithShadow(textRenderer, status, width / 2, 184, 0xC9B8FF);
        for (var child : children())
            if (child instanceof net.minecraft.client.gui.widget.ClickableWidget w) w.render(c, mx, my, delta);
    }
}
