package dev.serega;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Меню: три вкладки, Escape закрывает. */
public class MenuScreen extends Screen {
    private static final int[][] ITEMS = {
            {Config.HUD, Config.MAP, Config.WAYPOINTS, Config.ARMOR, Config.EFFECTS, Config.FOOD, Config.TNT},
            {Config.INVIS_HP, Config.NIGHT, Config.MUSIC, Config.LOW_FIRE, Config.NO_FIRE},
            {},
            {Config.TOTEMS, Config.ARMOR_WARN}};
    private static final String[] BOOST = {"sodium", "lithium", "ferritecore", "entityculling", "immediatelyfast"};
    private static int tab;

    public MenuScreen() { super(Component.literal("Серега Help")); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int x = width / 2 - 130, y = height / 2 - 115;
        String[] tabs = {Config.t("Функции", "Features"), Config.t("Визуалы", "Visuals"), "FPS", "PvP"};
        g.fillGradient(x, y, x + 260, y + 230, 0xF0281255, 0xF00B1A4A);
        g.drawCenteredString(font, "§l" + Config.t("Серега Help", "Seryoga Help"), width / 2, y + 8, 0xFFC9A6FF);
        g.fill(x + 222, y + 4, x + 254, y + 18, 0xFF6D3FD6);
        g.drawCenteredString(font, Config.t("RU", "EN"), x + 238, y + 7, 0xFFFFFFFF);
        for (int t = 0; t < tabs.length; t++) {
            int tx = x + 10 + t * 61;
            g.fill(tx, y + 22, tx + 57, y + 38, t == tab ? 0xFF8B5CF6 : 0xAA3A3FA0);
            g.drawCenteredString(font, tabs[t], tx + 28, y + 26, 0xFFFFFFFF);
        }
        for (int i = 0; i < ITEMS[tab].length; i++) {
            int id = ITEMS[tab][i], ry = y + 44 + i * 24;
            g.fill(x + 10, ry, x + 250, ry + 20, 0xAA3A3FA0);
            g.drawString(font, Config.name(id), x + 18, ry + 6, 0xFFFFFFFF);
            g.fill(x + 210, ry + 4, x + 240, ry + 16, Config.on(id) ? 0xFF8B5CF6 : 0xFF555566);
            int knob = Config.on(id) ? x + 229 : x + 211;
            g.fill(knob, ry + 5, knob + 10, ry + 15, 0xFFFFFFFF);
        }
        if (tab == 1) button(g, Config.t("Пирог F3: вкл/выкл", "F3 pie chart: on/off"), x, y + 166);
        if (tab == 2) {
            String[] rows = options();
            for (int i = 0; i < rows.length; i++) button(g, rows[i], x, y + 42 + i * 21);
            int mods = 0;
            for (String id : BOOST) if (FabricLoader.getInstance().isModLoaded(id)) mods++;
            g.drawCenteredString(font, Config.t("Моды оптимизации: ", "Performance mods: ") + mods + "/" + BOOST.length,
                    width / 2, y + 216, 0xFFC9A6FF);
        }
    }

    private void button(GuiGraphics g, String text, int x, int y) {
        g.fill(x + 10, y, x + 250, y + 19, 0xFF4B35A8);
        g.drawCenteredString(font, text, x + 130, y + 6, 0xFFFFFFFF);
    }

    private String[] options() {
        var o = minecraft.options;
        return new String[]{
                "VSync: " + onOff(o.enableVsync().get()),
                Config.t("Тени существ: ", "Entity shadows: ") + onOff(o.entityShadows().get()),
                Config.t("Облака: ", "Clouds: ") + onOff(o.cloudStatus().get() != CloudStatus.OFF),
                Config.t("Смешивание биомов: ", "Biome blend: ") + o.biomeBlendRadius().get(),
                Config.t("Дальность существ: ", "Entity distance: ") + Math.round(o.entityDistanceScaling().get() * 100) + "%",
                Config.t("Дальность симуляции: ", "Simulation distance: ") + o.simulationDistance().get(),
                Config.t("Дальность прорисовки: ", "Render distance: ") + o.renderDistance().get(),
                Config.t("§lБуст FPS одной кнопкой", "§lOne-click FPS boost")};
    }

    private static String onOff(boolean value) {
        return value ? Config.t("вкл", "on") : Config.t("выкл", "off");
    }

    private void change(int row) {
        var o = minecraft.options;
        switch (row) {
            case 0 -> o.enableVsync().set(!o.enableVsync().get());
            case 1 -> o.entityShadows().set(!o.entityShadows().get());
            case 2 -> o.cloudStatus().set(o.cloudStatus().get() == CloudStatus.OFF ? CloudStatus.FANCY : CloudStatus.OFF);
            case 3 -> o.biomeBlendRadius().set((o.biomeBlendRadius().get() + 1) % 6);
            case 4 -> o.entityDistanceScaling().set(o.entityDistanceScaling().get() >= 1.0 ? 0.5 : o.entityDistanceScaling().get() + 0.25);
            case 5 -> o.simulationDistance().set(o.simulationDistance().get() >= 12 ? 5 : o.simulationDistance().get() + 1);
            case 6 -> o.renderDistance().set(o.renderDistance().get() >= 16 ? 4 : o.renderDistance().get() + 2);
            default -> {
                // текстуры и дальность прорисовки не меняются
                o.enableVsync().set(false);
                o.framerateLimit().set(260);
                o.entityShadows().set(false);
                o.cloudStatus().set(CloudStatus.OFF);
                o.biomeBlendRadius().set(0);
            }
        }
        o.save();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int x = width / 2 - 130, y = height / 2 - 115;
        double mx = event.x(), my = event.y();
        boolean inside = mx >= x + 10 && mx < x + 250;
        if (mx >= x + 222 && mx < x + 254 && my >= y + 4 && my < y + 18) { Config.switchLanguage(); return true; }
        for (int t = 0; t < 4; t++) {
            int tx = x + 10 + t * 61;
            if (mx >= tx && mx < tx + 57 && my >= y + 22 && my < y + 38) { tab = t; return true; }
        }
        for (int i = 0; i < ITEMS[tab].length; i++) {
            int ry = y + 44 + i * 24;
            if (inside && my >= ry && my < ry + 20) { Config.toggle(ITEMS[tab][i]); return true; }
        }
        if (tab == 1 && inside && my >= y + 166 && my < y + 185) {
            // обычный ванильный пирог, без подсказок
            minecraft.getDebugOverlay().toggleProfilerChart();
            onClose();
            return true;
        }
        if (tab == 2 && inside) {
            for (int i = 0; i < 8; i++) {
                if (my >= y + 42 + i * 21 && my < y + 61 + i * 21) { change(i); return true; }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
