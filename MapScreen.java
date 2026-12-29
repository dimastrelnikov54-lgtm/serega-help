package dev.serega;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

/** Большая карта с метками: название, цвет, удаление. */
public class MapScreen extends ZScreen {
    private static int step = 1;
    private String name = "", coords = "", error = "";
    private boolean typingCoords;
    private int color;

    public MapScreen() {
        super("Карта", 440, 260);
        WorldMap.BIG.reset();
    }

    private void zoom() {
        step = step >= 8 ? 1 : step * 2;
        WorldMap.BIG.reset();
    }

    @Override
    public void tick() {
        // первый раз целиком, дальше по частям
        if (minecraft.level != null) WorldMap.BIG.update(minecraft, step, WorldMap.BIG.ready ? 24 : WorldMap.BIG.size);
    }

    private void field(GuiGraphics g, String value, String hint, boolean focused, int x, int y, Runnable focus) {
        Ui.panel(g, x, y, 196, 20, 8, focused ? 0xE0285CAA : Ui.CARD);
        Ui.text(g, value.isEmpty() && !focused ? hint : value + (focused ? "_" : ""), x + 8, y + 6,
                value.isEmpty() && !focused ? Ui.DIM : Ui.TEXT);
        click(x, y, 196, 20, focus);
    }

    /** "100 -200" это X Z, "100 64 -200" это X Y Z; пусто - где стоишь. */
    private void addPoint() {
        error = "";
        if (coords.isBlank()) {
            Waypoints.add(minecraft, name, color);
        } else {
            var found = java.util.regex.Pattern.compile("-?\\d+(\\.\\d+)?").matcher(coords);
            var numbers = new java.util.ArrayList<Integer>();
            while (found.find()) numbers.add((int) Math.floor(Double.parseDouble(found.group())));
            if (numbers.size() == 2) Waypoints.add(minecraft, name, color, numbers.get(0), null, numbers.get(1));
            else if (numbers.size() == 3) Waypoints.add(minecraft, name, color, numbers.get(0), numbers.get(1), numbers.get(2));
            else {
                error = Config.t("Нужно: X Z или X Y Z", "Use: X Z or X Y Z");
                return;
            }
        }
        name = "";
        coords = "";
    }

    @Override
    protected void draw(GuiGraphics g) {
        int x = vw / 2 - 210, y = vh / 2 - 120;
        WorldMap.drawBig(g, minecraft, x + 4, y + 4, 192);
        Ui.text(g, "XYZ " + minecraft.player.getBlockX() + " " + minecraft.player.getBlockY() + " " + minecraft.player.getBlockZ(),
                x + 5, y + 208, Ui.TEXT);
        Ui.text(g, error, x + 5, y + 224, 0xFFFF6666);

        Ui.panel(g, x + 208, y, 212, 240, 12, Ui.PANEL);
        field(g, name, Config.t("Название метки", "Waypoint name"), !typingCoords, x + 216, y + 8, () -> typingCoords = false);
        field(g, coords, Config.t("Коорды: X Y Z или X Z", "Coords: X Y Z or X Z"), typingCoords, x + 216, y + 32,
                () -> typingCoords = true);
        for (int i = 0; i < Waypoints.COLORS.length; i++) {
            int index = i, cx = x + 216 + i * 20;
            if (i == color) Ui.round(g, cx - 2, y + 56, 18, 18, 9, Ui.TEXT);
            Ui.round(g, cx, y + 58, 14, 14, 7, Waypoints.COLORS[i]);
            click(cx, y + 58, 14, 14, () -> color = index);
        }
        button(g, Config.t("Поставить", "Add"), x + 340, y + 56, 72, 18, this::addPoint);

        var points = Waypoints.here(minecraft);
        int first = Math.max(0, points.size() - 5);
        for (int i = first; i < points.size(); i++) {
            var p = points.get(i);
            int py = y + 82 + (i - first) * 24;
            Ui.panel(g, x + 216, py, 196, 21, 8, Ui.CARD);
            Ui.round(g, x + 222, py + 7, 7, 7, 4, Waypoints.COLORS[p.color() % Waypoints.COLORS.length]);
            Ui.text(g, p.name() + "  " + p.x() + " " + p.z(), x + 234, py + 7, Ui.TEXT);
            button(g, "×", x + 392, py + 2, 17, 17, () -> Waypoints.remove(p));
        }
        button(g, Config.t("Масштаб 1:", "Zoom 1:") + step, x + 216, y + 210, 96, 22, this::zoom);
        button(g, Config.t("Метки: ", "Points: ") + (Config.on(Config.WAYPOINTS) ? "on" : "off"),
                x + 316, y + 210, 96, 22, () -> Config.toggle(Config.WAYPOINTS));
    }

    private void type(String text) {
        if (typingCoords) coords = (coords + text).substring(0, Math.min(40, coords.length() + text.length()));
        else name = (name + text).substring(0, Math.min(14, name.length() + text.length()));
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        type(new String(Character.toChars(event.codepoint())));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isPaste()) {
            type(minecraft.keyboardHandler.getClipboard().replace('\n', ' '));
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_TAB) { typingCoords = !typingCoords; return true; }
        if (event.key() == GLFW.GLFW_KEY_ENTER) { addPoint(); return true; }
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE) {
            if (typingCoords && !coords.isEmpty()) coords = coords.substring(0, coords.length() - 1);
            else if (!typingCoords && !name.isEmpty()) name = name.substring(0, name.length() - 1);
            return true;
        }
        return super.keyPressed(event);
    }
}
