package com.omnitrix.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import com.omnitrix.AlienData;
import com.omnitrix.OmnitrixMod;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

public final class AlienGeoModel extends GeoModel<AlienGeoAnimatable> {
    public static final DataTicket<Integer> FORM_ID =
        DataTicket.create(OmnitrixMod.MOD_ID + ":creature_form", Integer.class);
    private static final Identifier ANIMATION =
        Identifier.fromNamespaceAndPath(OmnitrixMod.MOD_ID, "creatures/shared");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        AlienData.Alien alien = alienFor(renderState);
        return Identifier.fromNamespaceAndPath(
            OmnitrixMod.MOD_ID, "creatures/" + alien.resourceKey());
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        AlienData.Alien alien = alienFor(renderState);
        return Identifier.fromNamespaceAndPath(
            OmnitrixMod.MOD_ID, "textures/entity/creatures/" + alien.resourceKey() + ".png");
    }

    @Override
    public Identifier getAnimationResource(AlienGeoAnimatable animatable) {
        return ANIMATION;
    }

    @Override
    public void addAdditionalStateData(
            AlienGeoAnimatable animatable, Object relatedObject, GeoRenderState renderState) {
        if (relatedObject instanceof Entity entity) {
            int formId = OmnitrixClient.clientAliensByEntityId.getOrDefault(entity.getId(), -1);
            renderState.addGeckolibData(FORM_ID, formId);
        }
    }

    private static AlienData.Alien alienFor(GeoRenderState renderState) {
        int formId = renderState.getOrDefaultGeckolibData(FORM_ID, -1);
        if (formId < 0 || formId >= AlienData.ALIENS.length) {
            formId = 0;
        }
        return AlienData.ALIENS[formId];
    }
}
