package dev.serega;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

/** Калькулятор в правом верхнем углу: мышью или клавиатурой. */
public class CalcScreen extends ZScreen {
    private static String input = "";
    public static String result = "0";
    private static final String KEYS = "C()/789*456-123+0.%=";

    public CalcScreen() { super("Калькулятор", 320, 240); }

    @Override
    protected void draw(GuiGraphics g) {
        int x = vw - 146, y = 8;
        Ui.panel(g, x, y, 138, 190, 12, Ui.PANEL);
        String shown = input.length() > 22 ? input.substring(input.length() - 22) : input;
        Ui.panel(g, x + 6, y + 6, 126, 34, 8, Ui.CARD);
        Ui.text(g, shown, x + 12, y + 12, Ui.DIM);
        Ui.text(g, "= " + result, x + 12, y + 26, Ui.TEXT);
        for (int i = 0; i < KEYS.length(); i++) {
            char key = KEYS.charAt(i);
            button(g, String.valueOf(key), x + 6 + (i % 4) * 32, y + 45 + (i / 4) * 28, 30, 25, () -> press(key));
        }
    }

    private void press(char key) {
        if (key == 'C') { input = ""; result = "0"; }
        else if (key == '=') result = Calc.solve(input);
        else if (input.length() < 60) input += key;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        int c = event.codepoint();
        if (c == '=') press('=');
        else if ("0123456789+-*/().,%^".indexOf(c) >= 0) press((char) c);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) { press('='); return true; }
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE) {
            if (!input.isEmpty()) input = input.substring(0, input.length() - 1);
            return true;
        }
        return super.keyPressed(event);
    }
}
