package com.omnitrix.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.omnitrix.AlienData;
import com.omnitrix.OmnitrixMod;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

public class OmnitrixClient implements ClientModInitializer {
    public static int clientCurrentAlien = -1;
    public static long clientUnlockedMask = 3L;
    public static int clientBonusHearts = 0;
    public static boolean clientTutorialSeen = false;
    public static final Map<Integer, Integer> clientAliensByEntityId = new HashMap<>();

    static KeyMapping openSelectorKey;
    static KeyMapping revertKey;
    static KeyMapping usePowerKey;
    private static boolean jumpWasPressed = false;
    private static int airJumpsRemaining = 6;
    private static int joinTicks = 0;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(OmnitrixMod.MOD_ID, "controls"));
        openSelectorKey = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.omnitrix.open_selector", InputConstants.Type.KEYBOARD, InputConstants.KEY_G, category));
        revertKey = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.omnitrix.revert", InputConstants.Type.KEYBOARD, InputConstants.KEY_M, category));
        usePowerKey = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.omnitrix.use_power", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, category));

        ClientPlayNetworking.registerGlobalReceiver(OmnitrixMod.SyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                if (payload.currentAlien() >= 0 && payload.currentAlien() < AlienData.ALIENS.length) {
                    clientAliensByEntityId.put(payload.entityId(), payload.currentAlien());
                } else {
                    clientAliensByEntityId.remove(payload.entityId());
                }

                Minecraft mc = context.client();
                if (mc.player != null && mc.player.getId() == payload.entityId()) {
                    clientCurrentAlien = payload.currentAlien();
                    clientUnlockedMask = payload.unlockedMask();
                    clientBonusHearts = payload.bonusHearts();
                    clientTutorialSeen = payload.tutorialSeen();
                }
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.level == null) {
                joinTicks = 0;
                jumpWasPressed = false;
                clientCurrentAlien = -1;
                clientUnlockedMask = 3L;
                clientBonusHearts = 0;
                clientTutorialSeen = false;
                clientAliensByEntityId.clear();
                while (openSelectorKey.consumeClick()) {}
                while (revertKey.consumeClick()) {}
                while (usePowerKey.consumeClick()) {}
                return;
            }
            clientCurrentAlien = clientAliensByEntityId.getOrDefault(mc.player.getId(), clientCurrentAlien);

            // Open Tutorial Guide automatically 1 second after entering the world
            joinTicks++;
         if (joinTicks == 20 && !clientTutorialSeen) {

                mc.setScreenAndShow(new OmnitrixScreen(true));
            }

         if (mc.gui.screen() != null) {
             while (openSelectorKey.consumeClick()) {}
             while (revertKey.consumeClick()) {}
             while (usePowerKey.consumeClick()) {}
             jumpWasPressed = mc.options.keyJump.isDown();
             return;
         }

         if (openSelectorKey.consumeClick()) {
                mc.setScreenAndShow(new OmnitrixScreen(!clientTutorialSeen));
            }
         if (revertKey.consumeClick()) {
                ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(1, -1));
            }
         if (usePowerKey.consumeClick()) {
                ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(2, -1));
            }

            if (clientCurrentAlien >= 0 && AlienData.ALIENS[clientCurrentAlien].lowGravity()) {
                if (mc.player.onGround()) {
                    airJumpsRemaining = 6;
                    jumpWasPressed = false;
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

            if (clientCurrentAlien >= 0 && mc.options.getCameraType().isFirstPerson() && mc.player.tickCount % 4 == 0) {
                Vec3 look = mc.player.getLookAngle();
                Vec3 left = new Vec3(look.z, 0, -look.x).normalize().scale(0.32);
                Vec3 wristPos = mc.player.getEyePosition().add(look.scale(0.45)).add(left).add(0, -0.26, 0);
                mc.level.addParticle(new DustParticleOptions(0x00FF44, 0.7f), wristPos.x, wristPos.y, wristPos.z, 0, 0, 0);
            }
        });
    }

    public static class Alien3DModelLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
        private static final Identifier WHITE_TEX = Identifier.withDefaultNamespace("textures/misc/white.png");

        public Alien3DModelLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
            super(renderer);
        }

        public static void submitFirstPersonWrist(
                PoseStack poseStack, SubmitNodeCollector collector, int packedLight, PlayerModel model) {
            submitPart(poseStack, collector, packedLight, model.leftArm, (vc, matrix, light) -> {
                box(vc, matrix, light, -0.09f, 0.40f, -0.15f, 0.30f, 0.14f, 0.30f, 0.08f, 0.08f, 0.08f);
                box(vc, matrix, light, 0.15f, 0.42f, -0.08f, 0.08f, 0.11f, 0.16f, 0.95f, 0.72f, 0.32f);
            });
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, AvatarRenderState state, float yRot, float xRot) {
            submitFirstPersonWrist(poseStack, collector, packedLight, this.getParentModel());
            int alienId = clientAliensByEntityId.getOrDefault(state.id, -1);
            if (alienId < 0 || alienId >= AlienData.ALIENS.length) return;

            AlienData.Alien alien = AlienData.ALIENS[alienId];
            float r = ((alien.color() >> 16) & 0xFF) / 255.0f;
            float g = ((alien.color() >> 8) & 0xFF) / 255.0f;
            float b = (alien.color() & 0xFF) / 255.0f;
            float er = ((alien.eyeColor() >> 16) & 0xFF) / 255.0f;
            float eg = ((alien.eyeColor() >> 8) & 0xFF) / 255.0f;
            float eb = (alien.eyeColor() & 0xFF) / 255.0f;
            float dr = r * 0.65f, dg = g * 0.65f, db = b * 0.65f;
            PlayerModel model = this.getParentModel();

            submitPart(poseStack, collector, packedLight, model.head, (vc, matrix, light) -> {
                box(vc, matrix, light, -0.29f, -0.55f, -0.29f, 0.58f, 0.58f, 0.58f, r, g, b);
                box(vc, matrix, light, -0.19f, -0.33f, -0.31f, 0.13f, 0.08f, 0.03f, er, eg, eb);
                box(vc, matrix, light, 0.06f, -0.33f, -0.31f, 0.13f, 0.08f, 0.03f, er, eg, eb);
                if (alien.id() == 6 || alien.id() == 7) {
                    box(vc, matrix, light, -0.17f, -0.22f, -0.31f, 0.10f, 0.06f, 0.03f, er, eg, eb);
                    box(vc, matrix, light, 0.07f, -0.22f, -0.31f, 0.10f, 0.06f, 0.03f, er, eg, eb);
                }
                if (alien.element().equals("FIRE") || alien.element().equals("CRYSTAL") || alien.element().equals("BEAST")) {
                    box(vc, matrix, light, -0.07f, -0.78f, -0.16f, 0.14f, 0.25f, 0.36f, dr, dg, db);
                }
            });

            boolean bulky = alien.element().equals("STRENGTH") || alien.element().equals("IMPACT") || alien.element().equals("GRAVITY");
            float bodyWidth = bulky ? 0.72f : 0.58f;
            float bodyDepth = bulky ? 0.44f : 0.34f;
            submitPart(poseStack, collector, packedLight, model.body, (vc, matrix, light) -> {
                box(vc, matrix, light, -bodyWidth / 2f, -0.02f, -bodyDepth / 2f, bodyWidth, 0.78f, bodyDepth, r, g, b);
                box(vc, matrix, light, -0.09f, 0.14f, -bodyDepth / 2f - 0.03f, 0.18f, 0.18f, 0.04f, 0.05f, 0.05f, 0.05f);
                box(vc, matrix, light, -0.06f, 0.17f, -bodyDepth / 2f - 0.04f, 0.12f, 0.12f, 0.03f, 0.0f, 1.0f, 0.25f);
                if (alien.canFly()) {
                    box(vc, matrix, light, -0.95f, 0.05f, bodyDepth / 2f + 0.02f, 0.72f, 0.58f, 0.05f, dr, dg, db);
                    box(vc, matrix, light, 0.23f, 0.05f, bodyDepth / 2f + 0.02f, 0.72f, 0.58f, 0.05f, dr, dg, db);
                }
                if (alien.id() == 6) {
                    box(vc, matrix, light, -0.68f, 0.34f, -0.13f, 0.28f, 0.68f, 0.28f, dr, dg, db);
                    box(vc, matrix, light, 0.40f, 0.34f, -0.13f, 0.28f, 0.68f, 0.28f, dr, dg, db);
                }
                if (alien.element().equals("CRYSTAL") || alien.id() == 15) {
                    box(vc, matrix, light, -0.19f, 0.02f, bodyDepth / 2f, 0.11f, 0.28f, 0.18f, 0.8f, 1.0f, 1.0f);
                    box(vc, matrix, light, 0.08f, 0.02f, bodyDepth / 2f, 0.11f, 0.28f, 0.18f, 0.8f, 1.0f, 1.0f);
                }
                if (alien.element().equals("SPEED") || alien.element().equals("BEAST") || alien.id() == 19) {
                    box(vc, matrix, light, -0.08f, 0.58f, bodyDepth / 2f, 0.16f, 0.16f, 0.72f, dr, dg, db);
                }
                drawAlienSignature(vc, matrix, light, alien, r, g, b, dr, dg, db);
            });

            submitPart(poseStack, collector, packedLight, model.leftArm,
                (vc, matrix, light) -> box(vc, matrix, light, -0.10f, -0.13f, -0.16f, 0.32f, 0.80f, 0.32f, dr, dg, db));
            submitPart(poseStack, collector, packedLight, model.rightArm,
                (vc, matrix, light) -> box(vc, matrix, light, -0.22f, -0.13f, -0.16f, 0.32f, 0.80f, 0.32f, dr, dg, db));
            submitPart(poseStack, collector, packedLight, model.leftLeg,
                (vc, matrix, light) -> box(vc, matrix, light, -0.16f, 0.0f, -0.16f, 0.32f, 0.80f, 0.32f, r, g, b));
            submitPart(poseStack, collector, packedLight, model.rightLeg,
                (vc, matrix, light) -> box(vc, matrix, light, -0.16f, 0.0f, -0.16f, 0.32f, 0.80f, 0.32f, r, g, b));
        }

        private static void drawAlienSignature(VertexConsumer vc, Matrix4f m, int light, AlienData.Alien alien,
                float r, float g, float b, float dr, float dg, float db) {
            switch (alien.id()) {
                case 0 -> {
                    box(vc, m, light, -0.36f, 0.18f, -0.18f, 0.18f, 0.48f, 0.22f, 1.0f, 0.34f, 0.04f);
                    box(vc, m, light, 0.18f, 0.18f, -0.18f, 0.18f, 0.48f, 0.22f, 1.0f, 0.34f, 0.04f);
                }
                case 1 -> {
                    box(vc, m, light, -0.48f, 0.06f, 0.02f, 0.34f, 0.48f, 0.08f, 0.62f, 0.9f, 1.0f);
                    box(vc, m, light, 0.14f, 0.06f, 0.02f, 0.34f, 0.48f, 0.08f, 0.62f, 0.9f, 1.0f);
                }
                case 2 -> {
                    box(vc, m, light, -0.38f, 0.18f, -0.24f, 0.18f, 0.42f, 0.30f, dr, dg, db);
                    box(vc, m, light, 0.20f, 0.18f, -0.24f, 0.18f, 0.42f, 0.30f, dr, dg, db);
                    box(vc, m, light, -0.11f, 0.72f, -0.20f, 0.22f, 0.14f, 0.30f, r, g, b);
                }
                case 3 -> {
                    box(vc, m, light, -0.40f, 0.12f, -0.24f, 0.22f, 0.50f, 0.30f, 0.55f, 1.0f, 0.88f);
                    box(vc, m, light, 0.18f, 0.12f, -0.24f, 0.22f, 0.50f, 0.30f, 0.55f, 1.0f, 0.88f);
                }
                case 4 -> {
                    box(vc, m, light, -0.38f, 0.48f, 0.12f, 0.76f, 0.10f, 0.42f, dr, dg, db);
                    box(vc, m, light, -0.12f, 0.22f, -0.25f, 0.24f, 0.20f, 0.08f, 0.16f, 0.95f, 0.9f);
                }
                case 5 -> {
                    box(vc, m, light, -0.42f, 0.04f, -0.20f, 0.28f, 0.30f, 0.30f, dr, dg, db);
                    box(vc, m, light, 0.14f, 0.04f, -0.20f, 0.28f, 0.30f, 0.30f, dr, dg, db);
                    box(vc, m, light, -0.22f, 0.28f, -0.25f, 0.44f, 0.12f, 0.32f, 0.72f, 0.88f, 0.58f);
                }
                case 6 -> {
                    box(vc, m, light, -0.62f, 0.36f, -0.12f, 0.24f, 0.48f, 0.30f, r, g, b);
                    box(vc, m, light, 0.38f, 0.36f, -0.12f, 0.24f, 0.48f, 0.30f, r, g, b);
                }
                case 7 -> {
                    box(vc, m, light, -0.52f, 0.58f, 0.06f, 0.48f, 0.08f, 0.52f, dr, dg, db);
                    box(vc, m, light, 0.04f, 0.58f, 0.06f, 0.48f, 0.08f, 0.52f, dr, dg, db);
                }
                case 8 -> {
                    box(vc, m, light, -0.48f, 0.10f, 0.12f, 0.22f, 0.56f, 0.10f, dr, dg, db);
                    box(vc, m, light, 0.26f, 0.10f, 0.12f, 0.22f, 0.56f, 0.10f, dr, dg, db);
                }
                case 9 -> {
                    box(vc, m, light, -0.40f, 0.20f, -0.22f, 0.80f, 0.12f, 0.08f, 0.08f, 0.95f, 0.25f);
                    box(vc, m, light, -0.12f, 0.05f, -0.24f, 0.24f, 0.42f, 0.06f, 0.08f, 0.95f, 0.25f);
                }
                case 10 -> {
                    box(vc, m, light, -0.42f, 0.16f, 0.14f, 0.22f, 0.42f, 0.10f, 0.72f, 0.72f, 0.88f);
                    box(vc, m, light, 0.20f, 0.16f, 0.14f, 0.22f, 0.42f, 0.10f, 0.72f, 0.72f, 0.88f);
                    box(vc, m, light, -0.08f, 0.72f, -0.18f, 0.16f, 0.22f, 0.22f, 0.86f, 0.86f, 0.92f);
                }
                case 11 -> {
                    box(vc, m, light, -0.42f, 0.06f, -0.20f, 0.84f, 0.16f, 0.36f, dr, dg, db);
                    box(vc, m, light, -0.16f, -0.10f, -0.22f, 0.32f, 0.18f, 0.36f, r, g, b);
                }
                case 12 -> {
                    box(vc, m, light, -0.40f, 0.56f, 0.06f, 0.20f, 0.12f, 0.46f, 0.18f, 0.72f, 0.20f);
                    box(vc, m, light, 0.20f, 0.20f, 0.06f, 0.20f, 0.12f, 0.46f, 0.18f, 0.72f, 0.20f);
                    box(vc, m, light, -0.12f, 0.30f, -0.24f, 0.24f, 0.12f, 0.08f, 0.46f, 0.9f, 0.24f);
                }
                case 13 -> {
                    box(vc, m, light, -0.40f, 0.56f, -0.18f, 0.18f, 0.32f, 0.24f, 0.98f, 0.54f, 0.08f);
                    box(vc, m, light, 0.22f, 0.56f, -0.18f, 0.18f, 0.32f, 0.24f, 0.98f, 0.54f, 0.08f);
                }
                case 14 -> {
                    box(vc, m, light, -0.48f, 0.18f, -0.08f, 0.16f, 0.44f, 0.28f, 0.92f, 0.92f, 0.92f);
                    box(vc, m, light, 0.32f, 0.18f, -0.08f, 0.16f, 0.44f, 0.28f, 0.92f, 0.92f, 0.92f);
                }
                case 15 -> {
                    box(vc, m, light, -0.46f, 0.40f, -0.20f, 0.18f, 0.42f, 0.26f, dr, dg, db);
                    box(vc, m, light, 0.28f, 0.40f, -0.20f, 0.18f, 0.42f, 0.26f, dr, dg, db);
                    box(vc, m, light, -0.36f, 0.10f, 0.18f, 0.72f, 0.18f, 0.12f, r, g, b);
                }
                case 16 -> {
                    box(vc, m, light, -0.54f, 0.34f, 0.10f, 0.44f, 0.38f, 0.08f, dr, dg, db);
                    box(vc, m, light, 0.10f, 0.34f, 0.10f, 0.44f, 0.38f, 0.08f, dr, dg, db);
                }
                case 17 -> {
                    box(vc, m, light, -0.42f, 0.10f, -0.22f, 0.24f, 0.52f, 0.30f, 0.64f, 0.35f, 0.92f);
                    box(vc, m, light, 0.18f, 0.10f, -0.22f, 0.24f, 0.52f, 0.30f, 0.64f, 0.35f, 0.92f);
                    box(vc, m, light, -0.10f, 0.32f, -0.26f, 0.20f, 0.22f, 0.06f, 0.9f, 0.8f, 1.0f);
                }
                case 18 -> {
                    box(vc, m, light, -0.50f, 0.28f, -0.16f, 0.18f, 0.48f, 0.26f, dr, dg, db);
                    box(vc, m, light, 0.32f, 0.28f, -0.16f, 0.18f, 0.48f, 0.26f, dr, dg, db);
                    box(vc, m, light, -0.08f, 0.50f, -0.26f, 0.16f, 0.18f, 0.08f, 1.0f, 0.82f, 0.28f);
                }
                case 19 -> {
                    box(vc, m, light, -0.46f, 0.64f, 0.06f, 0.20f, 0.12f, 0.48f, dr, dg, db);
                    box(vc, m, light, 0.26f, 0.64f, 0.06f, 0.20f, 0.12f, 0.48f, dr, dg, db);
                    box(vc, m, light, -0.10f, 0.10f, 0.18f, 0.20f, 0.12f, 0.42f, r, g, b);
                }
                case 20 -> {
                    box(vc, m, light, -0.48f, 0.20f, -0.18f, 0.22f, 0.34f, 0.24f, 0.58f, 1.0f, 0.48f);
                    box(vc, m, light, 0.26f, 0.20f, -0.18f, 0.22f, 0.34f, 0.24f, 0.58f, 1.0f, 0.48f);
                    box(vc, m, light, -0.14f, 0.58f, -0.22f, 0.28f, 0.20f, 0.28f, 0.58f, 1.0f, 0.48f);
                }
                case 21 -> {
                    box(vc, m, light, -0.50f, 0.30f, 0.08f, 0.38f, 0.14f, 0.46f, dr, dg, db);
                    box(vc, m, light, 0.12f, 0.30f, 0.08f, 0.38f, 0.14f, 0.46f, dr, dg, db);
                }
                case 22 -> {
                    box(vc, m, light, -0.52f, 0.56f, -0.14f, 0.24f, 0.26f, 0.30f, dr, dg, db);
                    box(vc, m, light, 0.28f, 0.56f, -0.14f, 0.24f, 0.26f, 0.30f, dr, dg, db);
                    box(vc, m, light, -0.12f, 0.12f, 0.16f, 0.24f, 0.16f, 0.42f, r, g, b);
                }
                case 23 -> {
                    box(vc, m, light, -0.48f, 0.16f, 0.14f, 0.20f, 0.44f, 0.10f, 0.94f, 0.44f, 0.42f);
                    box(vc, m, light, 0.28f, 0.16f, 0.14f, 0.20f, 0.44f, 0.10f, 0.94f, 0.44f, 0.42f);
                    box(vc, m, light, -0.08f, 0.08f, -0.24f, 0.16f, 0.52f, 0.06f, 0.94f, 0.44f, 0.42f);
                }
                case 24 -> {
                    box(vc, m, light, -0.56f, 0.22f, -0.12f, 0.18f, 0.46f, 0.24f, 0.42f, 0.9f, 1.0f);
                    box(vc, m, light, 0.38f, 0.22f, -0.12f, 0.18f, 0.46f, 0.24f, 0.42f, 0.9f, 1.0f);
                    box(vc, m, light, -0.08f, 0.66f, -0.20f, 0.16f, 0.16f, 0.20f, 0.42f, 0.9f, 1.0f);
                }
                case 25 -> {
                    box(vc, m, light, -0.48f, 0.12f, -0.18f, 0.28f, 0.54f, 0.34f, dr, dg, db);
                    box(vc, m, light, 0.20f, 0.12f, -0.18f, 0.28f, 0.54f, 0.34f, dr, dg, db);
                    box(vc, m, light, -0.12f, 0.66f, -0.20f, 0.24f, 0.14f, 0.28f, r, g, b);
                }
                case 26 -> {
                    box(vc, m, light, -0.50f, 0.10f, 0.08f, 0.40f, 0.48f, 0.10f, dr, dg, db);
                    box(vc, m, light, 0.10f, 0.10f, 0.08f, 0.40f, 0.48f, 0.10f, dr, dg, db);
                    box(vc, m, light, -0.38f, 0.08f, -0.26f, 0.76f, 0.14f, 0.42f, r, g, b);
                }
                case 27 -> {
                    box(vc, m, light, -0.42f, 0.16f, -0.22f, 0.84f, 0.50f, 0.12f, 0.95f, 0.28f, 0.06f);
                    box(vc, m, light, -0.24f, 0.28f, -0.28f, 0.48f, 0.18f, 0.08f, 1.0f, 0.72f, 0.12f);
                }
                case 28 -> {
                    box(vc, m, light, -0.42f, 0.62f, -0.12f, 0.20f, 0.24f, 0.22f, dr, dg, db);
                    box(vc, m, light, 0.22f, 0.62f, -0.12f, 0.20f, 0.24f, 0.22f, dr, dg, db);
                    box(vc, m, light, -0.08f, 0.12f, -0.25f, 0.16f, 0.50f, 0.08f, 0.94f, 0.76f, 0.20f);
                }
                case 29 -> {
                    box(vc, m, light, -0.50f, 0.20f, -0.18f, 0.28f, 0.38f, 0.28f, 0.12f, 0.92f, 0.92f);
                    box(vc, m, light, 0.22f, 0.20f, -0.18f, 0.28f, 0.38f, 0.28f, 0.12f, 0.92f, 0.92f);
                    box(vc, m, light, -0.10f, 0.48f, -0.28f, 0.20f, 0.16f, 0.08f, 0.12f, 0.92f, 0.92f);
                }
                case 30 -> {
                    box(vc, m, light, -0.48f, 0.08f, -0.22f, 0.26f, 0.30f, 0.36f, dr, dg, db);
                    box(vc, m, light, 0.22f, 0.38f, -0.22f, 0.26f, 0.30f, 0.36f, dr, dg, db);
                    box(vc, m, light, -0.12f, 0.28f, -0.28f, 0.24f, 0.22f, 0.08f, r, g, b);
                }
                case 31 -> {
                    box(vc, m, light, -0.48f, 0.16f, 0.08f, 0.26f, 0.52f, 0.12f, dr, dg, db);
                    box(vc, m, light, 0.22f, 0.16f, 0.08f, 0.26f, 0.52f, 0.12f, dr, dg, db);
                    box(vc, m, light, -0.18f, 0.28f, -0.28f, 0.36f, 0.20f, 0.08f, 0.98f, 0.72f, 0.34f);
                }
                case 32 -> {
                    box(vc, m, light, -0.48f, 0.56f, 0.04f, 0.32f, 0.12f, 0.50f, dr, dg, db);
                    box(vc, m, light, 0.16f, 0.56f, 0.04f, 0.32f, 0.12f, 0.50f, dr, dg, db);
                    box(vc, m, light, -0.12f, 0.04f, 0.14f, 0.24f, 0.18f, 0.40f, r, g, b);
                }
                case 33 -> {
                    box(vc, m, light, -0.44f, 0.12f, -0.24f, 0.88f, 0.40f, 0.38f, dr, dg, db);
                    box(vc, m, light, -0.30f, 0.18f, -0.30f, 0.60f, 0.12f, 0.08f, 0.98f, 0.9f, 0.18f);
                }
                case 34 -> {
                    box(vc, m, light, -0.48f, 0.52f, 0.08f, 0.26f, 0.12f, 0.48f, 1.0f, 0.72f, 0.88f);
                    box(vc, m, light, 0.22f, 0.52f, 0.08f, 0.26f, 0.12f, 0.48f, 1.0f, 0.72f, 0.88f);
                    box(vc, m, light, -0.10f, 0.68f, -0.18f, 0.20f, 0.20f, 0.24f, 1.0f, 0.88f, 0.96f);
                }
                case 35 -> {
                    box(vc, m, light, -0.46f, 0.18f, -0.20f, 0.20f, 0.40f, 0.28f, dr, dg, db);
                    box(vc, m, light, 0.26f, 0.18f, -0.20f, 0.20f, 0.40f, 0.28f, dr, dg, db);
                    box(vc, m, light, -0.30f, 0.62f, -0.24f, 0.60f, 0.10f, 0.08f, 0.88f, 0.76f, 0.34f);
                }
                case 36 -> {
                    box(vc, m, light, -0.46f, 0.12f, -0.24f, 0.92f, 0.58f, 0.42f, dr, dg, db);
                    box(vc, m, light, -0.18f, 0.24f, -0.30f, 0.36f, 0.22f, 0.08f, 0.96f, 0.9f, 0.54f);
                }
                case 37 -> {
                    box(vc, m, light, -0.50f, 0.50f, 0.08f, 0.36f, 0.16f, 0.44f, dr, dg, db);
                    box(vc, m, light, 0.14f, 0.50f, 0.08f, 0.36f, 0.16f, 0.44f, dr, dg, db);
                    box(vc, m, light, -0.12f, 0.02f, 0.10f, 0.24f, 0.12f, 0.44f, r, g, b);
                }
                case 38 -> {
                    box(vc, m, light, -0.48f, 0.18f, 0.12f, 0.24f, 0.54f, 0.10f, 0.72f, 1.0f, 0.34f);
                    box(vc, m, light, 0.24f, 0.18f, 0.12f, 0.24f, 0.54f, 0.10f, 0.72f, 1.0f, 0.34f);
                    box(vc, m, light, -0.14f, 0.26f, -0.28f, 0.28f, 0.26f, 0.08f, 1.0f, 0.88f, 0.30f);
                }
                case 39 -> {
                    box(vc, m, light, -0.50f, 0.32f, 0.08f, 0.28f, 0.18f, 0.48f, 0.48f, 0.42f, 0.9f);
                    box(vc, m, light, 0.22f, 0.32f, 0.08f, 0.28f, 0.18f, 0.48f, 0.48f, 0.42f, 0.9f);
                    box(vc, m, light, -0.18f, 0.18f, -0.28f, 0.36f, 0.36f, 0.08f, 0.88f, 0.84f, 1.0f);
                }
                default -> {
                }
            }
        }

        private static void submitPart(PoseStack poseStack, SubmitNodeCollector collector, int packedLight,
                ModelPart part, Geometry geometry) {
            poseStack.pushPose();
            part.translateAndRotate(poseStack);
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX),
                (pose, vc) -> geometry.emit(vc, pose.pose(), packedLight));
            poseStack.popPose();
        }

        @FunctionalInterface
        private interface Geometry {
            void emit(VertexConsumer consumer, Matrix4f matrix, int packedLight);
        }

        private static void box(VertexConsumer vc, Matrix4f m, int light, float x, float y, float z,
                float w, float h, float d, float r, float g, float b) {
            float x2 = x + w, y2 = y + h, z2 = z + d;
            quad(vc, m, light, x, y, z2, x2, y, z2, x2, y2, z2, x, y2, z2, r, g, b, 0, 0, 1);
            quad(vc, m, light, x2, y, z, x, y, z, x, y2, z, x2, y2, z, r, g, b, 0, 0, -1);
            quad(vc, m, light, x, y, z, x, y, z2, x, y2, z2, x, y2, z, r, g, b, -1, 0, 0);
            quad(vc, m, light, x2, y, z2, x2, y, z, x2, y2, z, x2, y2, z2, r, g, b, 1, 0, 0);
            quad(vc, m, light, x, y2, z2, x2, y2, z2, x2, y2, z, x, y2, z, r, g, b, 0, 1, 0);
            quad(vc, m, light, x, y, z, x2, y, z, x2, y, z2, x, y, z2, r, g, b, 0, -1, 0);
        }

        private static void quad(VertexConsumer vc, Matrix4f m, int light,
                float x1, float y1, float z1, float x2, float y2, float z2,
                float x3, float y3, float z3, float x4, float y4, float z4,
                float r, float g, float b, float nx, float ny, float nz) {
            vc.addVertex(m, x1, y1, z1).setColor(r, g, b, 1.0f).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
            vc.addVertex(m, x2, y2, z2).setColor(r, g, b, 1.0f).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
            vc.addVertex(m, x3, y3, z3).setColor(r, g, b, 1.0f).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
            vc.addVertex(m, x4, y4, z4).setColor(r, g, b, 1.0f).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        }
    }
}
