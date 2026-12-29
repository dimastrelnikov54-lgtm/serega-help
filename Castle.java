package dev.serega;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;

/**
 * Замок на 0 0: запоминает точки на плачущем обсидиане, замечает новые шалкеры
 * и по прошлым интервалам считает, когда ждать следующий.
 */
public class Castle {
    private static final int R = 48, Y1 = 45, Y2 = 100, W = R * 2 + 1;
    private static final int VOLUME = W * W * (Y2 - Y1 + 1);
    /** позиция точки -> был ли там шалкер при прошлой проверке (null - ещё не смотрели) */
    private static final Map<BlockPos, Boolean> SPOTS = new HashMap<>();
    private static final List<Long> INTERVALS = new ArrayList<>();
    private static Object level;
    private static int cursor, ticks;
    private static long lastSpawn;
    private static boolean near;

    public static void tick(Minecraft mc) {
        if (level != mc.level) { level = mc.level; SPOTS.clear(); INTERVALS.clear(); lastSpawn = 0; cursor = 0; }
        near = Config.on(Config.CASTLE) && mc.level.dimension() == Level.OVERWORLD
                && Math.hypot(mc.player.getX(), mc.player.getZ()) < 96;
        if (!near) {
            // пока нас не было, спавны не видны - старую точку отсчёта забываем
            lastSpawn = 0;
            SPOTS.replaceAll((pos, seen) -> null);
            return;
        }
        var pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 6000; i++, cursor = (cursor + 1) % VOLUME) {
            int x = cursor % W - R, z = cursor / W % W - R, y = Y1 + cursor / (W * W);
            if (!mc.level.hasChunk(x >> 4, z >> 4)) continue;
            if (mc.level.getBlockState(pos.set(x, y, z)).is(Blocks.CRYING_OBSIDIAN)) SPOTS.putIfAbsent(pos.immutable(), null);
        }
        if (++ticks % 10 != 0) return;
        boolean spawned = false;
        for (var spot : SPOTS.entrySet()) {
            BlockPos p = spot.getKey();
            if (!mc.level.hasChunk(p.getX() >> 4, p.getZ() >> 4)) { spot.setValue(null); continue; }
            boolean has = mc.level.getBlockState(p).getBlock() instanceof ShulkerBoxBlock
                    || mc.level.getBlockState(p.above()).getBlock() instanceof ShulkerBoxBlock;
            if (Boolean.FALSE.equals(spot.getValue()) && has) spawned = true;
            spot.setValue(has);
        }
        long now = System.currentTimeMillis();
        if (spawned && now - lastSpawn > 5000) {
            if (lastSpawn > 0 && now - lastSpawn < 600_000) {
                INTERVALS.add(now - lastSpawn);
                if (INTERVALS.size() > 7) INTERVALS.remove(0);
            }
            lastSpawn = now;
        }
    }

    public static void draw(GuiGraphics g, int screenWidth) {
        if (!near) return;
        String text;
        int color = Ui.TEXT;
        if (SPOTS.isEmpty()) {
            text = Config.t("Замок: ищу точки шалкеров...", "Castle: looking for spots...");
        } else if (lastSpawn == 0) {
            text = Config.t("Замок: жду первый спавн", "Castle: waiting for a spawn");
        } else {
            long passed = (System.currentTimeMillis() - lastSpawn) / 1000;
            if (INTERVALS.isEmpty()) {
                text = Config.t("Замок: спавн был ", "Castle: spawn was ") + passed + Config.t(" с назад, учусь", " s ago, learning");
            } else {
                long[] sorted = INTERVALS.stream().mapToLong(Long::longValue).sorted().toArray();
                long left = sorted[sorted.length / 2] / 1000 - passed;
                if (left > 0) {
                    text = Config.t("Шалкер примерно через ", "Shulker in about ") + String.format("%d:%02d", left / 60, left % 60);
                    if (left <= 10) color = 0xFFFFD23F;
                } else {
                    text = Config.t("Шалкер вот-вот", "Shulker any moment");
                    color = 0xFF7CFFA0;
                }
            }
        }
        Ui.chip(g, text, screenWidth / 2 - (Ui.width(text) + 12) / 2, 42, color);
    }
}
