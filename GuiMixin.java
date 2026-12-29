package dev.serega.mixin;

import dev.serega.Config;
import dev.serega.Features;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void serega$hud(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        Features.hud(graphics, delta.getGameTimeDeltaPartialTick(true));
    }

    // насыщение жёлтыми контурами прямо на значках еды, как в AppleSkin
    @Inject(method = "renderFood", at = @At("TAIL"), require = 0)
    private void serega$saturation(GuiGraphics g, Player player, int y, int right, CallbackInfo ci) {
        if (!Config.on(Config.FOOD)) return;
        float saturation = player.getFoodData().getSaturationLevel();
        Identifier icons = Identifier.fromNamespaceAndPath("serega", "textures/gui/saturation.png");
        for (int i = 0; i < Math.ceil(saturation / 2f); i++) {
            float part = saturation / 2f - i;
            int u = part >= 1 ? 27 : part > 0.5f ? 18 : part > 0.25f ? 9 : 0;
            g.blit(RenderPipelines.GUI_TEXTURED, icons, right - i * 8 - 9, y, (float) u, 0f, 9, 9, 256, 256);
        }
    }
}
