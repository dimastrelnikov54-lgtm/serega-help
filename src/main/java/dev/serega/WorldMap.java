package dev.serega;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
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
                float light = previous == Integer.MIN_VALUE || y == previous ? 0.9f : y > previous ? 1.1f : 0.7f;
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
        Ui.panel(g, left - 5, top - 5, side + 10, side + 10, 9, Ui.PANEL);
        for (int dx = 0; dx < size; dx++) {
            for (int dz = 0; dz < size; dz++) {
                g.fill(left + dx * cell, top + dz * cell, left + (dx + 1) * cell, top + (dz + 1) * cell, map[dx * size + dz]);
            }
        }
        if (Config.on(Config.WAYPOINTS)) {
            for (var p : Waypoints.here(mc)) {
                int cx = size / 2 + Math.floorDiv(p.x() - mc.player.getBlockX(), step);
                int cz = size / 2 + Math.floorDiv(p.z() - mc.player.getBlockZ(), step);
                // далёкие метки прижимаются к краю карты
                cx = Math.max(1, Math.min(size - 2, cx));
                cz = Math.max(1, Math.min(size - 2, cz));
                Ui.round(g, left + cx * cell - 3, top + cz * cell - 3, 7, 7, 4, Waypoints.COLORS[p.color() % Waypoints.COLORS.length]);
            }
        }
        Ui.center(g, "N", left + side / 2, top + 2, Ui.TEXT);
        Ui.center(g, "S", left + side / 2, top + side - 10, Ui.TEXT);
        Ui.text(g, "W", left + 3, top + side / 2 - 4, Ui.TEXT);
        Ui.text(g, "E", left + side - 9, top + side / 2 - 4, Ui.TEXT);
        int mid = size / 2 * cell;
        Ui.round(g, left + mid - 3, top + mid - 3, 6, 6, 3, Ui.TEXT);
    }
}
