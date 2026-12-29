package dev.serega;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MapScreen extends Screen {
    private static final int SIZE = 80;
    private static int step = 2;
    private int[] map;

    public MapScreen() { super(Component.literal("Карта")); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    protected void init() {
        map = WorldMap.scan(minecraft, SIZE, step);
        button(Config.t("Масштаб 1:", "Zoom 1:") + step, 0, () -> { step = step >= 8 ? 1 : step * 2; rebuildWidgets(); });
        button(Config.t("Поставить метку", "Add waypoint"), 1, () -> Waypoints.add(minecraft));
        button(Config.t("Удалить последнюю", "Remove last"), 2, () -> Waypoints.removeLast(minecraft));
        button(Config.t("Метки вкл/выкл", "Waypoints on/off"), 3, () -> Config.toggle(Config.WAYPOINTS));
    }

    private void button(String text, int i, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run())
                .bounds(8, 30 + i * 24, 110, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int cell = Math.max(1, Math.min((width - 140) / SIZE, (height - 20) / SIZE));
        WorldMap.draw(g, minecraft, map, SIZE, step, 130, 10, cell);
    }
}
