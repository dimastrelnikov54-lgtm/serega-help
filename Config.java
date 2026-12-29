package dev.serega;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public static final int HUD = 0, MAP = 1, ARMOR = 2, EFFECTS = 3, FOOD = 4, TNT = 5, MUSIC = 6,
            INVIS_HP = 7, NIGHT = 8, WAYPOINTS = 9, TOTEMS = 10, ARMOR_WARN = 11,
            LOW_FIRE = 12, NO_FIRE = 13, CALC = 14, SHULKER = 15, RADAR = 16, CASTLE = 17, ROTATE = 18;
    public static final String[] NAMES = {"HUD", "Мини-карта", "Броня и прочность", "Таймеры зелий",
            "Насыщение", "Таймер динамита", "Музыка в меню", "Подсветка невидимок", "Ночное зрение", "Метки", "Счётчик тотемов",
            "Броня ломается", "Низкий огонь", "Убрать огонь", "Калькулятор", "Таймер шалкеров", "Радар на карте", "Шалкеры замка", "Карта крутится"};
    private static final String[] NAMES_EN = {"HUD", "Minimap", "Armor durability", "Potion timers",
            "Saturation", "TNT timer", "Menu music", "Invisible highlight", "Night vision", "Waypoints", "Totem counter",
            "Armor warning", "Low fire", "No fire", "Calculator", "Shulker timer", "Map radar", "Castle shulkers", "Rotating map"};
    private static boolean english;
    private static final boolean[] ON = new boolean[NAMES.length];
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("serega.properties");

    static {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) { p.load(r); } catch (IOException ignored) { }
        for (int i = 0; i < ON.length; i++) ON[i] = Boolean.parseBoolean(p.getProperty("v2." + i, String.valueOf(i < LOW_FIRE || i == CALC || i == SHULKER || i >= RADAR)));
        english = "en".equals(p.getProperty("lang"));
    }

    public static boolean on(int i) { return ON[i]; }

    public static void toggle(int i) {
        ON[i] = !ON[i];
        save();
    }

    /** Строка на выбранном языке. */
    public static String t(String ru, String en) { return english ? en : ru; }

    public static String name(int i) { return english ? NAMES_EN[i] : NAMES[i]; }

    public static void switchLanguage() {
        english = !english;
        save();
    }

    private static void save() {
        Properties p = new Properties();
        p.setProperty("lang", english ? "en" : "ru");
        for (int k = 0; k < ON.length; k++) p.setProperty("v2." + k, String.valueOf(ON[k]));
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, null); } catch (IOException ignored) { }
    }
}
