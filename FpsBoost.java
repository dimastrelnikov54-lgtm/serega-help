package dev.serega;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;

/** Одна кнопка: слабые настройки графики и обратно, как было. */
public class FpsBoost {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("serega-fps.properties");

    public static boolean active() { return Files.exists(FILE); }

    public static void toggle(Minecraft mc) {
        var o = mc.options;
        try {
            if (active()) {
                Properties p = new Properties();
                try (var r = Files.newBufferedReader(FILE)) { p.load(r); }
                o.enableVsync().set(Boolean.parseBoolean(p.getProperty("vsync")));
                o.framerateLimit().set(Integer.parseInt(p.getProperty("limit")));
                o.entityShadows().set(Boolean.parseBoolean(p.getProperty("shadows")));
                o.cloudStatus().set(CloudStatus.valueOf(p.getProperty("clouds")));
                o.biomeBlendRadius().set(Integer.parseInt(p.getProperty("blend")));
                o.entityDistanceScaling().set(Double.parseDouble(p.getProperty("entities")));
                o.renderDistance().set(Integer.parseInt(p.getProperty("render")));
                o.simulationDistance().set(Integer.parseInt(p.getProperty("simulation")));
                Files.delete(FILE);
            } else {
                Properties p = new Properties();
                p.setProperty("vsync", "" + o.enableVsync().get());
                p.setProperty("limit", "" + o.framerateLimit().get());
                p.setProperty("shadows", "" + o.entityShadows().get());
                p.setProperty("clouds", o.cloudStatus().get().name());
                p.setProperty("blend", "" + o.biomeBlendRadius().get());
                p.setProperty("entities", "" + o.entityDistanceScaling().get());
                p.setProperty("render", "" + o.renderDistance().get());
                p.setProperty("simulation", "" + o.simulationDistance().get());
                try (var w = Files.newBufferedWriter(FILE)) { p.store(w, null); }
                o.enableVsync().set(false);
                o.framerateLimit().set(260);
                o.entityShadows().set(false);
                o.cloudStatus().set(CloudStatus.OFF);
                o.biomeBlendRadius().set(0);
                o.entityDistanceScaling().set(0.5);
                o.renderDistance().set(Math.min(8, o.renderDistance().get()));
                o.simulationDistance().set(5);
            }
            o.save();
        } catch (IOException | IllegalArgumentException ignored) { }
    }
}
