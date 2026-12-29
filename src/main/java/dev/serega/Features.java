package dev.serega;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.Items;

public class Features {
    private static final int SIZE = 40;
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static int[] map;
    private static int ticks;
    private static int tntFuse = -1;
    private static MobEffectInstance night;

    public static void tick(Minecraft mc) {
        if (mc.screen != null && mc.screen.getClass() == TitleScreen.class) mc.setScreen(new LobbyScreen());
        if (mc.level == null || mc.player == null) { map = null; night = null; return; }

        while (Keys.menu.consumeClick()) if (mc.screen == null) mc.setScreen(new MenuScreen());
        while (Keys.bigMap.consumeClick()) if (mc.screen == null) mc.setScreen(new MapScreen());
        while (Keys.addPoint.consumeClick()) Waypoints.add(mc);
        while (Keys.showPoints.consumeClick()) Config.toggle(Config.WAYPOINTS);

        nightVision(mc);

        tntFuse = -1;
        for (var e : mc.level.entitiesForRendering()) {
            // только динамит, который реально виден
            if (e instanceof PrimedTnt tnt && mc.player.distanceTo(tnt) < 32 && mc.player.hasLineOfSight(tnt)
                    && (tntFuse < 0 || tnt.getFuse() < tntFuse)) tntFuse = tnt.getFuse();
        }

        if (Config.on(Config.MAP) && (map == null || ++ticks % 10 == 0)) map = WorldMap.scan(mc, SIZE, 2);
    }

    // эффект только на клиенте; настоящее зелье с сервера не трогаем
    private static void nightVision(Minecraft mc) {
        var current = mc.player.getEffect(MobEffects.NIGHT_VISION);
        if (Config.on(Config.NIGHT)) {
            if (current == null) {
                night = new MobEffectInstance(MobEffects.NIGHT_VISION, MobEffectInstance.INFINITE_DURATION, 0, false, false, false);
                mc.player.addEffect(night);
            }
        } else if (night != null) {
            if (current == night) mc.player.removeEffect(MobEffects.NIGHT_VISION);
            night = null;
        }
    }

    public static void hud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();

        if (Config.on(Config.MAP) && map != null) WorldMap.draw(g, mc, map, SIZE, 2, 6, 6, 2);
        if (Config.on(Config.HUD)) {
            label(g, mc, "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(), 6, 92);
            label(g, mc, "FPS " + mc.getFps(), 6, 106);
        }
        if (Config.on(Config.ARMOR)) {
            int x = w / 2 + 100;
            for (var slot : ARMOR) {
                var stack = mc.player.getItemBySlot(slot);
                if (stack.isEmpty()) continue;
                g.renderItem(stack, x, h - 30);
                if (stack.isDamageableItem()) {
                    int left = stack.getMaxDamage() - stack.getDamageValue();
                    g.drawCenteredString(mc.font, String.valueOf(left), x + 8, h - 12, 0xFFFFFFFF);
                }
                x += 26;
            }
        }
        if (Config.on(Config.FOOD)) {
            var food = mc.player.getFoodData();
            label(g, mc, String.format(Config.t("Еда %d | насыщение %.1f", "Food %d | saturation %.1f"), food.getFoodLevel(), food.getSaturationLevel()), w / 2 + 10, h - 62);
        }
        if (Config.on(Config.TOTEMS)) {
            var inv = mc.player.getInventory();
            int totems = 0;
            for (int i = 0; i < inv.getContainerSize(); i++) {
                if (inv.getItem(i).is(Items.TOTEM_OF_UNDYING)) totems += inv.getItem(i).getCount();
            }
            label(g, mc, Config.t("Тотемы: ", "Totems: ") + totems, 6, h / 2);
        }
        if (Config.on(Config.ARMOR_WARN)) {
            for (var slot : ARMOR) {
                var stack = mc.player.getItemBySlot(slot);
                if (stack.isDamageableItem() && stack.getMaxDamage() - stack.getDamageValue() < stack.getMaxDamage() / 10) {
                    g.drawCenteredString(mc.font, Config.t("§c§lБроня ломается!", "§c§lArmor is breaking!"), w / 2, h / 2 - 40, 0xFFFF5555);
                    break;
                }
            }
        }
        // значки со счётчиком чуть правее центра экрана
        int x = w / 2 + 24, y = h / 2 + 14;
        if (Config.on(Config.TNT) && tntFuse >= 0) {
            box(g, x, y);
            g.renderItem(new ItemStack(Items.TNT), x + 6, y + 3);
            g.drawCenteredString(mc.font, String.format("%.1f", tntFuse / 20f), x + 14, y + 22, 0xFFFF6666);
            x += 32;
        }
        if (Config.on(Config.EFFECTS)) {
            for (var effect : mc.player.getActiveEffects()) {
                if (effect.isInfiniteDuration()) continue;
                int sec = effect.getDuration() / 20;
                box(g, x, y);
                g.blitSprite(RenderPipelines.GUI_TEXTURED, Gui.getMobEffectSprite(effect.getEffect()), x + 5, y + 2, 18, 18);
                g.drawCenteredString(mc.font, String.format("%d:%02d", sec / 60, sec % 60), x + 14, y + 22, 0xFFFFFFFF);
                x += 32;
            }
        }
    }

    private static void box(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + 29, y + 32, 0xB0281255);
    }

    private static void label(GuiGraphics g, Minecraft mc, String text, int x, int y) {
        g.fill(x - 2, y - 2, x + mc.font.width(text) + 4, y + 10, 0xB0281255);
        g.drawString(mc.font, text, x + 1, y, 0xFFE4D4FF);
    }
}
