package com.omnitrix.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.omnitrix.AlienData;
import com.omnitrix.OmnitrixMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public class OmnitrixClient implements ClientModInitializer {
    public static int clientCurrentAlien = -1;
    public static long clientUnlockedMask = 3L;
    public static int clientBonusHearts = 0;
    public static boolean clientTutorialSeen = false;

    private static KeyMapping keyOpenGui;
    private static KeyMapping keyRevert;
    private static KeyMapping keyAttack;
    private static boolean jumpWasPressed = false;
    private static int airJumpsRemaining = 6;

    @Override
    public void onInitializeClient() {
        // Register Keybinds: G (Open), M (Revert), R (Alien Element Attack)
        keyOpenGui = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.omnitrix.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.omnitrix"
        ));
        keyRevert = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.omnitrix.revert", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, "category.omnitrix"
        ));
        keyAttack = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.omnitrix.attack", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.omnitrix"
        ));

        // Receive Auto-Save Sync from Server
        ClientPlayNetworking.registerGlobalReceiver(OmnitrixMod.SyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                clientCurrentAlien = payload.currentAlien();
                clientUnlockedMask = payload.unlockedMask();
                clientBonusHearts = payload.bonusHearts();
                clientTutorialSeen = payload.tutorialSeen();
            });
        });

        // Register 3D Wrist Omnitrix & 3D Alien Armor/Aura Layer on Player Model
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityType == EntityType.PLAYER && entityRenderer instanceof PlayerRenderer playerRenderer) {
                registrationHelper.register(new Omnitrix3DLayer(playerRenderer));
            }
        });

        // Render 3D Wrist Omnitrix in First-Person View
        WorldRenderEvents.LAST.register(context -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.options.getCameraType().isFirstPerson()) {
                // Spawn subtle green Omnitrix wrist glow in first-person
                if (mc.player.tickCount % 10 == 0) {
                    Vec3 look = mc.player.getLookAngle();
                    Vec3 left = new Vec3(look.z, 0, -look.x).normalize().scale(0.35);
                    Vec3 wristPos = mc.player.getEyePosition().add(look.scale(0.45)).add(left).add(0, -0.28, 0);
                    mc.level.addParticle(new DustParticleOptions(0x00FF44, 0.65f), wristPos.x, wristPos.y, wristPos.z, 0, 0, 0);
                }
            }
        });

        // Client Tick: Handle Keys & Low-Gravity Multi-Air-Jump (Gravattack / Alien X)
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;

            while (keyOpenGui.consumeClick()) {
                mc.setScreen(new OmnitrixScreen(!clientTutorialSeen));
            }
            while (keyRevert.consumeClick()) {
                ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(1, -1));
            }
            while (keyAttack.consumeClick()) {
                ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(2, -1));
            }

            // Low-Gravity Space Air-Jumping for Gravattack (31) & Alien X (39)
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

            // Spawn 3D Elemental Body Aura Particles around Transformed Giant Alien
            if (clientCurrentAlien >= 0 && mc.player.tickCount % 3 == 0) {
                AlienData.Alien alien = AlienData.ALIENS[clientCurrentAlien];
                double r = alien.scale() * 0.45;
                double ox = (mc.player.getRandom().nextDouble() - 0.5) * r * 2;
                double oy = mc.player.getRandom().nextDouble() * (alien.scale() * 1.8);
                double oz = (mc.player.getRandom().nextDouble() - 0.5) * r * 2;
                mc.level.addParticle(new DustParticleOptions(alien.color(), 1.6f),
                    mc.player.getX() + ox, mc.player.getY() + oy, mc.player.getZ() + oz, 0, 0.03, 0);
            }
        });
    }

    // 3D Geometry Renderer for Wrist Omnitrix & Alien 3D Exoskeleton Layer
    public static class Omnitrix3DLayer extends RenderLayer<PlayerRenderState, PlayerModel> {
        private static final ResourceLocation WHITE_TEX = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

        public Omnitrix3DLayer(LivingEntityRenderer<PlayerRenderState, PlayerModel> renderer) {
            super(renderer);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, PlayerRenderState state, float limbSwing, float limbSwingAmount) {
            VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(WHITE_TEX));

            // 1. Render 3D Omnitrix Watch on Left Arm Wrist
            poseStack.pushPose();
            this.getParentModel().leftArm.translateAndRotate(poseStack);
            // Black Watch Band
            drawBox(poseStack, vc, packedLight, -0.08f, 0.42f, -0.14f, 0.28f, 0.12f, 0.28f, 0.08f, 0.08f, 0.08f, 1.0f);
            // Glowing Green Omnitrix Core Dial
            drawBox(poseStack, vc, packedLight, 0.14f, 0.43f, -0.07f, 0.07f, 0.10f, 0.14f, 0.0f, 1.0f, 0.25f, 1.0f);
            poseStack.popPose();

            // 2. Render 3D Alien Colored Armor / Exoskeleton Shell when Transformed
            if (clientCurrentAlien >= 0 && clientCurrentAlien < AlienData.ALIENS.length) {
                AlienData.Alien alien = AlienData.ALIENS[clientCurrentAlien];
                float r = ((alien.color() >> 16) & 0xFF) / 255.0f;
                float g = ((alien.color() >> 8) & 0xFF) / 255.0f;
                float b = (alien.color() & 0xFF) / 255.0f;

                // 3D Alien Chest & Shoulder Armor
                poseStack.pushPose();
                this.getParentModel().body.translateAndRotate(poseStack);
                drawBox(poseStack, vc, packedLight, -0.28f, -0.02f, -0.16f, 0.56f, 0.76f, 0.32f, r, g, b, 0.55f);
                // Omnitrix Chest Badge on Alien Form
                drawBox(poseStack, vc, packedLight, -0.07f, 0.16f, -0.18f, 0.14f, 0.14f, 0.04f, 0.0f, 1.0f, 0.25f, 1.0f);
                poseStack.popPose();

                // 3D Alien Head Visor / Crest
                poseStack.pushPose();
                this.getParentModel().head.translateAndRotate(poseStack);
                drawBox(poseStack, vc, packedLight, -0.27f, -0.52f, -0.27f, 0.54f, 0.54f, 0.54f, r, g, b, 0.48f);
                poseStack.popPose();
            }
        }

        private void drawBox(PoseStack stack, VertexConsumer vc, int light, float x, float y, float z, float w, float h, float d, float r, float g, float b, float a) {
            Matrix4f m = stack.last().pose();
            float x2 = x + w, y2 = y + h, z2 = z + d;
            // Front & Back
            quad(vc, m, light, x, y, z2, x2, y, z2, x2, y2, z2, x, y2, z2, r, g, b, a);
            quad(vc, m, light, x2, y, z, x, y, z, x, y2, z, x2, y2, z, r, g, b, a);
            // Left & Right
            quad(vc, m, light, x, y, z, x, y, z2, x, y2, z2, x, y2, z, r, g, b, a);
            quad(vc, m, light, x2, y, z2, x2, y, z, x2, y2, z, x2, y2, z2, r, g, b, a);
            // Top & Bottom
            quad(vc, m, light, x, y2, z2, x2, y2, z2, x2, y2, z, x, y2, z, r, g, b, a);
            quad(vc, m, light, x, y, z, x2, y, z, x2, y, z2, x, y, z2, r, g, b, a);
        }

private void quad(VertexConsumer vc, Matrix4f m, int light, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, float r, float g, float b, float a) {
vc.addVertex(m, x1, y1, z1).setColor(r, g, b, a).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
vc.addVertex(m, x2, y2, z2).setColor(r, g, b, a).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
vc.addVertex(m, x3, y3, z3).setColor(r, g, b, a).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
vc.addVertex(m, x4, y4, z4).setColor(r, g, b, a).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
}
}
}
