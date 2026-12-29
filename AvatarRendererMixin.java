package dev.serega.mixin;

import dev.serega.Config;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityAttachment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL"))
    private void serega$showHealth(Avatar target, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        var me = Minecraft.getInstance().player;
        // только невидимые, только в прямой видимости
        if (!Config.on(Config.INVIS_HP) || me == null || target == me || !target.isInvisible() || !me.hasLineOfSight(target)) return;

        float hp = target.getHealth() + target.getAbsorptionAmount();
        ChatFormatting color = hp > 14 ? ChatFormatting.GREEN
                : hp > 7 ? ChatFormatting.YELLOW : ChatFormatting.RED;

        // только здоровье, без ника
        state.nameTag = Component.literal("❤ " + (int) Math.ceil(hp) + " HP ❤")
                .withStyle(color, ChatFormatting.BOLD);
        state.nameTagAttachment = target.getAttachments()
                .getNullable(EntityAttachment.NAME_TAG, 0, target.getYRot(partialTick));
    }
}
