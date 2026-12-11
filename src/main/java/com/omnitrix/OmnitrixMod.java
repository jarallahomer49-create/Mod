package com.omnitrix;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OmnitrixMod implements ModInitializer {
    public static final String MOD_ID = "omnitrix";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static Item ALIEN_SWORD;
    public static Item ALIEN_SHIELD;
    public static final Map<UUID, PlayerOmniData> PLAYER_DATA = new HashMap<>();
    private static final Map<UUID, Long> NEXT_ATTACK_TICK = new HashMap<>();

    public static class PlayerOmniData {
        public int currentAlien = -1;
        public long unlockedMask = 3L;
        public int bonusHearts = 0;
        public boolean tutorialSeen = false;
        public boolean foodGuideReceived = false;
    }

    public record SyncPayload(int entityId, int currentAlien, long unlockedMask, int bonusHearts, boolean tutorialSeen) implements CustomPacketPayload {
        public static final Type<SyncPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MOD_ID, "sync"));
        public static final StreamCodec<FriendlyByteBuf, SyncPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SyncPayload::entityId,
            ByteBufCodecs.VAR_INT, SyncPayload::currentAlien,
            ByteBufCodecs.VAR_LONG, SyncPayload::unlockedMask,
            ByteBufCodecs.VAR_INT, SyncPayload::bonusHearts,
            ByteBufCodecs.BOOL, SyncPayload::tutorialSeen,
            SyncPayload::new
        );
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record ActionPayload(int actionType, int alienId) implements CustomPacketPayload {
        public static final Type<ActionPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MOD_ID, "action"));
        public static final StreamCodec<FriendlyByteBuf, ActionPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ActionPayload::actionType,
            ByteBufCodecs.VAR_INT, ActionPayload::alienId,
            ActionPayload::new
        );
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    @Override
    public void onInitialize() {
        ResourceKey<Item> swordKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "alien_sword"));
        ALIEN_SWORD = Registry.register(BuiltInRegistries.ITEM, swordKey,
            new Item(new Item.Properties().sword(ToolMaterial.NETHERITE, 6.0f, -2.4f).setId(swordKey)));

        ResourceKey<Item> shieldKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "alien_shield"));
        ALIEN_SHIELD = Registry.register(BuiltInRegistries.ITEM, shieldKey,
            new ShieldItem(new Item.Properties().durability(2500).setId(shieldKey)));

        FoodRegistry.registerAll();

        PayloadTypeRegistry.clientboundPlay().register(SyncPayload.TYPE, SyncPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ActionPayload.TYPE, ActionPayload.CODEC);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            PlayerOmniData data = loadPlayerData(player);
            PLAYER_DATA.put(player.getUUID(), data);
            if (!data.foodGuideReceived) {
                ItemStack guide = FoodRegistry.createStarterGuide();
                if (!player.getInventory().add(guide)) player.drop(guide, false, Prediction.SERVER_ONLY);
                data.foodGuideReceived = true;
                savePlayerData(player, data);
            }
            applyAlienState(player, data, false);
            for (ServerPlayer onlinePlayer : server.getPlayerList().getPlayers()) {
                if (onlinePlayer == player) continue;
                PlayerOmniData onlineData = PLAYER_DATA.get(onlinePlayer.getUUID());
                if (onlineData != null) {
                    sendSync(player, syncPayload(onlinePlayer, onlineData));
                }
            }
            syncToClients(player, data);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.getPlayer();
            PlayerOmniData data = PLAYER_DATA.remove(player.getUUID());
            if (data != null) savePlayerData(player, data);
            NEXT_ATTACK_TICK.remove(player.getUUID());
            SyncPayload removedPayload = new SyncPayload(player.getId(), -1, 0L, 0, false);
            for (ServerPlayer onlinePlayer : server.getPlayerList().getPlayers()) {
                if (onlinePlayer != player) sendSync(onlinePlayer, removedPayload);
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(ActionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                PlayerOmniData data = PLAYER_DATA.computeIfAbsent(player.getUUID(), k -> loadPlayerData(player));
                switch (payload.actionType()) {
                    case 0 -> {
                        if (payload.alienId() < 0 || payload.alienId() >= AlienData.ALIENS.length) return;
                        handleSelectOrUnlock(player, data, payload.alienId());
                    }
                    case 1 -> {
                        if (payload.alienId() != -1) return;
                        data.currentAlien = -1;
                        applyAlienState(player, data, true);
                    }
                    case 2 -> {
                        if (payload.alienId() != -1) return;
                        fireAlienElementAttack(player, data);
                        return;
                    }
                    case 3 -> {
                        if (payload.alienId() != -1) return;
                        data.tutorialSeen = true;
                    }
                    default -> {
                        return;
                    }
                }
                savePlayerData(player, data);
                syncToClients(player, data);
            });
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                FoodRegistry.tickPlayer(player);
                PlayerOmniData data = PLAYER_DATA.get(player.getUUID());
                if (data != null && data.currentAlien >= 0) {
                    tickPassives(player, AlienData.ALIENS[data.currentAlien]);
                }
            }
        });
    }

    private void handleSelectOrUnlock(ServerPlayer player, PlayerOmniData data, int id) {
        AlienData.Alien alien = AlienData.ALIENS[id];
        boolean isUnlocked = ((data.unlockedMask >> id) & 1L) == 1L;

        if (!isUnlocked) {
            int count = player.getInventory().countItem(alien.questItem());
            if (count < alien.questCount()) {
                String itemName = new ItemStack(alien.questItem()).getHoverName().getString();
                player.sendSystemMessage(Component.literal("You need " + alien.questCount() + " × " + itemName + " to unlock " + alien.name() + "."));
                return;
            }
            int remaining = alien.questCount();
            for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
                ItemStack stack = player.getInventory().getItem(i);
                if (stack.is(alien.questItem())) {
                    int take = Math.min(remaining, stack.getCount());
                    stack.shrink(take);
                    remaining -= take;
                }
            }
            data.unlockedMask |= (1L << id);
            data.bonusHearts += alien.bonusHearts();

            ItemStack sword = new ItemStack(ALIEN_SWORD);
            sword.set(DataComponents.CUSTOM_NAME, Component.literal(alien.name() + " Blade"));
            sword.set(DataComponents.DYED_COLOR, new DyedItemColor(alien.color()));

            ItemStack shield = new ItemStack(ALIEN_SHIELD);
            shield.set(DataComponents.CUSTOM_NAME, Component.literal(alien.name() + " Shield"));
            shield.set(DataComponents.DYED_COLOR, new DyedItemColor(alien.color()));

            player.getInventory().placeItemBackInInventory(sword, false, Prediction.SERVER_ONLY);
            player.getInventory().placeItemBackInInventory(shield, false, Prediction.SERVER_ONLY);
            player.sendSystemMessage(Component.literal("Unlocked " + alien.name() + ". You received a sword, a shield, and +" + (alien.bonusHearts() / 2) + " maximum hearts."));
        }

        data.currentAlien = id;
        applyAlienState(player, data, true);
    }

    private void applyAlienState(ServerPlayer player, PlayerOmniData data, boolean withEffects) {
        var scaleAttr = player.getAttribute(Attributes.SCALE);
        var healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
        Identifier scaleId = Identifier.fromNamespaceAndPath(MOD_ID, "alien_scale");
        Identifier healthId = Identifier.fromNamespaceAndPath(MOD_ID, "alien_health");

        if (scaleAttr != null) scaleAttr.removeModifier(scaleId);
        if (healthAttr != null) healthAttr.removeModifier(healthId);

        if (data.bonusHearts > 0 && healthAttr != null) {
            healthAttr.addPermanentModifier(new AttributeModifier(healthId, data.bonusHearts, AttributeModifier.Operation.ADD_VALUE));
        }

        if (data.currentAlien >= 0) {
            AlienData.Alien alien = AlienData.ALIENS[data.currentAlien];
            if (scaleAttr != null) {
scaleAttr.addPermanentModifier(new AttributeModifier(scaleId, alien.scale() - 1.0, AttributeModifier.Operation.ADD_VALUE));
}
player.getAbilities().mayfly = alien.canFly();
if (!alien.canFly() && !player.isCreative() && !player.isSpectator()) {
player.getAbilities().flying = false;
}
player.onUpdateAbilities();
} else {
if (!player.isCreative() && !player.isSpectator()) {
player.getAbilities().mayfly = false;
player.getAbilities().flying = false;
player.onUpdateAbilities();
}
}
if (withEffects && player.level() instanceof ServerLevel level) {
level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 45, 0.8, 1.2, 0.8, 0.1);
level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 25, 0.6, 1.0, 0.6, 0.05);
level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 1.4f);
}
}
private void tickPassives(ServerPlayer player, AlienData.Alien alien) {
if (alien.lavaSwim()) {
player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false));
player.clearFire();
}
if (alien.waterSwim()) {
player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 40, 1, true, false));
}
if (alien.superSpeed()) {
player.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, alien.id() == 39 ? 5 : 3, true, false));
}
if (alien.megaJump()) {
player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 40, 3, true, false));
}
if (alien.nightVision()) {
player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false));
}
if (alien.lowGravity()) {
player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, true, false));
player.resetFallDistance();
}
if (alien.freezeWater() && player.level() instanceof ServerLevel level) {
BlockPos below = player.blockPosition().below();
for (int dx = -2; dx <= 2; dx++) {
for (int dz = -2; dz <= 2; dz++) {
BlockPos pos = below.offset(dx, 0, dz);
if (level.getBlockState(pos).is(Blocks.WATER)) {
level.setBlockAndUpdate(pos, Blocks.FROSTED_ICE.defaultBlockState());
}
}
}
}
if (alien.id() == 39) {
player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 3, true, false));
player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 40, 4, true, false));
}
}
private void fireAlienElementAttack(ServerPlayer player, PlayerOmniData data) {
if (data.currentAlien < 0 || !(player.level() instanceof ServerLevel level)) return;
long gameTime = level.getGameTime();
long nextAttack = NEXT_ATTACK_TICK.getOrDefault(player.getUUID(), 0L);
if (gameTime < nextAttack) return;
NEXT_ATTACK_TICK.put(player.getUUID(), gameTime + 10);
AlienData.Alien alien = AlienData.ALIENS[data.currentAlien];
Vec3 look = player.getLookAngle();
Vec3 eye = player.getEyePosition().add(look.scale(1.5));
float powerScale = 1.0f + (alien.id() / 10.0f);
switch (alien.element()) {
case "FIRE" -> {
SmallFireball fb = new SmallFireball(level, player, look.scale(1.5));
fb.setPos(eye.x, eye.y, eye.z);
level.addFreshEntity(fb);
level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0f, 1.0f);
}
case "ICE", "WATER" -> {
Snowball proj = new Snowball(level, player, new ItemStack(Items.SNOWBALL));
proj.setPos(eye.x, eye.y, eye.z);
proj.shoot(look.x, look.y, look.z, 2.2f, 0.5f);
level.addFreshEntity(proj);
level.sendParticles(ParticleTypes.SNOWFLAKE, eye.x, eye.y, eye.z, 25, 0.4, 0.4, 0.4, 0.1);
damageInLine(level, player, look, 14.0, 6.0f * powerScale, true);
}
case "LIGHTNING" -> {
Vec3 target = eye.add(look.scale(10.0));
var boltType = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("lightning_bolt"));
var bolt = boltType != null ? boltType.create(level, EntitySpawnReason.TRIGGERED) : null;
if (bolt != null) {
bolt.setPos(target.x, target.y, target.z);
level.addFreshEntity(bolt);
}
}
case "GRAVITY" -> {
AABB box = player.getBoundingBox().inflate(10.0);
for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player)) {
if (target instanceof ServerPlayer targetPlayer && !player.canHarmPlayer(targetPlayer)) continue;
target.setDeltaMovement(0, 1.2, 0);
target.hurtServer(level, player.damageSources().magic(), 5.0f * powerScale);
}
level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.5, player.getZ(), 40, 2.0, 1.0, 2.0, 0.2);
}
case "COSMIC" -> {
level.explode(player, eye.x + look.x * 6, eye.y + look.y * 6, eye.z + look.z * 6, 4.0f, Level.ExplosionInteraction.NONE);
damageInLine(level, player, look, 20.0, 25.0f, false);
}
default -> {
level.sendParticles(ParticleTypes.END_ROD, eye.x, eye.y, eye.z, 30, 0.3, 0.3, 0.3, 0.15);
damageInLine(level, player, look, 16.0, 7.0f * powerScale, false);
level.playSound(null, player.blockPosition(), SoundEvents.GUARDIAN_ATTACK, SoundSource.PLAYERS, 1.0f, 1.3f);
}
}
}
private void damageInLine(ServerLevel level, ServerPlayer player, Vec3 look, double range, float damage, boolean freeze) {
Vec3 start = player.getEyePosition();
Set<LivingEntity> hitEntities = Collections.newSetFromMap(new IdentityHashMap<>());
for (double d = 1.0; d <= range; d += 1.0) {
Vec3 p = start.add(look.scale(d));
level.sendParticles(freeze ? ParticleTypes.SNOWFLAKE : ParticleTypes.CRIT, p.x, p.y, p.z, 3, 0.1, 0.1, 0.1, 0.01);
for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p.x - 1.2, p.y - 1.2, p.z - 1.2, p.x + 1.2, p.y + 1.2, p.z + 1.2), ent -> ent != player)) {
if (!hitEntities.add(e) || e instanceof ServerPlayer targetPlayer && !player.canHarmPlayer(targetPlayer)) continue;
e.hurtServer(level, player.damageSources().playerAttack(player), damage);
if (freeze) e.setTicksFrozen(200);
}
}
}
private static SyncPayload syncPayload(ServerPlayer player, PlayerOmniData data) {
return new SyncPayload(player.getId(), data.currentAlien, data.unlockedMask, data.bonusHearts, data.tutorialSeen);
}
private static void syncToClients(ServerPlayer player, PlayerOmniData data) {
SyncPayload payload = syncPayload(player, data);
for (ServerPlayer recipient : player.level().getServer().getPlayerList().getPlayers()) {
sendSync(recipient, payload);
}
}
private static void sendSync(ServerPlayer recipient, SyncPayload payload) {
if (ServerPlayNetworking.canSend(recipient, SyncPayload.TYPE)) {
ServerPlayNetworking.send(recipient, payload);
}
}
private Path getSavePath(ServerPlayer player) {
Path dir = player.level().getServer().getWorldPath(LevelResource.ROOT).resolve("omnitrix_saves");
return dir.resolve(player.getUUID() + ".dat");
}
private void savePlayerData(ServerPlayer player, PlayerOmniData data) {
try {
Path path = getSavePath(player);
Files.createDirectories(path.getParent());
Path temporaryPath = Files.createTempFile(path.getParent(), path.getFileName().toString(), ".tmp");
CompoundTag tag = new CompoundTag();
tag.putInt("currentAlien", data.currentAlien);
tag.putLong("unlockedMask", data.unlockedMask);
tag.putInt("bonusHearts", data.bonusHearts);
tag.putBoolean("tutorialSeen", data.tutorialSeen);
tag.putBoolean("foodGuideReceived", data.foodGuideReceived);
try {
    NbtIo.writeCompressed(tag, temporaryPath);
    try {
        Files.move(temporaryPath, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } catch (AtomicMoveNotSupportedException exception) {
        Files.move(temporaryPath, path, StandardCopyOption.REPLACE_EXISTING);
    }
} finally {
    Files.deleteIfExists(temporaryPath);
}
} catch (Exception exception) {
LOGGER.error("Could not save Omnitrix data for player {}", player.getUUID(), exception);
}
}
private PlayerOmniData loadPlayerData(ServerPlayer player) {
PlayerOmniData data = new PlayerOmniData();
Path file = getSavePath(player);
if (Files.exists(file)) {
try {
CompoundTag tag = NbtIo.readCompressed(file, net.minecraft.nbt.NbtAccounter.unlimitedHeap());
data.currentAlien = tag.getIntOr("currentAlien", -1);
data.unlockedMask = tag.getLongOr("unlockedMask", 3L);
data.bonusHearts = tag.getIntOr("bonusHearts", 0);
data.tutorialSeen = tag.getBooleanOr("tutorialSeen", false);
data.foodGuideReceived = tag.getBooleanOr("foodGuideReceived", false);
} catch (Exception exception) {
LOGGER.error("Could not load Omnitrix data for player {}", player.getUUID(), exception);
}
}
long validAlienMask = (1L << AlienData.ALIENS.length) - 1L;
data.unlockedMask &= validAlienMask;
data.bonusHearts = Math.max(0, Math.min(data.bonusHearts, 512));
if (data.currentAlien < 0 || data.currentAlien >= AlienData.ALIENS.length
        || ((data.unlockedMask >>> data.currentAlien) & 1L) == 0) {
    data.currentAlien = -1;
}
return data;
}
}
