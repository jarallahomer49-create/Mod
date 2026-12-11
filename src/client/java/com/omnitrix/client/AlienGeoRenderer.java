package com.omnitrix.client;

import com.geckolib.renderer.GeoReplacedEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.omnitrix.AlienData;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;
import com.mojang.blaze3d.vertex.PoseStack;

public final class AlienGeoRenderer<R extends AvatarRenderState & GeoRenderState>
        extends GeoReplacedEntityRenderer<AlienGeoAnimatable, Entity, R> {
    private static AlienGeoRenderer<?> activeRenderer;

    private AlienGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new AlienGeoModel(), AlienGeoAnimatable.INSTANCE);
        this.shadowRadius = 0.0f;
    }

    public static void initialize(EntityRendererProvider.Context context) {
        activeRenderer = new AlienGeoRenderer<>(context);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void capture(Entity entity, AvatarRenderState state, float partialTick) {
        AlienGeoRenderer renderer = activeRenderer;
        if (renderer != null) {
            renderer.captureDefaultRenderState(
                AlienGeoAnimatable.INSTANCE, entity, (GeoRenderState) (Object) state, partialTick);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void render(
            AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
            net.minecraft.client.renderer.state.level.CameraRenderState cameraState) {
        AlienGeoRenderer renderer = activeRenderer;
        if (renderer != null) {
            renderer.submit(state, poseStack, collector, cameraState);
        }
    }

    @Override
    public long getInstanceId(AlienGeoAnimatable animatable, Entity relatedObject) {
        return relatedObject.getId();
    }

    @Override
    public void scaleModelForRender(RenderPassInfo<R> renderPassInfo, float widthScale, float heightScale) {
        super.scaleModelForRender(renderPassInfo, widthScale, heightScale);
        int formId = renderPassInfo.renderState().getOrDefaultGeckolibData(AlienGeoModel.FORM_ID, -1);
        if (formId >= 0 && formId < AlienData.ALIENS.length) {
            float scale = AlienData.ALIENS[formId].scale();
            renderPassInfo.poseStack().scale(scale, scale, scale);
        }
    }
}
