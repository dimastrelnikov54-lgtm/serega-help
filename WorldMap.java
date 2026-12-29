package dev.serega;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;

/** Только рельеф и свои метки: игроки и мобы не показываются. */
public class WorldMap {
    public static int[] scan(Minecraft mc, int size, int step) {
        int[] map = new int[size * size];
        var pos = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < size; dx++) {
            int previous = Integer.MIN_VALUE;
            for (int dz = 0; dz < size; dz++) {
                int x = mc.player.getBlockX() + (dx - size / 2) * step;
                int z = mc.player.getBlockZ() + (dz - size / 2) * step;
                int y = mc.level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                pos.set(x, y, z);
                int color = mc.level.getBlockState(pos).getMapColor(mc.level, pos).col;
                // тени от высоты, чтобы был виден рельеф
                float light = previous == Integer.MIN_VALUE || y == previous ? 0.9f : y > previous ? 1.02f : 0.78f;
                previous = y;
                int r = Math.min(255, (int) (((color >> 16) & 255) * light));
                int gr = Math.min(255, (int) (((color >> 8) & 255) * light));
                int b = Math.min(255, (int) ((color & 255) * light));
                map[dx * size + dz] = 0xFF000000 | r << 16 | gr << 8 | b;
            }
        }
        return map;
    }

    public static void draw(GuiGraphics g, Minecraft mc, int[] map, int size, int step, int left, int top, int cell) {
        int side = size * cell;
        int half = side / 2;
        Ui.round(g, left - 5, top - 5, side + 10, side + 10, half + 5, Ui.BORDER);
        Ui.round(g, left - 3, top - 3, side + 6, side + 6, half + 3, 0xFF0C2247);
        double r = size / 2.0;
        for (int dx = 0; dx < size; dx++) {
            double off = dx + 0.5 - r;
            double chord = Math.sqrt(Math.max(0, r * r - off * off));
            int from = (int) Math.ceil(r - chord - 0.5), to = (int) Math.floor(r + chord - 0.5);
            // одинаковые соседние клетки рисуются одним куском, чтобы не падал FPS
            for (int dz = from; dz <= to; ) {
                int end = dz + 1;
                while (end <= to && map[dx * size + end] == map[dx * size + dz]) end++;
                g.fill(left + dx * cell, top + dz * cell, left + (dx + 1) * cell, top + end * cell, map[dx * size + dz]);
                dz = end;
            }
        }
        double perBlock = (double) cell / step;
        if (Config.on(Config.RADAR)) {
            for (var e : mc.level.entitiesForRendering()) {
                if (e == mc.player || !(e instanceof Mob || e instanceof Player)) continue;
                // как в ванильной игре: невидимые и присевшие не показываются
                if (e.isInvisible() || (e instanceof Player && e.isCrouching())) continue;
                double x = (e.getX() - mc.player.getX()) * perBlock, z = (e.getZ() - mc.player.getZ()) * perBlock;
                if (x * x + z * z > (half - 3) * (half - 3)) continue;
                int color = e instanceof Player ? 0xFFFFFFFF : e instanceof Enemy ? 0xFFFF5555 : 0xFF55FF88;
                int px = left + half + (int) x, pz = top + half + (int) z;
                Ui.round(g, px - 3, pz - 3, 6, 6, 3, 0xFF000000);
                Ui.round(g, px - 2, pz - 2, 4, 4, 2, color);
            }
        }
        if (Config.on(Config.WAYPOINTS)) {
            for (var p : Waypoints.here(mc)) {
                double x = (p.x() - mc.player.getX()) * perBlock, z = (p.z() - mc.player.getZ()) * perBlock;
                double length = Math.sqrt(x * x + z * z);
                // далёкие метки прижимаются к краю карты
                if (length > half - 4) { x *= (half - 4) / length; z *= (half - 4) / length; }
                Ui.round(g, left + half + (int) x - 3, top + half + (int) z - 3, 7, 7, 4,
                        Waypoints.COLORS[p.color() % Waypoints.COLORS.length]);
            }
        }
        Ui.center(g, "N", left + half, top + 2, Ui.TEXT);
        Ui.center(g, "S", left + half, top + side - 11, Ui.TEXT);
        Ui.text(g, "W", left + 3, top + half - 4, Ui.TEXT);
        Ui.text(g, "E", left + side - 9, top + half - 4, Ui.TEXT);
        Ui.round(g, left + half - 3, top + half - 3, 6, 6, 3, Ui.ACCENT);
        Ui.round(g, left + half - 2, top + half - 2, 4, 4, 2, Ui.TEXT);
    }
}
