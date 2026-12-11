package com.omnitrix.client.mixin;

import com.omnitrix.client.AlienGeoRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererGeoMixin {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
        at = @At("TAIL"))
    private void omnitrix$captureCreatureModel(
            LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo callback) {
        if ((Object) this instanceof AvatarRenderer<?> && state instanceof AvatarRenderState avatarState) {
            AlienGeoRenderer.capture(entity, avatarState, partialTick);
        }
    }

    @Inject(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At("TAIL"))
    private void omnitrix$renderCreatureModel(
            LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
            CameraRenderState cameraState, CallbackInfo callback) {
        if (!((Object) this instanceof AvatarRenderer<?>) || !(state instanceof AvatarRenderState avatarState)) {
            return;
        }
        int formId = com.omnitrix.client.OmnitrixClient.clientAliensByEntityId.getOrDefault(avatarState.id, -1);
        if (formId >= 0 && formId < com.omnitrix.AlienData.ALIENS.length) {
            AlienGeoRenderer.render(avatarState, poseStack, collector, cameraState);
        }
    }
}
