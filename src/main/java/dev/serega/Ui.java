package dev.serega;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/** Стиль Zippersoft: сглаженные панели и гладкий шрифт. */
public class Ui {
    public static final int PANEL = 0xD0143A72, CARD = 0xC01C4A8C, BORDER = 0x905FA8FF,
            ACCENT = 0xFF2F8CFF, TEXT = 0xFFFFFFFF, DIM = 0xFFA9C4EA;
    private static final Style STYLE = Style.EMPTY.withFont(
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("serega", "ui")));

    private static Font font() { return Minecraft.getInstance().font; }

    private static Component styled(String s) { return Component.literal(s).withStyle(STYLE); }

    public static int width(String s) { return font().width(styled(s)); }

    public static void text(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(font(), styled(s), x, y, color, false);
    }

    public static void center(GuiGraphics g, String s, int x, int y, int color) {
        text(g, s, x - width(s) / 2, y, color);
    }

    public static void big(GuiGraphics g, String s, int cx, int y, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate((float) cx, (float) y);
        g.pose().scale(scale, scale);
        center(g, s, 0, 0, color);
        g.pose().popMatrix();
    }

    /** Скруглённый прямоугольник, рисуется в настоящих пикселях экрана. */
    public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        float k = g.pose().m00() * (float) Minecraft.getInstance().getWindow().getGuiScale();
        g.pose().pushMatrix();
        g.pose().translate((float) x, (float) y);
        g.pose().scale(1f / k, 1f / k);
        int pw = Math.round(w * k), ph = Math.round(h * k);
        int pr = Math.min(Math.round(r * k), Math.min(pw, ph) / 2);
        g.fill(0, pr, pw, ph - pr, color);
        for (int i = 0; i < pr; i++) {
            double dy = pr - i - 0.5;
            double inset = pr - Math.sqrt(pr * (double) pr - dy * dy);
            int full = (int) Math.ceil(inset);
            int edge = ((int) ((color >>> 24) * (full - inset)) << 24) | (color & 0xFFFFFF);
            for (int row : new int[]{i, ph - 1 - i}) {
                g.fill(full, row, pw - full, row + 1, color);
                if (full > 0) {
                    g.fill(full - 1, row, full, row + 1, edge);
                    g.fill(pw - full, row, pw - full + 1, row + 1, edge);
                }
            }
        }
        g.pose().popMatrix();
    }

    public static void panel(GuiGraphics g, int x, int y, int w, int h, int r, int fill) {
        round(g, x, y, w, h, r, BORDER);
        round(g, x + 1, y + 1, w - 2, h - 2, r - 1, fill);
    }

    public static void toggle(GuiGraphics g, int x, int y, boolean on) {
        round(g, x, y, 22, 11, 6, on ? ACCENT : 0xFF415778);
        round(g, on ? x + 12 : x + 1, y + 1, 9, 9, 5, TEXT);
    }

    public static void chip(GuiGraphics g, String s, int x, int y, int color) {
        panel(g, x, y, width(s) + 12, 15, 6, PANEL);
        text(g, s, x + 6, y + 3, color);
    }
}
