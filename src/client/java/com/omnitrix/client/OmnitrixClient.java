package com.omnitrix.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.omnitrix.AlienData;
import com.omnitrix.OmnitrixMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.phys.Vec3;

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

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.level == null) return;

            if (mc.screen == null) {
                Window window = mc.getWindow();
                boolean gDown = InputConstants.isKeyDown(window, InputConstants.KEY_G);
                boolean mDown = InputConstants.isKeyDown(window, InputConstants.KEY_M);
                boolean rDown = InputConstants.isKeyDown(window, InputConstants.KEY_R);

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
            }

            // Low-Gravity Space Air-Jumping for Gravattack & Alien X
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

            // 3D Wrist Omnitrix Core Ring on Left Wrist
            if (mc.player.tickCount % 3 == 0) {
                double yawRad = Math.toRadians(mc.player.getYRot() + 90.0);
                double wristX = mc.player.getX() + Math.cos(yawRad) * 0.38;
                double wristZ = mc.player.getZ() + Math.sin(yawRad) * 0.38;
                double wristY = mc.player.getY() + (mc.player.getBbHeight() * 0.52);
                mc.level.addParticle(new DustParticleOptions(0x00FF44, 0.85f), wristX, wristY, wristZ, 0, 0, 0);
                mc.level.addParticle(new DustParticleOptions(0x111111, 0.95f), wristX, wristY - 0.04, wristZ, 0, 0, 0);
            }

            // 3D Elemental Exoskeleton & Chest Badge Aura on Giant Transformed Alien
            if (clientCurrentAlien >= 0 && mc.player.tickCount % 2 == 0) {
                AlienData.Alien alien = AlienData.ALIENS[clientCurrentAlien];
                double r = alien.scale() * 0.42;
                double h = alien.scale() * 1.8;
                double frontRad = Math.toRadians(mc.player.getYRot() + 90.0);
                double chestX = mc.player.getX() + Math.cos(frontRad) * (r * 0.85);
                double chestZ = mc.player.getZ() + Math.sin(frontRad) * (r * 0.85);
                mc.level.addParticle(new DustParticleOptions(0x00FF44, 1.3f), chestX, mc.player.getY() + h * 0.65, chestZ, 0, 0, 0);

                for (int i = 0; i < 4; i++) {
                    double ox = (mc.player.getRandom().nextDouble() - 0.5) * r * 2;
                    double oy = mc.player.getRandom().nextDouble() * h;
                    double oz = (mc.player.getRandom().nextDouble() - 0.5) * r * 2;
                    mc.level.addParticle(new DustParticleOptions(alien.color(), 1.8f),
                        mc.player.getX() + ox, mc.player.getY() + oy, mc.player.getZ() + oz, 0, 0.02, 0);
                }
            }
        });
    }
}
