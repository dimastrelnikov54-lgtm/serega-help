package dev.serega;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

/** Меню: категории слева, поиск сверху, функции карточками. */
public class MenuScreen extends ZScreen {
    /** id >= 0: переключатель из Config, иначе кнопка-действие. */
    private record Card(int cat, String title, String desc, int id, Runnable action) { }

    private static int category;
    private String query = "";
    private int scroll;

    public MenuScreen() { super("Zippersoft", 440, 270); }

    private List<Card> cards() {
        List<Card> list = new ArrayList<>();
        add(list, 0, Config.INVIS_HP, "Два кольца и HP", "Two rings and HP");
        add(list, 0, Config.NIGHT, "Видно в темноте", "See in the dark");
        add(list, 0, Config.LOW_FIRE, "Огонь ниже на экране", "Lower fire overlay");
        add(list, 0, Config.NO_FIRE, "Без огня на экране", "Hide fire overlay");
        add(list, 0, Config.MUSIC, "Мелодия в меню", "Main menu music");
        list.add(new Card(0, Config.t("Пирог F3", "F3 pie chart"), Config.t("Ванильная диаграмма", "Vanilla chart"), -1,
                () -> { minecraft.getDebugOverlay().toggleProfilerChart(); onClose(); }));

        add(list, 1, Config.HUD, "Координаты и FPS", "Coordinates and FPS");
        add(list, 1, Config.MAP, "Мини-карта в углу", "Corner minimap");
        add(list, 1, Config.RADAR, "Мобы и игроки", "Mobs and players");
        add(list, 1, Config.ROTATE, "Поворот за взглядом", "Turns with you");
        add(list, 1, Config.CASTLE, "Отсчёт у замка 0 0", "Countdown at 0 0");
        add(list, 1, Config.WAYPOINTS, "Свои метки на карте", "Your own waypoints");
        list.add(new Card(1, Config.t("Большая карта", "World map"), Config.t("Метки и масштаб (M)", "Waypoints, zoom (M)"), -1,
                () -> minecraft.setScreen(new MapScreen())));
        add(list, 1, Config.CALC, "Открывается на K", "Opens with K");
        list.add(new Card(1, Config.t("Открыть калькулятор", "Open calculator"), "+ - × ÷ ( ) ^ %", -1,
                () -> minecraft.setScreen(new CalcScreen())));
        add(list, 1, Config.FOOD, "Насыщение на еде", "Saturation on food bar");

        list.add(new Card(1, Config.t("Бинды команд", "Command binds"), Config.t("Команда на клавишу", "Command on a key"), -1,
                () -> minecraft.setScreen(new BindScreen())));
        add(list, 1, Config.SHULKER, "Запуск на J", "Start with J");

        add(list, 2, Config.ARMOR, "Прочность у хотбара", "Durability by hotbar");
        add(list, 2, Config.EFFECTS, "Значки со временем", "Icons with time left");
        add(list, 2, Config.TNT, "Видимый динамит", "Visible TNT");
        add(list, 2, Config.TOTEMS, "Тотемы в инвентаре", "Totems you carry");
        add(list, 2, Config.ARMOR_WARN, "Меньше 10% прочности", "Below 10% durability");

        var o = minecraft.options;
        list.add(new Card(3, Config.t("Буст FPS", "FPS boost"), FpsBoost.active()
                ? Config.t("вкл - нажми, чтобы вернуть", "on - click to restore") : Config.t("выкл", "off"), -1,
                () -> FpsBoost.toggle(minecraft)));
        for (String id : new String[]{"sodium", "lithium", "ferritecore", "entityculling", "immediatelyfast"}) {
            list.add(new Card(3, id, FabricLoader.getInstance().isModLoaded(id)
                    ? Config.t("установлен", "installed") : Config.t("нет в папке mods", "not in mods folder"), -1, () -> { }));
        }
        option(list, "VSync", onOff(o.enableVsync().get()), () -> o.enableVsync().set(!o.enableVsync().get()));
        option(list, Config.t("Тени существ", "Entity shadows"), onOff(o.entityShadows().get()),
                () -> o.entityShadows().set(!o.entityShadows().get()));
        option(list, Config.t("Облака", "Clouds"), onOff(o.cloudStatus().get() != CloudStatus.OFF),
                () -> o.cloudStatus().set(o.cloudStatus().get() == CloudStatus.OFF ? CloudStatus.FANCY : CloudStatus.OFF));
        option(list, Config.t("Смешивание биомов", "Biome blend"), "" + o.biomeBlendRadius().get(),
                () -> o.biomeBlendRadius().set((o.biomeBlendRadius().get() + 1) % 6));
        option(list, Config.t("Дальность существ", "Entity distance"), Math.round(o.entityDistanceScaling().get() * 100) + "%",
                () -> o.entityDistanceScaling().set(o.entityDistanceScaling().get() >= 1.0 ? 0.5 : o.entityDistanceScaling().get() + 0.25));
        option(list, Config.t("Симуляция", "Simulation"), "" + o.simulationDistance().get(),
                () -> o.simulationDistance().set(o.simulationDistance().get() >= 12 ? 5 : o.simulationDistance().get() + 1));
        option(list, Config.t("Прорисовка", "Render distance"), "" + o.renderDistance().get(),
                () -> o.renderDistance().set(o.renderDistance().get() >= 16 ? 4 : o.renderDistance().get() + 2));
        return list;
    }

    private void add(List<Card> list, int cat, int id, String ru, String en) {
        list.add(new Card(cat, Config.name(id), Config.t(ru, en), id, () -> Config.toggle(id)));
    }

    private void option(List<Card> list, String title, String value, Runnable change) {
        list.add(new Card(3, title, value, -1, () -> { change.run(); minecraft.options.save(); }));
    }

    private static String onOff(boolean value) { return value ? Config.t("вкл", "on") : Config.t("выкл", "off"); }

    @Override
    protected void draw(GuiGraphics g) {
        String[] cats = {Config.t("Визуалы", "Visuals"), Config.t("Функции", "Features"), "PvP", Config.t("Оптимизация", "FPS")};
        int x = vw / 2 - 210, y = vh / 2 - 125;

        Ui.panel(g, x, y, 420, 36, 12, Ui.PANEL);
        Ui.big(g, "Zippersoft", x + 56, y + 11, 1.5f, Ui.TEXT);
        Ui.panel(g, x + 190, y + 8, 180, 20, 8, Ui.CARD);
        Ui.text(g, query.isEmpty() ? Config.t("Поиск...", "Search...") : query + "_", x + 198, y + 14,
                query.isEmpty() ? Ui.DIM : Ui.TEXT);
        button(g, Config.t("RU", "EN"), x + 378, y + 8, 34, 20, Config::switchLanguage);

        Ui.panel(g, x, y + 42, 112, 208, 12, Ui.PANEL);
        for (int i = 0; i < cats.length; i++) {
            int index = i, cy = y + 52 + i * 26;
            if (i == category && query.isEmpty()) Ui.panel(g, x + 6, cy, 100, 22, 8, 0xE02F6FD0);
            Ui.text(g, cats[i], x + 14, cy + 7, Ui.TEXT);
            click(x + 6, cy, 100, 22, () -> { category = index; scroll = 0; query = ""; });
        }

        Ui.panel(g, x + 118, y + 42, 302, 208, 12, Ui.PANEL);
        String q = query.toLowerCase(Locale.ROOT);
        List<Card> shown = new ArrayList<>();
        for (Card c : cards()) {
            if (q.isEmpty() ? c.cat == category : c.title.toLowerCase(Locale.ROOT).contains(q)) shown.add(c);
        }
        int rows = (shown.size() + 1) / 2;
        scroll = Math.max(0, Math.min(scroll, rows - 4));
        for (int i = scroll * 2; i < shown.size() && i < scroll * 2 + 8; i++) {
            Card c = shown.get(i);
            int cx = x + 126 + (i % 2) * 145, cy = y + 50 + (i / 2 - scroll) * 49;
            Ui.panel(g, cx, cy, 141, 45, 9, hover(cx, cy, 141, 45) ? 0xE0285CAA : Ui.CARD);
            Ui.text(g, c.title, cx + 8, cy + 9, Ui.TEXT);
            Ui.text(g, c.desc, cx + 8, cy + 28, Ui.DIM);
            if (c.id >= 0) Ui.toggle(g, cx + 112, cy + 28, Config.on(c.id));
            click(cx, cy, 141, 45, c.action);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (query.length() < 18) query += new String(Character.toChars(event.codepoint()));
        scroll = 0;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            return true;
        }
        return super.keyPressed(event);
    }
}
