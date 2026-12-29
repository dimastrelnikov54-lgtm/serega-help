package dev.serega;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/** Метки отдельно для каждого сервера и измерения. */
public class Waypoints {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("serega-points.txt");
    private static final List<String> ALL = new ArrayList<>();

    static {
        try { ALL.addAll(Files.readAllLines(FILE)); } catch (IOException ignored) { }
    }

    private static String prefix(Minecraft mc) {
        var server = mc.getCurrentServer();
        return (server == null ? "local" : server.ip) + "|" + mc.level.dimension().identifier() + "|";
    }

    public static List<int[]> here(Minecraft mc) {
        String p = prefix(mc);
        List<int[]> out = new ArrayList<>();
        for (String s : ALL) {
            if (!s.startsWith(p)) continue;
            String[] c = s.substring(p.length()).split(" ");
            out.add(new int[]{Integer.parseInt(c[0]), Integer.parseInt(c[1])});
        }
        return out;
    }

    public static void add(Minecraft mc) {
        ALL.add(prefix(mc) + mc.player.getBlockX() + " " + mc.player.getBlockZ());
        save();
    }

    public static void removeLast(Minecraft mc) {
        String p = prefix(mc);
        for (int i = ALL.size() - 1; i >= 0; i--) {
            if (ALL.get(i).startsWith(p)) { ALL.remove(i); save(); return; }
        }
    }

    private static void save() {
        try { Files.write(FILE, ALL); } catch (IOException ignored) { }
    }
}
