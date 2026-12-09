package com.omnitrix.client.mixin;

import com.omnitrix.client.OmnitrixClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    @SuppressWarnings("unchecked")
    @Inject(method = "<init>", at = @At("TAIL"))
    private void omnitrix$addAlienLayer(EntityRendererProvider.Context context, boolean slim, CallbackInfo callback) {
        LivingEntityRendererAccessor<AvatarRenderState, PlayerModel> renderer =
            (LivingEntityRendererAccessor<AvatarRenderState, PlayerModel>) (Object) this;
        RenderLayerParent<AvatarRenderState, PlayerModel> parent =
            (RenderLayerParent<AvatarRenderState, PlayerModel>) (Object) this;
        renderer.omnitrix$addLayer(new OmnitrixClient.Alien3DModelLayer(parent));
    }

    @SuppressWarnings("unchecked")
    @Inject(method = "renderLeftHand", at = @At("TAIL"))
    private void omnitrix$renderFirstPersonWrist(
            PoseStack poseStack, SubmitNodeCollector collector, int packedLight, Identifier texture,
            boolean sleeve, CallbackInfo callback) {
        LivingEntityRendererAccessor<AvatarRenderState, PlayerModel> renderer =
            (LivingEntityRendererAccessor<AvatarRenderState, PlayerModel>) (Object) this;
        OmnitrixClient.Alien3DModelLayer.submitFirstPersonWrist(
            poseStack, collector, packedLight, renderer.omnitrix$getModel());
    }
}
