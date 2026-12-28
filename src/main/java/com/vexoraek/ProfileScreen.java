package com.vexoraek;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Properties;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

/** Turns the settings into a short code and back. Macros, waypoints and skin names are never included. */
public class ProfileScreen extends BaseScreen {
    public ProfileScreen(Screen parent) {
        super(parent, "Profil Kodu");
    }

    private static boolean shared(String key) {
        return !(key.startsWith("macro") || key.startsWith("freecam") || key.equals("waypoint") || key.equals("skin")
                || key.equals("pack_files") || key.equals("installed"));
    }

    @Override
    protected void init() {
        button("Kodumu kopyala", width / 2 - 100, 40, 200, () -> {
            try {
                Properties all = new Properties();
                com.vexora.VexoraClient.config.stringPropertyNames().stream().filter(ProfileScreen::shared)
                        .forEach(k -> all.setProperty("a." + k, com.vexora.VexoraClient.config.getProperty(k)));
                Config.keys().stream().filter(ProfileScreen::shared).forEach(k -> all.setProperty("b." + k, Config.text(k)));
                var bytes = new ByteArrayOutputStream();
                try (var out = new OutputStreamWriter(new DeflaterOutputStream(bytes), StandardCharsets.UTF_8)) {
                    all.store(out, null);
                }
                client.keyboard.setClipboard("VEX1-" + Base64.getUrlEncoder().encodeToString(bytes.toByteArray()));
                status = "Kopyalandı";
            } catch (IOException e) {
                status = "Kod oluşturulamadı";
            }
        });
        button("Panodaki kodu yükle", width / 2 - 100, 64, 200, () -> {
            try {
                String code = client.keyboard.getClipboard().trim();
                if (!code.startsWith("VEX1-") || code.length() > 20000) throw new IOException("kod");
                byte[] raw;
                try (var in = new InflaterInputStream(new ByteArrayInputStream(Base64.getUrlDecoder().decode(code.substring(5))))) {
                    raw = in.readNBytes(100000);
                }
                Properties all = new Properties();
                all.load(new StringReader(new String(raw, StandardCharsets.UTF_8)));
                for (String k : all.stringPropertyNames()) {
                    if (k.length() < 3 || !shared(k.substring(2))) continue;
                    if (k.startsWith("a.")) com.vexora.VexoraClient.config.setProperty(k.substring(2), all.getProperty(k));
                    if (k.startsWith("b.")) Config.setText(k.substring(2), all.getProperty(k));
                }
                com.vexora.VexoraClient.save();
                status = "Profil yüklendi";
            } catch (IOException | IllegalArgumentException e) {
                status = "Geçerli bir VEXORA kodu yok";
            }
        });
        button("Geri", width / 2 - 100, 92, 200, this::close);
    }
}
