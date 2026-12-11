package com.omnitrix;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.LinkedHashMap;
import java.util.Map;

public final class FoodRegistry {
    private static final Map<String, Item> FOODS = new LinkedHashMap<>();

    private FoodRegistry() {}

    public static void registerAll() {
        register("spoiled_meal", new FreshFoodItem.Spoiled(properties("spoiled_meal")));

        registerFood("burger", 8, 0.7f, false, true);
        registerFood("shawarma", 8, 0.75f, false, true);
        registerFood("pizza", 7, 0.6f, false, true);
        registerFood("fried_chicken", 7, 0.55f, false, true);
        registerFood("fries", 5, 0.35f, false, true);
        registerFood("hotdog", 6, 0.45f, false, true);
        registerFood("salad", 7, 0.8f, true, true);
        registerFood("fruit_bowl", 8, 0.9f, true, true);
        registerFood("dates", 5, 0.8f, true, false);
        registerFood("kabsa", 10, 1.0f, true, true);
        registerFood("mandi", 10, 1.0f, true, true);
        registerFood("madfoon", 10, 0.95f, true, true);
        registerFood("saleeg", 9, 0.9f, true, true);
        registerFood("jareesh", 8, 0.85f, true, true);
        registerFood("fahsa", 9, 0.9f, true, true);
        registerFood("mugalgal", 8, 0.7f, true, true);
        registerFood("areeka", 8, 0.8f, false, true);
        registerFood("aseeda", 7, 0.85f, true, true);
        registerFood("bint_alsahn", 9, 0.7f, false, true);

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
            .register(entries -> FOODS.values().forEach(entries::accept));
    }

    public static void tickPlayer(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level) || level.getGameTime() % 20 != 0) return;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            var stack = player.getInventory().getItem(slot);
            if (stack.getItem() instanceof FreshFoodItem food && food.hasSpoiled(stack, level.getGameTime())) {
                player.getInventory().setItem(
                    slot, new net.minecraft.world.item.ItemStack(food.spoiledFood(), stack.getCount()));
            }
        }
    }

    private static void registerFood(
            String id, int nutrition, float saturation, boolean healthy, boolean perishable) {
        Item spoiled = perishable ? FOODS.get("spoiled_meal") : null;
        register(id, new FreshFoodItem(
            properties(id),
            nutrition,
            saturation,
            healthy,
            spoiled));
    }

    private static Item.Properties properties(String id) {
        ResourceKey<Item> key = ResourceKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath(OmnitrixMod.MOD_ID, id));
        return new Item.Properties().setId(key);
    }

    private static void register(String id, Item item) {
        ResourceKey<Item> key = ResourceKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath(OmnitrixMod.MOD_ID, id));
        FOODS.put(id, Registry.register(BuiltInRegistries.ITEM, key, item));
    }
}
