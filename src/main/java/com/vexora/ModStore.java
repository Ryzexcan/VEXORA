package com.vexora;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import com.vexora.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

public class ModStore extends Screen {
    private static final String API = "https://api.modrinth.com/v2/";
    private static final String[][] POPULAR = {{"sodium", "Sodium (FPS)"}, {"lithium", "Lithium (performans)"},
            {"iris", "Iris (shader)"}, {"ferrite-core", "FerriteCore (bellek)"}, {"entityculling", "Entity Culling (FPS)"},
            {"modmenu", "Mod Menu"}, {"xaeros-minimap", "Xaero Mini Harita"}, {"appleskin", "AppleSkin"}, {"in-game-account-switcher", "Hesap Değiştirici"}, {"zoomify", "Zoomify"},
            {"continuity", "Continuity (bağlı cam)"}, {"lambdynamiclights", "Dinamik Işık"}, {"litematica", "Litematica"},
            {"jade", "Jade (blok bilgisi)"}, {"shulkerboxtooltip", "Shulker Önizleme"}, {"notenoughanimations", "Animasyonlar"}};
    private static int page;
    private final Screen parent;
    private final List<String[]> results = new ArrayList<>(Arrays.asList(POPULAR));
    private TextFieldWidget field;
    private volatile String status = "Kurulan modlar oyunu yeniden başlatınca açılır";
    private volatile boolean busy, dirty;

    public ModStore(Screen parent) {
        super(Text.literal("Mod Mağazası"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        String old = field == null ? "" : field.getText();
        field = addDrawableChild(new TextFieldWidget(textRenderer, width / 2 - 150, 24, 236, 20, Text.literal("Mod ara")));
        field.setText(old);
        addDrawableChild(ButtonWidget.builder(Text.literal("Ara"), b -> search())
                .dimensions(width / 2 + 90, 24, 60, 20).build());
        synchronized (results) {
            for (int i = 0; i < 8 && page * 8 + i < results.size(); i++) {
                String[] r = results.get(page * 8 + i);
                addDrawableChild(ButtonWidget.builder(Text.literal("Kur: " + r[1]), b -> run(() -> {
                    install(r[0], new HashSet<>());
                    status = r[1] + " kuruldu. Oyunu kapatıp aç.";
                })).dimensions(width / 2 - 150 + i % 2 * 152, 52 + i / 2 * 24, 148, 20).build());
            }
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Sonraki"), b -> {
            page = (page + 1) % Math.max(1, (results.size() + 7) / 8);
            clearAndInit();
        }).dimensions(width / 2 + 56, 154, 70, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Geri"), b -> close())
                .dimensions(width / 2 - 50, 154, 100, 20).build());
    }

    private interface Job {
        void run() throws Exception;
    }

    private void run(Job job) {
        if (busy) return;
        busy = true;
        status = "İndiriliyor, bekle...";
        new Thread(() -> {
            try {
                job.run();
            } catch (Exception e) {
                status = "Hata: " + e.getMessage();
            }
            busy = false;
        }).start();
    }

    private void search() {
        String q = field.getText();
        run(() -> {
            String url = API + "search?limit=8&query=" + enc(q) + "&facets="
                    + enc("[[\"project_type:mod\"],[\"categories:fabric\"],[\"versions:1.19.4\"]]");
            JsonArray hits = json(url).getAsJsonObject().getAsJsonArray("hits");
            synchronized (results) {
                results.clear();
                page = 0;
                for (JsonElement h : hits) results.add(new String[]{h.getAsJsonObject().get("project_id").getAsString(),
                        h.getAsJsonObject().get("title").getAsString()});
            }
            status = hits.size() + " sonuç";
            dirty = true;
        });
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static InputStream open(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) URI.create(url).toURL().openConnection();
        c.setRequestProperty("User-Agent", "Ryzexcan/VEXORA");
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        return c.getInputStream();
    }

    private static JsonElement json(String url) throws Exception {
        try (InputStream in = open(url)) {
            return JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static void install(String id, Set<String> done) throws Exception {
        if (!done.add(id) || FabricLoader.getInstance().isModLoaded(id)) return;
        JsonArray versions = json(API + "project/" + id + "/version?loaders=" + enc("[\"fabric\"]")
                + "&game_versions=" + enc("[\"1.19.4\"]")).getAsJsonArray();
        if (versions.isEmpty()) throw new Exception("1.19.4 sürümü yok");
        JsonObject version = versions.get(0).getAsJsonObject();
        for (JsonElement d : version.getAsJsonArray("dependencies")) {
            JsonObject dep = d.getAsJsonObject();
            if (dep.get("dependency_type").getAsString().equals("required") && !dep.get("project_id").isJsonNull()) {
                String need = dep.get("project_id").getAsString();
                if (!need.equals("P7dR8mSH")) install(need, done); // Fabric API is already here
            }
        }
        JsonObject file = version.getAsJsonArray("files").get(0).getAsJsonObject();
        for (JsonElement f : version.getAsJsonArray("files"))
            if (f.getAsJsonObject().get("primary").getAsBoolean()) file = f.getAsJsonObject();
        byte[] data;
        try (InputStream in = open(file.get("url").getAsString())) {
            data = in.readAllBytes();
        }
        String sha = String.format("%040x", new java.math.BigInteger(1, MessageDigest.getInstance("SHA-1").digest(data)));
        if (!sha.equals(file.getAsJsonObject("hashes").get("sha1").getAsString())) throw new Exception("dosya bozuk indi");
        String name = Path.of(file.get("filename").getAsString()).getFileName().toString();
        if (!name.endsWith(".jar")) throw new Exception("jar değil");
        Files.write(FabricLoader.getInstance().getGameDir().resolve("mods").resolve(name), data);
    }

    @Override
    public void tick() {
        field.tick();
        if (dirty) {
            dirty = false;
            clearAndInit();
        }
    }

    @Override
    public void render(net.minecraft.client.util.math.MatrixStack matrices_, int mx, int my, float delta) {
        var c = new com.vexora.DrawContext(matrices_);
        renderBackgroundTexture(c.getMatrices());
        c.drawCenteredTextWithShadow(textRenderer, "§d§lVEXORA §9§lMod Mağazası", width / 2, 8, 0xFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer, status, width / 2, 182, 0xC9B8FF);
        super.render(c.getMatrices(), mx, my, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
