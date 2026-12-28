package com.vexoraek;

import java.util.Properties;

/** The main client is not on the compile path, so it is reached by name. */
public class Theirs {
    private static Class<?> client() {
        try {
            return Class.forName("com.vexora.VexoraClient");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    public static Properties config() {
        try {
            return (Properties) client().getField("config").get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static String[] mods() {
        try {
            return (String[]) client().getField("MODS").get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void save() {
        try {
            client().getMethod("save").invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
