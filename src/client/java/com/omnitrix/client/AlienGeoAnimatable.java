package com.omnitrix.client;

import com.geckolib.animatable.GeoReplacedEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;

public final class AlienGeoAnimatable implements GeoReplacedEntity {
    public static final AlienGeoAnimatable INSTANCE = new AlienGeoAnimatable();
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.creature.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.creature.walk");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private AlienGeoAnimatable() {}

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("Locomotion", state ->
            state.setAndContinue(state.isMoving() ? WALK : IDLE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
