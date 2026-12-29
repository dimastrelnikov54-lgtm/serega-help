package dev.serega;

import java.util.Random;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Главное меню Zippersoft. */
public class LobbyScreen extends ZScreen {
    private static SoundInstance music;

    public LobbyScreen() { super("Zippersoft", 320, 260); }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xFF0B1E4A, 0xFF1D4F8F);
        Random r = new Random(7);
        long time = System.currentTimeMillis() / 60;
        for (int i = 0; i < 90; i++) {
            int x = (int) ((r.nextInt(2000) + time / (2 + i % 3)) % Math.max(1, width));
            int y = r.nextInt(Math.max(1, height));
            g.fill(x, y, x + 1, y + 1, i % 4 == 0 ? 0xFFBFE0FF : 0x80BFE0FF);
        }
    }

    @Override
    protected void draw(GuiGraphics g) {
        int cx = vw / 2, top = vh / 2 - 110;
        Ui.big(g, "Zippersoft", cx, top, 3.5f, Ui.TEXT);
        Ui.center(g, "Серега Helper", cx, top + 40, Ui.DIM);
        Ui.panel(g, cx - 120, top + 58, 240, 164, 14, Ui.PANEL);
        int x = cx - 108, y = top + 68;
        button(g, Config.t("Одиночная игра", "Singleplayer"), x, y, 216, 24, () -> minecraft.setScreen(new SelectWorldScreen(this)));
        button(g, Config.t("Сетевая игра", "Multiplayer"), x, y + 30, 216, 24, () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        button(g, Config.t("Настройки", "Options"), x, y + 60, 216, 24, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        button(g, Config.t("Меню Zippersoft", "Zippersoft menu"), x, y + 90, 216, 24, () -> minecraft.setScreen(new MenuScreen()));
        button(g, Config.t("Выйти из игры", "Quit game"), x, y + 120, 216, 24, () -> minecraft.stop());
    }

    @Override
    public void tick() {
        minecraft.getMusicManager().stopPlaying();
        if (Config.on(Config.MUSIC) && (music == null || !minecraft.getSoundManager().isActive(music))) {
            music = SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(
                    Identifier.fromNamespaceAndPath("serega", "menu")), 1.0f);
            minecraft.getSoundManager().play(music);
        }
    }

    @Override
    public void removed() {
        if (music != null) minecraft.getSoundManager().stop(music);
        music = null;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
