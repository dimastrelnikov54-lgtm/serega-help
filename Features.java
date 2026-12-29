package dev.serega;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.Items;

public class Features {
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static int tntFuse = -1;
    private static MobEffectInstance night;
    private static long shulkerStart;
    private static final java.util.Map<Object, Integer> LONGEST = new java.util.HashMap<>();

    public static void tick(Minecraft mc) {
        if (mc.screen != null && mc.screen.getClass() == TitleScreen.class) mc.setScreen(new LobbyScreen());
        if (mc.level == null || mc.player == null) { WorldMap.MINI.reset(); night = null; return; }

        while (Keys.menu.consumeClick()) if (mc.screen == null) mc.setScreen(new MenuScreen());
        while (Keys.bigMap.consumeClick()) if (mc.screen == null) mc.setScreen(new MapScreen());
        while (Keys.addPoint.consumeClick()) Waypoints.add(mc, "", 0);
        while (Keys.showPoints.consumeClick()) Config.toggle(Config.WAYPOINTS);

        while (Keys.calc.consumeClick()) if (mc.screen == null && Config.on(Config.CALC)) mc.setScreen(new CalcScreen());

        while (Keys.shulker.consumeClick()) shulkerStart = System.currentTimeMillis();
        Binds.tick(mc);
        nightVision(mc);
        if (Config.on(Config.INVIS_HP) && mc.level.getGameTime() % 4 == 0) markInvisible(mc);

        tntFuse = -1;
        for (var e : mc.level.entitiesForRendering()) {
            // только динамит, который реально виден
            if (e instanceof PrimedTnt tnt && mc.player.distanceTo(tnt) < 32 && mc.player.hasLineOfSight(tnt)
                    && (tntFuse < 0 || tnt.getFuse() < tntFuse)) tntFuse = tnt.getFuse();
        }

        if (Config.on(Config.MAP)) WorldMap.MINI.update(mc, 1, 12);
        Castle.tick(mc);
    }

    // кольца частиц у ног и над головой, только в прямой видимости
    private static void markInvisible(Minecraft mc) {
        for (var p : mc.level.players()) {
            if (p == mc.player || !p.isInvisible() || mc.player.distanceTo(p) > 32 || !mc.player.hasLineOfSight(p)) continue;
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8;
                double x = p.getX() + Math.cos(a) * 0.7, z = p.getZ() + Math.sin(a) * 0.7;
                mc.level.addParticle(ParticleTypes.END_ROD, x, p.getY() + 0.05, z, 0, 0, 0);
                mc.level.addParticle(ParticleTypes.END_ROD, x, p.getY() + 2.1, z, 0, 0, 0);
            }
        }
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

    public static void hud(GuiGraphics g, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();

        WorldMarks.draw(g, mc, partial);
        int textY = 6;
        boolean map = Config.on(Config.MAP);
        if (map) textY = WorldMap.drawMini(g, mc, partial);
        if (Config.on(Config.HUD)) {
            if (!map) {
                Ui.chip(g, "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(), 4, textY, Ui.TEXT);
                textY += 18;
            }
            Ui.chip(g, "Zippersoft  |  FPS " + mc.getFps(), 4, textY, Ui.DIM);
        }
        Castle.draw(g, w);
        if (Config.on(Config.CALC)) {
            String calc = "K: = " + CalcScreen.result;
            Ui.chip(g, calc, w - Ui.width(calc) - 16, 4, Ui.TEXT);
        }
        if (Config.on(Config.ARMOR)) {
            int count = 0;
            for (var slot : ARMOR) if (!mc.player.getItemBySlot(slot).isEmpty()) count++;
            int x = w / 2 + 98;
            if (count > 0) Ui.panel(g, x, h - 34, count * 24 + 4, 32, 8, Ui.PANEL);
            for (var slot : ARMOR) {
                var stack = mc.player.getItemBySlot(slot);
                if (stack.isEmpty()) continue;
                g.renderItem(stack, x + 6, h - 32);
                if (stack.isDamageableItem()) {
                    int left = stack.getMaxDamage() - stack.getDamageValue();
                    Ui.center(g, String.valueOf(left), x + 14, h - 13, Ui.TEXT);
                }
                x += 24;
            }
        }
        if (Config.on(Config.TOTEMS)) {
            var inv = mc.player.getInventory();
            int totems = 0;
            for (int i = 0; i < inv.getContainerSize(); i++) {
                if (inv.getItem(i).is(Items.TOTEM_OF_UNDYING)) totems += inv.getItem(i).getCount();
            }
            Ui.chip(g, Config.t("Тотемы: ", "Totems: ") + totems, 4, h / 2, Ui.TEXT);
        }
        if (Config.on(Config.ARMOR_WARN)) {
            for (var slot : ARMOR) {
                var stack = mc.player.getItemBySlot(slot);
                if (stack.isDamageableItem() && stack.getMaxDamage() - stack.getDamageValue() < stack.getMaxDamage() / 10) {
                    Ui.center(g, Config.t("Броня ломается!", "Armor is breaking!"), w / 2, h / 2 - 40, 0xFFFF6666);
                    break;
                }
            }
        }
        if (Config.on(Config.SHULKER) && shulkerStart > 0) {
            long sec = (System.currentTimeMillis() - shulkerStart) / 1000;
            if (sec > 180) shulkerStart = 0;
            String text = Config.t("Шалкер: прошло ", "Shulker: ") + sec + Config.t(" с (ждать 60-90)", " s (wait 60-90)");
            Ui.chip(g, text, w / 2 - (Ui.width(text) + 12) / 2, 24, sec >= 60 ? 0xFF7CFFA0 : Ui.TEXT);
        }
        // значки со счётчиком чуть правее центра экрана
        int x = w / 2 + 24, y = h / 2 + 14;
        if (Config.on(Config.TNT) && tntFuse >= 0) {
            Ui.round(g, x - 1, y - 1, 31, 34, 9, 0xFFFF5555);
            box(g, x, y);
            g.renderItem(new ItemStack(Items.TNT), x + 6, y + 3);
            Ui.center(g, String.format("%.1f", tntFuse / 20f), x + 14, y + 22, 0xFFFF6666);
            x += 32;
        }
        if (Config.on(Config.EFFECTS)) {
            for (var effect : mc.player.getActiveEffects()) {
                if (effect.isInfiniteDuration()) continue;
                int sec = effect.getDuration() / 20;
                // обводка цвета эффекта и полоска оставшегося времени
                int tint = 0xFF000000 | effect.getEffect().value().getColor();
                int max = Math.max(effect.getDuration(), LONGEST.getOrDefault(effect.getEffect(), 0));
                LONGEST.put(effect.getEffect(), max);
                Ui.round(g, x - 1, y - 1, 31, 34, 9, tint);
                box(g, x, y);
                Ui.round(g, x + 4, y + 33, Math.max(3, 21 * effect.getDuration() / Math.max(1, max)), 3, 1, tint);
                g.blitSprite(RenderPipelines.GUI_TEXTURED, Gui.getMobEffectSprite(effect.getEffect()), x + 5, y + 2, 18, 18);
                Ui.center(g, String.format("%d:%02d", sec / 60, sec % 60), x + 14, y + 22, Ui.TEXT);
                x += 32;
            }
        }
    }

    private static void box(GuiGraphics g, int x, int y) {
        Ui.panel(g, x, y, 29, 32, 8, Ui.PANEL);
    }
}
