package com.omnitrix.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.omnitrix.AlienData;
import com.omnitrix.OmnitrixMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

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
        KeyMapping.Category omniCategory = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(OmnitrixMod.MOD_ID, "controls"));

        keyOpenGui = KeyBindingHelper.registerKeyMapping(new KeyMapping(
            "key.omnitrix.open", InputConstants.KEY_G, omniCategory
        ));
        keyRevert = KeyBindingHelper.registerKeyMapping(new KeyMapping(
            "key.omnitrix.revert", InputConstants.KEY_M, omniCategory
        ));
        keyAttack = KeyBindingHelper.registerKeyMapping(new KeyMapping(
            "key.omnitrix.attack", InputConstants.KEY_R, omniCategory
        ));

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

            while (keyOpenGui.consumeClick()) {
                mc.setScreenAndShow(new OmnitrixScreen(!clientTutorialSeen));
            }
            while (keyRevert.consumeClick()) {
                ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(1, -1));
            }
            while (keyAttack.consumeClick()) {
                ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(2, -1));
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
                // Omnitrix Green Chest Core Badge
                double frontRad = Math.toRadians(mc.player.getYRot() + 90.0);
                double chestX = mc.player.getX() + Math.cos(frontRad) * (r * 0.85);
                double chestZ = mc.player.getZ() + Math.sin(frontRad) * (r * 0.85);
                mc.level.addParticle(new DustParticleOptions(0x00FF44, 1.3f), chestX, mc.player.getY() + h * 0.65, chestZ, 0, 0, 0);

                // Alien Colored 3D Body Shell Particles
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
