package dev.serega;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/** Свои клавиши для команд: одно нажатие отправляет одну команду. */
public class Binds {
    public static final class Bind {
        public final int key;
        public final String command;
        private boolean down;

        Bind(int key, String command) { this.key = key; this.command = command; }

        public String keyName() { return InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString(); }
    }

    public static final List<Bind> ALL = new ArrayList<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("serega-binds.txt");
    private static long last;

    static {
        try {
            for (String line : Files.readAllLines(FILE)) {
                String[] p = line.split("\\|", 2);
                if (p.length == 2) ALL.add(new Bind(Integer.parseInt(p[0]), p[1]));
            }
        } catch (IOException | NumberFormatException ignored) { }
    }

    public static void add(int key, String command) {
        ALL.add(new Bind(key, command));
        save();
    }

    public static void remove(Bind bind) {
        ALL.remove(bind);
        save();
    }

    private static void save() {
        List<String> lines = new ArrayList<>();
        for (Bind b : ALL) lines.add(b.key + "|" + b.command);
        try { Files.write(FILE, lines); } catch (IOException ignored) { }
    }

    public static void tick(Minecraft mc) {
        for (Bind b : ALL) {
            boolean down = InputConstants.isKeyDown(mc.getWindow(), b.key);
            // только по нажатию, не в открытых окнах и не чаще раза в секунду
            if (down && !b.down && mc.screen == null && System.currentTimeMillis() - last > 1000) {
                last = System.currentTimeMillis();
                if (b.command.startsWith("/")) mc.player.connection.sendCommand(b.command.substring(1));
                else mc.player.connection.sendChat(b.command);
            }
            b.down = down;
        }
    }
}
