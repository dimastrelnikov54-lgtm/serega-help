package dev.serega;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

/** Настройка биндов: написать команду, нажать кнопку, нажать клавишу. */
public class BindScreen extends ZScreen {
    private String command = "/";
    private boolean waiting;
    private int page;

    public BindScreen() { super("Бинды", 340, 260); }

    @Override
    protected void draw(GuiGraphics g) {
        int x = vw / 2 - 160, y = vh / 2 - 120;
        Ui.panel(g, x, y, 320, 240, 14, Ui.PANEL);
        Ui.big(g, Config.t("Бинды команд", "Command binds"), x + 160, y + 10, 1.4f, Ui.TEXT);
        Ui.panel(g, x + 10, y + 30, 300, 22, 8, Ui.CARD);
        Ui.text(g, command + "_", x + 18, y + 37, Ui.TEXT);
        button(g, waiting ? Config.t("Нажми клавишу... (Esc - отмена)", "Press a key... (Esc cancels)")
                : Config.t("Назначить клавишу", "Assign a key"), x + 10, y + 56, 300, 22,
                () -> waiting = command.length() > 1);

        int pages = Math.max(1, (Binds.ALL.size() + 4) / 5);
        page = Math.min(page, pages - 1);
        for (int i = page * 5; i < Binds.ALL.size() && i < page * 5 + 5; i++) {
            var bind = Binds.ALL.get(i);
            int by = y + 84 + (i - page * 5) * 26;
            Ui.panel(g, x + 10, by, 300, 23, 8, Ui.CARD);
            Ui.chip(g, bind.keyName(), x + 14, by + 4, Ui.TEXT);
            Ui.text(g, bind.command, x + 110, by + 8, Ui.DIM);
            button(g, "×", x + 288, by + 3, 17, 17, () -> Binds.remove(bind));
        }
        if (pages > 1) {
            button(g, (page + 1) + "/" + pages, x + 135, y + 216, 50, 18, () -> page = (page + 1) % pages);
        }
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (!waiting && command.length() < 40) command += new String(Character.toChars(event.codepoint()));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (waiting) {
            if (event.key() != GLFW.GLFW_KEY_ESCAPE) {
                Binds.add(event.key(), command);
                command = "/";
            }
            waiting = false;
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !command.isEmpty()) {
            command = command.substring(0, command.length() - 1);
            return true;
        }
        return super.keyPressed(event);
    }
}
