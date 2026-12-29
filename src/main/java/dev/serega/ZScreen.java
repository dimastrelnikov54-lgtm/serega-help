package dev.serega;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Основа своих экранов: общий масштаб и свои кнопки без ванильных виджетов. */
public abstract class ZScreen extends Screen {
    private record Hit(int x, int y, int w, int h, Runnable action) { }

    private final List<Hit> hits = new ArrayList<>();
    private final int baseW, baseH;
    protected float scale = 1;
    protected int vw, vh, mx, my;

    protected ZScreen(String title, int baseW, int baseH) {
        super(Component.literal(title));
        this.baseW = baseW;
        this.baseH = baseH;
    }

    protected abstract void draw(GuiGraphics g);

    protected void click(int x, int y, int w, int h, Runnable action) { hits.add(new Hit(x, y, w, h, action)); }

    protected boolean hover(int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    protected void button(GuiGraphics g, String label, int x, int y, int w, int h, Runnable action) {
        Ui.panel(g, x, y, w, h, 8, hover(x, y, w, h) ? 0xE02F6FD0 : Ui.CARD);
        Ui.center(g, label, x + w / 2, y + h / 2 - 4, Ui.TEXT);
        click(x, y, w, h, action);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x60040C1E);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        scale = Math.min(1f, Math.min(width / (float) baseW, height / (float) baseH));
        vw = (int) (width / scale);
        vh = (int) (height / scale);
        mx = (int) (mouseX / scale);
        my = (int) (mouseY / scale);
        hits.clear();
        g.pose().pushMatrix();
        g.pose().scale(scale, scale);
        draw(g);
        g.pose().popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x() / scale, y = event.y() / scale;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (x >= h.x && x < h.x + h.w && y >= h.y && y < h.y + h.h) {
                h.action.run();
                return true;
            }
        }
        return false;
    }
}
