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
            for (int dz = 0; dz < size; dz++) {
                int x = mc.player.getBlockX() + (dx - size / 2) * step;
                int z = mc.player.getBlockZ() + (dz - size / 2) * step;
                pos.set(x, mc.level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
                map[dx * size + dz] = 0xFF000000 | mc.level.getBlockState(pos).getMapColor(mc.level, pos).col;
            }
        }
        return map;
    }

    public static void draw(GuiGraphics g, Minecraft mc, int[] map, int size, int step, int left, int top, int cell) {
        g.fill(left - 2, top - 2, left + size * cell + 2, top + size * cell + 2, 0xFF8B5CF6);
        for (int dx = 0; dx < size; dx++) {
            for (int dz = 0; dz < size; dz++) {
                g.fill(left + dx * cell, top + dz * cell, left + (dx + 1) * cell, top + (dz + 1) * cell, map[dx * size + dz]);
            }
        }
        if (Config.on(Config.WAYPOINTS)) {
            for (int[] p : Waypoints.here(mc)) {
                int cx = size / 2 + (p[0] - mc.player.getBlockX()) / step;
                int cz = size / 2 + (p[1] - mc.player.getBlockZ()) / step;
                if (cx < 0 || cz < 0 || cx >= size || cz >= size) continue;
                int x = left + cx * cell, y = top + cz * cell;
                g.fill(x - 2, y - 2, x + 3, y + 3, 0xFFFF3DB8);
            }
        }
        int mid = size / 2 * cell;
        g.fill(left + mid - 1, top + mid - 1, left + mid + 2, top + mid + 2, 0xFFFFFFFF);
    }
}
