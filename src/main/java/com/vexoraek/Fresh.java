package com.vexoraek;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

import java.nio.file.Files;

/** Looks, before anything writes settings, whether this is the first start of the client. */
public class Fresh implements PreLaunchEntrypoint {
    public static boolean fresh;

    @Override
    public void onPreLaunch() {
        fresh = !Files.exists(FabricLoader.getInstance().getConfigDir().resolve("vexora.properties"));
    }
}
