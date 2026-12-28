package com.vexoraek;

import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("vexora-ek.properties");
    private static final Properties P = new Properties();

    static {
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) { P.load(r); }
            catch (IOException e) { System.err.println("VEXORA Ek ayar okunamadi: " + e); }
        }
    }

    public static java.util.Set<String> keys() {
        return P.stringPropertyNames();
    }

    public static int get(String key, int def) {
        try { return Integer.parseInt(P.getProperty(key, "" + def)); }
        catch (NumberFormatException e) { return def; }
    }

    public static String text(String key) {
        return P.getProperty(key, "");
    }

    public static void set(String key, int value) {
        setText(key, "" + value);
    }

    public static void setText(String key, String value) {
        P.setProperty(key, value);
        try (Writer w = Files.newBufferedWriter(FILE)) { P.store(w, null); }
        catch (IOException e) { System.err.println("VEXORA Ek ayar kaydedilemedi: " + e); }
    }
}
