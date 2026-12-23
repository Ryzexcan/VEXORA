package com.vexora;

import com.vexora.mixin.GameRendererAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameMode;

public class Extras {
    private static String fx = "";
    private static boolean fps;

    public static void tick(MinecraftClient mc) {
        if (mc.world == null) {
            fx = "";
            return;
        }
        int sat = VexoraClient.index("sat");
        boolean blur = VexoraClient.on("Hareket Bulanıklığı");
        String want = sat == 0 && !blur ? "" : "fx_" + sat + (blur ? 1 : 0);
        String key = want.isEmpty() ? "" : want + mc.options.getPerspective();
        if (!key.equals(fx)) {
            fx = key;
            if (want.isEmpty()) mc.gameRenderer.disablePostProcessor();
            else ((GameRendererAccessor) mc.gameRenderer).vexoraLoad(new Identifier("vexora", "shaders/post/" + want + ".json"));
        }
        boolean f = VexoraClient.on("FPS Modu");
        if (f != fps) {
            fps = f;
            mc.options.getParticles().setValue(f ? ParticlesMode.MINIMAL : ParticlesMode.ALL);
            mc.options.getCloudRenderMode().setValue(f ? CloudRenderMode.OFF : CloudRenderMode.FANCY);
            mc.options.getEntityShadows().setValue(!f);
            mc.options.getBiomeBlendRadius().setValue(f ? 0 : 2);
        }
        freecam(mc);
    }

    /** Single player only: spectator mode, then back to the saved place and game mode. */
    private static void freecam(MinecraftClient mc) {
        var server = mc.getServer();
        if (server == null || mc.player == null) return;
        boolean want = VexoraClient.on("Serbest Kamera");
        String saved = VexoraClient.config.getProperty("freecam." + server.getSaveProperties().getLevelName());
        if (want == (saved != null)) return;
        String slot = "freecam." + server.getSaveProperties().getLevelName();
        var id = mc.player.getUuid();
        if (want) {
            var me = mc.player;
            VexoraClient.config.setProperty(slot, me.getX() + " " + me.getY() + " " + me.getZ() + " "
                    + mc.interactionManager.getCurrentGameMode().getName());
            server.execute(() -> {
                var s = server.getPlayerManager().getPlayer(id);
                if (s != null) s.changeGameMode(GameMode.SPECTATOR);
            });
        } else {
            String[] c = saved.split(" ");
            VexoraClient.config.remove(slot);
            server.execute(() -> {
                var s = server.getPlayerManager().getPlayer(id);
                if (s == null) return;
                s.requestTeleport(Double.parseDouble(c[0]), Double.parseDouble(c[1]), Double.parseDouble(c[2]));
                s.changeGameMode(GameMode.byName(c[3], GameMode.SURVIVAL));
            });
        }
        VexoraClient.save();
    }
}
