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

    @Override
    protected void init() {
        int x = width / 2 - 110;
        button("FPS ModPack kur", x, 28, 220, () -> {
            com.vexora.VexoraClient.config.setProperty("FPS Modu", "true");
            client.options.getEntityDistanceScaling().setValue(0.75);
            client.options.write();
            install(FPS);
        });
        button("Sodium ekle (bazı telefonlarda çökertir)", x, 50, 220, () -> install(SODIUM));
        button("PvP ModPack kur", x, 72, 220, () -> {
            for (String n : new String[]{"Tuşlar", "Zırh", "Efektler", "Tıklama Hızı", "Otomatik Koşu", "Ateş Kapat", "Totem Sayacı"})
                com.vexora.VexoraClient.config.setProperty(n, "true");
            var manager = client.getResourcePackManager();
            var names = new ArrayList<>(manager.getEnabledNames());
            if (!names.contains("vexora_ek:boxpvp")) names.add("vexora_ek:boxpvp");
            manager.setEnabledProfiles(names);
            client.options.refreshResourcePacks(manager);
            install(PVP);
        });
        button("Paketin kurduğu modları sil", x, 94, 220, this::remove);
        button("Geri", x, 122, 220, this::close);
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
        super.render(c, mx, my, delta);
    }
}
