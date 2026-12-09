package com.omnitrix.client.mixin;

import com.omnitrix.client.OmnitrixClient;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    @Shadow @Final
    protected List<RenderLayer<AvatarRenderState, PlayerModel>> layers;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void omnitrix$addAlienLayer(EntityRendererProvider.Context context, boolean slim, CallbackInfo callback) {
        @SuppressWarnings("unchecked")
        RenderLayerParent<AvatarRenderState, PlayerModel> parent =
            (RenderLayerParent<AvatarRenderState, PlayerModel>) (Object) this;
        layers.add(new OmnitrixClient.Alien3DModelLayer(parent));
    }
}
