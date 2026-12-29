package dev.serega;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.Vec3;

/** Метки прямо на экране, в том месте мира, где они стоят. */
public class WorldMarks {
    public static void draw(GuiGraphics g, Minecraft mc, float partial) {
        if (!Config.on(Config.WAYPOINTS) || !mc.options.getCameraType().isFirstPerson()) return;
        Vec3 eye = mc.player.getEyePosition(partial);
        double yaw = Math.toRadians(mc.player.getViewYRot(partial));
        double pitch = Math.toRadians(mc.player.getViewXRot(partial));
        Vec3 forward = new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3 up = right.cross(forward);
        double fov = mc.options.fov().get()
                * mc.player.getFieldOfViewModifier(true, mc.options.fovEffectScale().get().floatValue());
        int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        double focal = h / 2.0 / Math.tan(Math.toRadians(fov) / 2);

        for (var p : Waypoints.here(mc)) {
            double y = p.y() == null ? eye.y : p.y() + 1;
            Vec3 d = new Vec3(p.x() + 0.5 - eye.x, y - eye.y, p.z() + 0.5 - eye.z);
            double depth = d.dot(forward);
            if (depth < 0.1) continue;
            int sx = (int) (w / 2.0 + d.dot(right) / depth * focal);
            int sy = (int) (h / 2.0 - d.dot(up) / depth * focal);
            if (sx < 0 || sx > w || sy < 0 || sy > h) continue;
            Ui.round(g, sx - 4, sy - 4, 8, 8, 4, Waypoints.COLORS[p.color() % Waypoints.COLORS.length]);
            String label = p.name() + "  " + (int) Math.hypot(d.x, d.z) + Config.t(" м", " m");
            Ui.chip(g, label, sx - (Ui.width(label) + 12) / 2, sy + 7, Ui.TEXT);
        }
    }
}
