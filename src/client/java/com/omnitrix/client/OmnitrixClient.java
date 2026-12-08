package com.omnitrix.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.omnitrix.AlienData;
import com.omnitrix.OmnitrixMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class OmnitrixClient implements ClientModInitializer {
    public static int clientCurrentAlien = -1;
    public static long clientUnlockedMask = 3L;
    public static int clientBonusHearts = 0;
    public static boolean clientTutorialSeen = false;

    private static boolean gWasPressed = false;
    private static boolean mWasPressed = false;
    private static boolean rWasPressed = false;
    private static boolean jumpWasPressed = false;
    private static int airJumpsRemaining = 6;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(OmnitrixMod.SyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                clientCurrentAlien = payload.currentAlien();
                clientUnlockedMask = payload.unlockedMask();
                clientBonusHearts = payload.bonusHearts();
                clientTutorialSeen = payload.tutorialSeen();
            });
        });

        // Register 3D Custom Alien Body & Wrist Omnitrix Renderer
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityType == EntityType.PLAYER && entityRenderer instanceof AvatarRenderer<?> avatarRenderer) {
                registrationHelper.register(new Alien3DModelLayer(avatarRenderer));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.level == null) return;

            boolean gDown = InputConstants.isKeyDown(InputConstants.KEY_G);
            boolean mDown = InputConstants.isKeyDown(InputConstants.KEY_M);
            boolean rDown = InputConstants.isKeyDown(InputConstants.KEY_R);

            if (gDown && !gWasPressed) {
                mc.setScreenAndShow(new OmnitrixScreen(!clientTutorialSeen));
            }
            if (mDown && !mWasPressed) {
                ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(1, -1));
            }
            if (rDown && !rWasPressed) {
                ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(2, -1));
            }

            gWasPressed = gDown;
            mWasPressed = mDown;
            rWasPressed = rDown;

            if (clientCurrentAlien >= 0 && AlienData.ALIENS[clientCurrentAlien].lowGravity()) {
                if (mc.player.onGround()) {
                    airJumpsRemaining = 6;
                } else {
                    boolean jumpDown = mc.options.keyJump.isDown();
                    if (jumpDown && !jumpWasPressed && airJumpsRemaining > 0) {
                        Vec3 vel = mc.player.getDeltaMovement();
                        mc.player.setDeltaMovement(vel.x * 1.15, 0.58, vel.z * 1.15);
                        airJumpsRemaining--;
                    }
                    jumpWasPressed = jumpDown;
                }
            }

            if (mc.player.tickCount % 4 == 0 && clientCurrentAlien >= 0) {
                AlienData.Alien alien = AlienData.ALIENS[clientCurrentAlien];
                double r = alien.scale() * 0.45;
                double ox = (mc.player.getRandom().nextDouble() - 0.5) * r * 2;
                double oy = mc.player.getRandom().nextDouble() * (alien.scale() * 1.8);
                double oz = (mc.player.getRandom().nextDouble() - 0.5) * r * 2;
                mc.level.addParticle(new DustParticleOptions(alien.color(), 1.4f),
                    mc.player.getX() + ox, mc.player.getY() + oy, mc.player.getZ() + oz, 0, 0.02, 0);
            }
        });
    }

    public static class Alien3DModelLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
        private static final Identifier WHITE_TEX = Identifier.withDefaultNamespace("textures/misc/white.png");

        public Alien3DModelLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
            super(renderer);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, AvatarRenderState state, float yRot, float xRot) {
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                // 1. 3D Omnitrix Watch on Left Wrist (Human Form)
                if (clientCurrentAlien < 0) {
                    poseStack.pushPose();
                    this.getParentModel().leftArm.translateAndRotate(poseStack);
                    Matrix4f arm = poseStack.last().pose();
                    box(vc, arm, packedLight, -0.08f, 0.42f, -0.14f, 0.28f, 0.12f, 0.28f, 0.08f, 0.08f, 0.08f);
                    box(vc, arm, packedLight, 0.14f, 0.43f, -0.07f, 0.07f, 0.10f, 0.14f, 0.0f, 1.0f, 0.25f);
                    poseStack.popPose();
                    return;
                }

                // 2. Full 3D Alien Body Replacement Geometry
                AlienData.Alien alien = AlienData.ALIENS[clientCurrentAlien];
                float r = ((alien.color() >> 16) & 0xFF) / 255.0f;
                float g = ((alien.color() >> 8) & 0xFF) / 255.0f;
                float b = (alien.color() & 0xFF) / 255.0f;
                float dr = r * 0.65f, dg = g * 0.65f, db = b * 0.65f;

                // 3D Alien Head & Glowing Eyes
                poseStack.pushPose();
                this.getParentModel().head.translateAndRotate(poseStack);
                Matrix4f head = poseStack.last().pose();
                box(vc, head, packedLight, -0.27f, -0.53f, -0.27f, 0.54f, 0.54f, 0.54f, r, g, b);
                // Glowing Green Alien Eyes
                box(vc, head, packedLight, -0.18f, -0.32f, -0.28f, 0.12f, 0.08f, 0.03f, 0.1f, 1.0f, 0.2f);
                box(vc, head, packedLight, 0.06f, -0.32f, -0.28f, 0.12f, 0.08f, 0.03f, 0.1f, 1.0f, 0.2f);
                // Head Crest / Horns for Beast, Fire & Crystal Aliens
                if (alien.element().equals("FIRE") || alien.element().equals("CRYSTAL") || alien.element().equals("BEAST")) {
                    box(vc, head, packedLight, -0.06f, -0.72f, -0.15f, 0.12f, 0.22f, 0.35f, dr, dg, db);
                }
                poseStack.popPose();

                // 3D Muscular Alien Torso + Chest Omnitrix Badge
                poseStack.pushPose();
                this.getParentModel().body.translateAndRotate(poseStack);
                Matrix4f body = poseStack.last().pose();
                boolean bulky = alien.element().equals("STRENGTH") || alien.element().equals("IMPACT") || alien.element().equals("GRAVITY");
                float bw = bulky ? 0.66f : 0.54f;
                float bd = bulky ? 0.40f : 0.30f;
                box(vc, body, packedLight, -bw / 2f, -0.02f, -bd / 2f, bw, 0.76f, bd, r, g, b);
                // Omnitrix Badge on Center Chest
                box(vc, body, packedLight, -0.08f, 0.14f, -bd / 2f - 0.03f, 0.16f, 0.16f, 0.04f, 0.05f, 0.05f, 0.05f);
                box(vc, body, packedLight, -0.05f, 0.17f, -bd / 2f - 0.04f, 0.10f, 0.10f, 0.03f, 0.0f, 1.0f, 0.25f);

                // Special 3D Back Features per Alien Type:
                // A) 3D Wings for Flying Aliens (Big Chill, Stinkfly, Jetray, Ghostfreak, Terraspin, Atomix)
                if (alien.canFly()) {
                    box(vc, body, packedLight, -0.85f, 0.05f, bd / 2f + 0.02f, 0.65f, 0.55f, 0.05f, dr, dg, db);
                    box(vc, body, packedLight, 0.20f, 0.05f, bd / 2f + 0.02f, 0.65f, 0.55f, 0.05f, dr, dg, db);
                }
                // B) Extra Pair of 3D Arms for Four Arms (id == 6)
                if (alien.id() == 6) {
                    box(vc, body, packedLight, -0.62f, 0.34f, -0.12f, 0.26f, 0.65f, 0.26f, dr, dg, db);
                    box(vc, body, packedLight, 0.36f, 0.34f, -0.12f, 0.26f, 0.65f, 0.26f, dr, dg, db);
                }
                // C) 3D Back Crystals / Spikes (Diamondhead, Chromastone, Humungousaur, Bloxx)
                if (alien.element().equals("CRYSTAL") || alien.id() == 15) {
                    box(vc, body, packedLight, -0.18f, 0.02f, bd / 2f, 0.10f, 0.25f, 0.16f, 0.8f, 1.0f, 1.0f);
                    box(vc, body, packedLight, 0.08f, 0.02f, bd / 2f, 0.10f, 0.25f, 0.16f, 0.8f, 1.0f, 1.0f);
                }
                // D) 3D Tail for Speed & Beast Aliens (XLR8, Wildmutt, Rath, Spidermonkey)
                if (alien.element().equals("SPEED") || alien.element().equals("BEAST") || alien.id() == 19) {
                    box(vc, body, packedLight, -0.07f, 0.58f, bd / 2f, 0.14f, 0.14f, 0.65f, dr, dg, db);
                }
                poseStack.popPose();

                // 3D Alien Arms
                poseStack.pushPose();
                this.getParentModel().leftArm.translateAndRotate(poseStack);
box(vc, poseStack.last().pose(), packedLight, -0.08f, -0.12f, -0.14f, 0.28f, 0.76f, 0.28f, dr, dg, db);
poseStack.popPose();
poseStack.pushPose();
this.getParentModel().rightArm.translateAndRotate(poseStack);
box(vc, poseStack.last().pose(), packedLight, -0.20f, -0.12f, -0.14f, 0.28f, 0.76f, 0.28f, dr, dg, db);
poseStack.popPose();
// 3D Alien Legs
poseStack.pushPose();
this.getParentModel().leftLeg.translateAndRotate(poseStack);
box(vc, poseStack.last().pose(), packedLight, -0.14f, 0.0f, -0.14f, 0.28f, 0.76f, 0.28f, r, g, b);
poseStack.popPose();
poseStack.pushPose();
this.getParentModel().rightLeg.translateAndRotate(poseStack);
box(vc, poseStack.last().pose(), packedLight, -0.14f, 0.0f, -0.14f, 0.28f, 0.76f, 0.28f, r, g, b);
poseStack.popPose();
});
}
private void box(VertexConsumer vc, Matrix4f m, int light, float x, float y, float z, float w, float h, float d, float r, float g, float b) {
float x2 = x + w, y2 = y + h, z2 = z + d;
quad(vc, m, light, x, y, z2, x2, y, z2, x2, y2, z2, x, y2, z2, r, g, b);
quad(vc, m, light, x2, y, z, x, y, z, x, y2, z, x2, y2, z, r, g, b);
quad(vc, m, light, x, y, z, x, y, z2, x, y2, z2, x, y2, z, r, g, b);
quad(vc, m, light, x2, y, z2, x2, y, z, x2, y2, z, x2, y2, z2, r, g, b);
quad(vc, m, light, x, y2, z2, x2, y2, z2, x2, y2, z, x, y2, z, r, g, b);
quad(vc, m, light, x, y, z, x2, y, z, x2, y, z2, x, y, z2, r, g, b);
}
private void quad(VertexConsumer vc, Matrix4f m, int light, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, float r, float g, float b) {
vc.addVertex(m, x1, y1, z1).setColor(r, g, b, 1.0f).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
vc.addVertex(m, x2, y2, z2).setColor(r, g, b, 1.0f).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
vc.addVertex(m, x3, y3, z3).setColor(r, g, b, 1.0f).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
vc.addVertex(m, x4, y4, z4).setColor(r, g, b, 1.0f).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
}
}
}
