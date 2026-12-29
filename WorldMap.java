package dev.serega;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Карта рисуется одной текстурой, а не тысячами прямоугольников.
 * Рельеф читается по несколько столбцов за тик, поэтому нет фризов.
 */
public class WorldMap {
    public static final WorldMap MINI = new WorldMap("mini", 96, true);
    public static final WorldMap BIG = new WorldMap("big", 192, false);
    private static final int VIEW = 84;
    private static DynamicTexture ring;
    private static int ringSize;
    private static final Identifier RING = Identifier.fromNamespaceAndPath("serega", "map_ring");

    public final int size;
    private final boolean circle;
    private final Identifier id;
    private final int[] work;
    private DynamicTexture texture;
    private Object level;
    private int row, workX, workZ, workStep = 1;
    public int centerX, centerZ, step = 1;
    public boolean ready;

    private WorldMap(String name, int size, boolean circle) {
        this.size = size;
        this.circle = circle;
        this.id = Identifier.fromNamespaceAndPath("serega", "map_" + name);
        this.work = new int[size * size];
    }

    public void reset() {
        row = 0;
        ready = false;
    }

    public void update(Minecraft mc, int newStep, int rows) {
        if (level != mc.level) { level = mc.level; reset(); }
        if (row == 0 || newStep != workStep) {
            row = 0;
            workStep = newStep;
            workX = mc.player.getBlockX();
            workZ = mc.player.getBlockZ();
        }
        var pos = new BlockPos.MutableBlockPos();
        for (int n = 0; n < rows && row < size; n++, row++) {
            int previous = Integer.MIN_VALUE;
            int x = workX + (row - size / 2) * workStep;
            for (int dz = 0; dz < size; dz++) {
                int z = workZ + (dz - size / 2) * workStep;
                if (!mc.level.hasChunk(x >> 4, z >> 4)) {
                    work[dz * size + row] = 0xFF0C2247;
                    previous = Integer.MIN_VALUE;
                    continue;
                }
                int y = mc.level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                pos.set(x, y, z);
                int color = mc.level.getBlockState(pos).getMapColor(mc.level, pos).col;
                float light = previous == Integer.MIN_VALUE || y == previous ? 0.92f : y > previous ? 1.08f : 0.74f;
                previous = y;
                int r = Math.min(255, (int) (((color >> 16) & 255) * light));
                int g = Math.min(255, (int) (((color >> 8) & 255) * light));
                int b = Math.min(255, (int) ((color & 255) * light));
                work[dz * size + row] = 0xFF000000 | r << 16 | g << 8 | b;
            }
        }
        if (row >= size) upload(mc);
    }

    private void upload(Minecraft mc) {
        if (texture == null) {
            texture = new DynamicTexture(id.toString(), size, size, true);
            mc.getTextureManager().register(id, texture);
        }
        NativeImage image = texture.getPixels();
        double half = size / 2.0;
        for (int z = 0; z < size; z++) {
            for (int x = 0; x < size; x++) {
                double dx = x + 0.5 - half, dz = z + 0.5 - half;
                boolean outside = circle && dx * dx + dz * dz > half * half;
                image.setPixel(x, z, outside ? 0 : work[z * size + x]);
            }
        }
        texture.upload();
        centerX = workX;
        centerZ = workZ;
        step = workStep;
        row = 0;
        ready = true;
    }

    private void blit(GuiGraphics g, int x, int y, int side) {
        g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0f, 0f, side, side, size, size, size, size);
    }

    /** Гладкая рамка: генерируется один раз под текущий масштаб интерфейса. */
    private static void ring(GuiGraphics g, Minecraft mc, int x, int y, int side) {
        int px = (int) Math.round(side * (double) mc.getWindow().getGuiScale());
        if (ring == null || px != ringSize) {
            ringSize = px;
            ring = new DynamicTexture(RING.toString(), px, px, true);
            NativeImage image = ring.getPixels();
            double half = px / 2.0, unit = px / (double) side;
            for (int iy = 0; iy < px; iy++) {
                for (int ix = 0; ix < px; ix++) {
                    double d = Math.hypot(ix + 0.5 - half, iy + 0.5 - half);
                    double outer = Math.clamp(half - d, 0, 1);
                    double inner = Math.clamp(d - (half - 5 * unit), 0, 1);
                    int alpha = (int) (255 * outer * inner);
                    int rgb = d > half - 1.5 * unit || d < half - 3.5 * unit ? 0x5FA8FF : 0x143A72;
                    image.setPixel(ix, iy, alpha << 24 | rgb);
                }
            }
            ring.upload();
            mc.getTextureManager().register(RING, ring);
        }
        g.blit(RenderPipelines.GUI_TEXTURED, RING, x, y, 0f, 0f, side, side, px, px, px, px);
    }

    private static void dot(GuiGraphics g, double x, double y, int color) {
        int ix = (int) Math.round(x), iy = (int) Math.round(y);
        g.fill(ix - 2, iy - 2, ix + 2, iy + 2, 0xFF000000);
        g.fill(ix - 1, iy - 1, ix + 1, iy + 1, color);
    }

    private static void arrow(GuiGraphics g, float x, float y, float angle) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().rotate(angle);
        for (int i = 0; i < 9; i++) g.fill(-(i / 2) - 1, i - 5, i / 2 + 1, i - 4, 0xFF000000);
        for (int i = 1; i < 7; i++) g.fill(-(i / 2), i - 4, i / 2, i - 3, 0xFFFF4D4D);
        g.pose().popMatrix();
    }

    /** Точки радара и метки. cos/sin - поворот карты, radius > 0 - круглая карта. */
    private static void markers(GuiGraphics g, Minecraft mc, double cx, double cy, double originX, double originZ,
                                double perBlock, double cos, double sin, int radius, int half) {
        if (Config.on(Config.RADAR)) {
            int count = 0;
            for (var e : mc.level.entitiesForRendering()) {
                if (e == mc.player || !(e instanceof Mob || e instanceof Player)) continue;
                if (e.isInvisible() || (e instanceof Player && e.isCrouching())) continue;
                double dx = (e.getX() - originX) * perBlock, dz = (e.getZ() - originZ) * perBlock;
                double x = dx * cos - dz * sin, y = dx * sin + dz * cos;
                if (radius > 0 ? x * x + y * y > radius * radius : Math.max(Math.abs(x), Math.abs(y)) > half - 2) continue;
                dot(g, cx + x, cy + y, e instanceof Player ? 0xFFFFFFFF : e instanceof Enemy ? 0xFFFF5555 : 0xFF55FF88);
                if (++count >= 64) break;
            }
        }
        if (!Config.on(Config.WAYPOINTS)) return;
        for (var p : Waypoints.here(mc)) {
            double dx = (p.x() + 0.5 - originX) * perBlock, dz = (p.z() + 0.5 - originZ) * perBlock;
            double x = dx * cos - dz * sin, y = dx * sin + dz * cos;
            double far = radius > 0 ? Math.hypot(x, y) / radius : Math.max(Math.abs(x), Math.abs(y)) / (half - 4);
            if (far > 1) { x /= far; y /= far; }
            int ix = (int) Math.round(cx + x), iy = (int) Math.round(cy + y);
            int color = Waypoints.COLORS[p.color() % Waypoints.COLORS.length];
            g.fill(ix - 3, iy - 3, ix + 3, iy + 3, 0xFF000000);
            g.fill(ix - 2, iy - 2, ix + 2, iy + 2, color);
        }
    }

    /** Мини-карта в левом верхнем углу. Возвращает нижнюю границу. */
    public static int drawMini(GuiGraphics g, Minecraft mc, float partial) {
        int left = 8, top = 8, outer = VIEW + 8;
        float cx = left + outer / 2f, cy = top + outer / 2f;
        float yaw = mc.player.getViewYRot(partial);
        boolean rotate = Config.on(Config.ROTATE);
        float angle = rotate ? (float) Math.toRadians(180 - yaw) : 0f;
        double cos = Math.cos(angle), sin = Math.sin(angle);
        var at = mc.player.getPosition(partial);
        if (MINI.ready) {
            double perBlock = VIEW / (double) MINI.size;
            double ox = Math.clamp((MINI.centerX + 0.5 - at.x) * perBlock, -3, 3);
            double oz = Math.clamp((MINI.centerZ + 0.5 - at.z) * perBlock, -3, 3);
            g.pose().pushMatrix();
            g.pose().translate(cx, cy);
            g.pose().rotate(angle);
            g.pose().translate((float) ox - VIEW / 2f, (float) oz - VIEW / 2f);
            MINI.blit(g, 0, 0, VIEW);
            g.pose().popMatrix();
            ring(g, mc, left, top, outer);
            markers(g, mc, cx, cy, at.x, at.z, perBlock, cos, sin, VIEW / 2 - 4, 0);
        } else {
            ring(g, mc, left, top, outer);
        }
        arrow(g, cx, cy, rotate ? 0f : (float) Math.toRadians(yaw + 180));
        String[] letters = {"N", "E", "S", "W"};
        for (int i = 0; i < 4; i++) {
            double a = angle + i * Math.PI / 2;
            int x = (int) Math.round(cx + Math.sin(a) * (VIEW / 2 + 1));
            int y = (int) Math.round(cy - Math.cos(a) * (VIEW / 2 + 1));
            Ui.center(g, letters[i], x, y - 4, i == 0 ? 0xFFFF6666 : Ui.TEXT);
        }
        String xyz = mc.player.getBlockX() + ", " + mc.player.getBlockY() + ", " + mc.player.getBlockZ();
        int bottom = top + outer + 2;
        Ui.chip(g, xyz, (int) cx - (Ui.width(xyz) + 12) / 2, bottom, Ui.TEXT);
        var biome = mc.level.getBiome(mc.player.blockPosition()).unwrapKey();
        if (biome.isPresent()) {
            String name = net.minecraft.network.chat.Component
                    .translatable("biome.minecraft." + biome.get().identifier().getPath()).getString();
            Ui.center(g, name, (int) cx, bottom + 18, Ui.DIM);
        }
        return bottom + 30;
    }

    public static void drawBig(GuiGraphics g, Minecraft mc, int x, int y, int side) {
        Ui.panel(g, x - 4, y - 4, side + 8, side + 8, 9, Ui.PANEL);
        if (!BIG.ready) return;
        BIG.blit(g, x, y, side);
        double perBlock = side / (double) (BIG.size * BIG.step);
        double cx = x + side / 2.0, cy = y + side / 2.0;
        double ox = BIG.centerX + 0.5, oz = BIG.centerZ + 0.5;
        markers(g, mc, cx, cy, ox, oz, perBlock, 1, 0, 0, side / 2);
        double px = Math.clamp((mc.player.getX() - ox) * perBlock, -side / 2 + 4, side / 2 - 4);
        double pz = Math.clamp((mc.player.getZ() - oz) * perBlock, -side / 2 + 4, side / 2 - 4);
        arrow(g, (float) (cx + px), (float) (cy + pz), (float) Math.toRadians(mc.player.getYRot() + 180));
        Ui.center(g, "N", (int) cx, y + 3, 0xFFFF6666);
    }
}
