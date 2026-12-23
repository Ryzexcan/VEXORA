package com.vexora;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Shows another player's skin on your own character. Only you can see it. */
public class Skins {
    public static volatile Identifier skin;
    public static volatile boolean slim;
    public static volatile String status = "Bir oyuncu adı yaz (sadece sen görürsün)";

    private static JsonObject json(String url) throws Exception {
        try (InputStream in = URI.create(url).toURL().openStream()) {
            return JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    public static void load(String name) {
        if (!name.matches("[A-Za-z0-9_]{1,16}")) {
            status = "Geçersiz oyuncu adı";
            return;
        }
        status = "Aranıyor...";
        new Thread(() -> {
            try {
                String id = json("https://api.mojang.com/users/profiles/minecraft/" + name).get("id").getAsString();
                String b64 = json("https://sessionserver.mojang.com/session/minecraft/profile/" + id)
                        .getAsJsonArray("properties").get(0).getAsJsonObject().get("value").getAsString();
                JsonObject tex = JsonParser.parseString(new String(Base64.getDecoder().decode(b64), StandardCharsets.UTF_8))
                        .getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN");
                String url = tex.get("url").getAsString().replace("http://", "https://");
                NativeImage img;
                try (InputStream in = URI.create(url).toURL().openStream()) {
                    img = NativeImage.read(in);
                }
                if (img.getHeight() != 64) throw new Exception("eski tip skin desteklenmiyor");
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.execute(() -> {
                    Identifier tid = new Identifier("vexora", "custom_skin");
                    mc.getTextureManager().registerTexture(tid, new NativeImageBackedTexture(img));
                    slim = tex.has("metadata");
                    skin = tid;
                    VexoraClient.config.setProperty("skin", name);
                    VexoraClient.save();
                    status = name + " skini takıldı";
                });
            } catch (Exception e) {
                status = "Skin bulunamadı";
            }
        }).start();
    }
}
