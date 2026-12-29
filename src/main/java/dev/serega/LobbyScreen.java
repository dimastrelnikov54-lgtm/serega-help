package dev.serega;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Главное меню "Серега бустит". */
public class LobbyScreen extends Screen {
    private static SoundInstance music;

    public LobbyScreen() { super(Component.literal("Серега бустит")); }

    @Override
    protected void init() {
        add(Config.t("Одиночная игра", "Singleplayer"), 0, () -> minecraft.setScreen(new SelectWorldScreen(this)));
        add(Config.t("Сетевая игра", "Multiplayer"), 1, () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        add(Config.t("Настройки", "Options"), 2, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        add(Config.t("Меню Серега Help", "Seryoga Help menu"), 3, () -> minecraft.setScreen(new MenuScreen()));
        add(Config.t("Выйти из игры", "Quit game"), 4, () -> minecraft.stop());
    }

    private void add(String text, int i, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run())
                .bounds(width / 2 - 100, height / 4 + 40 + i * 24, 200, 20).build());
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

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xFF35106E, 0xFF081A52);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 4f);
        g.pose().scale(3f, 3f);
        g.drawCenteredString(font, Config.t("§lСерега бустит", "§lSeryoga Boosts"), 0, 0, 0xFFC9A6FF);
        g.pose().popMatrix();
    }
}
