package dev.serega;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

/** Большая карта с метками: название, цвет, удаление. */
public class MapScreen extends ZScreen {
    private static final int SIZE = 192;
    private static int step = 1;
    private int[] map;
    private String name = "";
    private int color;

    public MapScreen() { super("Карта", 440, 260); }

    private void zoom() {
        step = step >= 8 ? 1 : step * 2;
        map = null;
    }

    @Override
    protected void draw(GuiGraphics g) {
        if (map == null) map = WorldMap.scan(minecraft, SIZE, step);
        int x = vw / 2 - 210, y = vh / 2 - 120;
        WorldMap.draw(g, minecraft, map, SIZE, step, x + 5, y + 5, 1);
        Ui.text(g, "XYZ " + minecraft.player.getBlockX() + " " + minecraft.player.getBlockY() + " " + minecraft.player.getBlockZ(),
                x + 5, y + 208, Ui.TEXT);

        Ui.panel(g, x + 208, y, 212, 240, 12, Ui.PANEL);
        Ui.panel(g, x + 216, y + 8, 196, 20, 8, Ui.CARD);
        Ui.text(g, name.isEmpty() ? Config.t("Название метки...", "Waypoint name...") : name + "_", x + 224, y + 14,
                name.isEmpty() ? Ui.DIM : Ui.TEXT);
        for (int i = 0; i < Waypoints.COLORS.length; i++) {
            int index = i, cx = x + 216 + i * 20;
            if (i == color) Ui.round(g, cx - 2, y + 32, 18, 18, 9, Ui.TEXT);
            Ui.round(g, cx, y + 34, 14, 14, 7, Waypoints.COLORS[i]);
            click(cx, y + 34, 14, 14, () -> color = index);
        }
        button(g, Config.t("Поставить", "Add"), x + 340, y + 32, 72, 18,
                () -> { Waypoints.add(minecraft, name, color); name = ""; });

        var points = Waypoints.here(minecraft);
        int first = Math.max(0, points.size() - 6);
        for (int i = first; i < points.size(); i++) {
            var p = points.get(i);
            int py = y + 58 + (i - first) * 24;
            Ui.panel(g, x + 216, py, 196, 21, 8, Ui.CARD);
            Ui.round(g, x + 222, py + 7, 7, 7, 4, Waypoints.COLORS[p.color() % Waypoints.COLORS.length]);
            Ui.text(g, p.name() + "  " + p.x() + " " + p.z(), x + 234, py + 7, Ui.TEXT);
            button(g, "×", x + 392, py + 2, 17, 17, () -> Waypoints.remove(p));
        }
        button(g, Config.t("Масштаб 1:", "Zoom 1:") + step, x + 216, y + 210, 96, 22, this::zoom);
        button(g, Config.t("Метки: ", "Points: ") + (Config.on(Config.WAYPOINTS) ? "on" : "off"),
                x + 316, y + 210, 96, 22, () -> Config.toggle(Config.WAYPOINTS));
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (name.length() < 14) name += new String(Character.toChars(event.codepoint()));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !name.isEmpty()) {
            name = name.substring(0, name.length() - 1);
            return true;
        }
        return super.keyPressed(event);
    }
}
