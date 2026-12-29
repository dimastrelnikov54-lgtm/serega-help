package dev.serega;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/** Метки отдельно для каждого сервера и измерения. */
public class Waypoints {
    public record Point(String line, int x, int z, int color, String name) { }

    public static final int[] COLORS = {0xFFFF3DB8, 0xFFFF5555, 0xFFFFD23F, 0xFF55FF88, 0xFF55CCFF, 0xFFB57BFF};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("serega-points.txt");
    private static final List<String> ALL = new ArrayList<>();

    static {
        try { ALL.addAll(Files.readAllLines(FILE)); } catch (IOException ignored) { }
    }

    private static String prefix(Minecraft mc) {
        var server = mc.getCurrentServer();
        return (server == null ? "local" : server.ip) + "|" + mc.level.dimension().identifier() + "|";
    }

    public static List<Point> here(Minecraft mc) {
        String p = prefix(mc);
        List<Point> out = new ArrayList<>();
        for (String s : ALL) {
            if (!s.startsWith(p)) continue;
            String[] c = s.substring(p.length()).split(" ", 4);
            int color = c.length > 2 ? Integer.parseInt(c[2]) : 0;
            String name = c.length > 3 ? c[3] : Config.t("Метка ", "Point ") + (out.size() + 1);
            out.add(new Point(s, Integer.parseInt(c[0]), Integer.parseInt(c[1]), color, name));
        }
        return out;
    }

    public static void add(Minecraft mc, String name, int color) {
        if (name.isBlank()) name = Config.t("Метка ", "Point ") + (here(mc).size() + 1);
        ALL.add(prefix(mc) + mc.player.getBlockX() + " " + mc.player.getBlockZ() + " " + color + " " + name);
        save();
    }

    public static void remove(Point point) {
        ALL.remove(point.line());
        save();
    }

    private static void save() {
        try { Files.write(FILE, ALL); } catch (IOException ignored) { }
    }
}
