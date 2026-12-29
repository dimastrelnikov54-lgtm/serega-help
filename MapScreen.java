package dev.serega;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

/** Большая карта с метками: название, цвет, удаление. */
public class MapScreen extends ZScreen {
    private static int step = 1;
    /** 0 - название, 1..3 - X Y Z */
    private final String[] fields = {"", "", "", ""};
    private static final String[] HINTS = {"Название метки", "X", "Y", "Z"};
    private String error = "";
    private int focus;
    private boolean fresh = true, filled;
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

    private void field(GuiGraphics g, int i, int x, int y, int w) {
        boolean focused = focus == i;
        Ui.panel(g, x, y, w, 20, 8, focused ? 0xE0285CAA : Ui.CARD);
        String value = fields[i];
        Ui.text(g, value.isEmpty() && !focused ? HINTS[i] : value + (focused ? "_" : ""), x + 6, y + 6,
                value.isEmpty() && !focused ? Ui.DIM : Ui.TEXT);
        click(x, y, w, 20, () -> { focus = i; fresh = true; });
    }

    /** X и Z обязательны, Y можно оставить пустым. */
    private void addPoint() {
        try {
            int px = Integer.parseInt(fields[1].trim()), pz = Integer.parseInt(fields[3].trim());
            Integer py = fields[2].isBlank() ? null : Integer.valueOf(fields[2].trim());
            Waypoints.add(minecraft, fields[0], color, px, py, pz);
            fields[0] = "";
            error = "";
        } catch (NumberFormatException e) {
            error = Config.t("Впиши числа в X и Z", "Enter numbers in X and Z");
        }
    }

    @Override
    protected void draw(GuiGraphics g) {
        int x = vw / 2 - 210, y = vh / 2 - 120;
        WorldMap.drawBig(g, minecraft, x + 4, y + 4, 192);
        Ui.text(g, "XYZ " + minecraft.player.getBlockX() + " " + minecraft.player.getBlockY() + " " + minecraft.player.getBlockZ(),
                x + 5, y + 208, Ui.TEXT);
        Ui.text(g, error, x + 5, y + 224, 0xFFFF6666);

        Ui.panel(g, x + 208, y, 212, 240, 12, Ui.PANEL);
        if (!filled) {
            // как в Xaero: сразу подставлено место, где стоишь
            filled = true;
            fields[1] = "" + minecraft.player.getBlockX();
            fields[2] = "" + minecraft.player.getBlockY();
            fields[3] = "" + minecraft.player.getBlockZ();
        }
        field(g, 0, x + 216, y + 8, 196);
        for (int i = 1; i < 4; i++) field(g, i, x + 216 + (i - 1) * 66, y + 32, 64);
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
        if (focus == 0) {
            String value = fields[0] + text;
            fields[0] = value.substring(0, Math.min(14, value.length()));
            return;
        }
        String add = text.replaceAll("[^0-9-]", "");
        if (add.isEmpty()) return;
        String value = (fresh ? "" : fields[focus]) + add;
        fields[focus] = value.substring(0, Math.min(9, value.length()));
        fresh = false;
    }

    /** Вставка "100 64 -200" или "100 -200" раскладывается по полям. */
    private void paste(String text) {
        var found = java.util.regex.Pattern.compile("-?\\d+(\\.\\d+)?").matcher(text);
        var n = new java.util.ArrayList<String>();
        while (found.find()) n.add("" + (int) Math.floor(Double.parseDouble(found.group())));
        if (focus == 0 || n.size() < 2) { type(text.replace('\n', ' ')); return; }
        fields[1] = n.get(0);
        fields[2] = n.size() > 2 ? n.get(1) : "";
        fields[3] = n.get(n.size() > 2 ? 2 : 1);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        type(new String(Character.toChars(event.codepoint())));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isPaste()) { paste(minecraft.keyboardHandler.getClipboard()); return true; }
        if (event.key() == GLFW.GLFW_KEY_TAB) { focus = (focus + 1) % 4; fresh = true; return true; }
        if (event.key() == GLFW.GLFW_KEY_ENTER) { addPoint(); return true; }
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE) {
            if (!fields[focus].isEmpty()) fields[focus] = fields[focus].substring(0, fields[focus].length() - 1);
            fresh = false;
            return true;
        }
        return super.keyPressed(event);
    }
}
