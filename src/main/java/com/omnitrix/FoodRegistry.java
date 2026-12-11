package com.omnitrix;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class FoodRegistry {
    private record Food(String id, int nutrition, float saturation, boolean healthy,
                        boolean perishable, String icon, List<String> ingredients) {}
    private record Crop(String id, String icon) {}

    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();
    private static final Map<String, Item> SEEDS = new LinkedHashMap<>();
    private static final List<Food> FOODS = List.of(
        f("burger", 8, 0.7f, false, true, "cooked_beef", "minecraft:bread", "minecraft:beef", "omnitrix:tomato"),
        f("shawarma", 8, 0.75f, false, true, "cooked_mutton", "minecraft:mutton", "minecraft:bread", "omnitrix:lettuce"),
        f("pizza", 7, 0.6f, false, true, "pumpkin_pie", "minecraft:bread", "omnitrix:tomato", "minecraft:milk_bucket"),
        f("fried_chicken", 7, 0.55f, false, true, "cooked_chicken", "minecraft:chicken", "minecraft:bread", "minecraft:wheat"),
        f("fries", 5, 0.35f, false, true, "baked_potato", "minecraft:potato", "minecraft:potato", "minecraft:wheat"),
        f("hotdog", 6, 0.45f, false, true, "cooked_porkchop", "minecraft:bread", "minecraft:porkchop"),
        f("salad", 7, 0.8f, true, true, "beetroot_soup", "omnitrix:lettuce", "omnitrix:tomato", "minecraft:carrot"),
        f("fruit_bowl", 8, 0.9f, true, true, "rabbit_stew", "minecraft:apple", "minecraft:melon_slice", "minecraft:sweet_berries"),
        f("dates", 5, 0.8f, true, false, "sweet_berries", "minecraft:sweet_berries", "minecraft:honey_bottle"),
        f("kabsa", 10, 1.0f, true, true, "cooked_rabbit", "minecraft:rabbit", "minecraft:carrot", "omnitrix:rice", "minecraft:bowl"),
        f("mandi", 10, 1.0f, true, true, "cooked_mutton", "minecraft:mutton", "minecraft:carrot", "omnitrix:rice", "minecraft:bowl"),
        f("madfoon", 10, 0.95f, true, true, "cooked_beef", "minecraft:beef", "minecraft:potato", "omnitrix:rice", "minecraft:bowl"),
        f("saleeg", 9, 0.9f, true, true, "mushroom_stew", "minecraft:milk_bucket", "minecraft:wheat", "minecraft:bowl"),
        f("jareesh", 8, 0.85f, true, true, "bread", "minecraft:wheat", "minecraft:milk_bucket", "minecraft:bowl"),
        f("fahsa", 9, 0.9f, true, true, "rabbit_stew", "minecraft:beef", "minecraft:carrot", "omnitrix:sweet_pepper", "minecraft:bowl"),
        f("mugalgal", 8, 0.7f, true, true, "cooked_beef", "minecraft:beef", "minecraft:porkchop", "omnitrix:onion"),
        f("areeka", 8, 0.8f, false, true, "honey_bottle", "minecraft:bread", "minecraft:honey_bottle", "minecraft:sweet_berries"),
        f("aseeda", 7, 0.85f, true, true, "bread", "minecraft:wheat", "minecraft:honey_bottle", "minecraft:bowl"),
        f("bint_alsahn", 9, 0.7f, false, true, "cake", "minecraft:bread", "minecraft:honey_bottle", "minecraft:egg"),

        f("tacos", 8, 0.65f, false, true, "cooked_beef", "minecraft:wheat", "minecraft:beef", "omnitrix:sweet_pepper"),
        f("burrito", 9, 0.75f, false, true, "cooked_beef", "minecraft:bread", "minecraft:beef", "omnitrix:rice"),
        f("nachos", 6, 0.4f, false, true, "baked_potato", "minecraft:potato", "minecraft:milk_bucket", "omnitrix:sweet_pepper"),
        f("sandwich", 7, 0.6f, false, true, "bread", "minecraft:bread", "minecraft:beef", "omnitrix:lettuce"),
        f("grilled_cheese", 7, 0.55f, false, true, "bread", "minecraft:bread", "minecraft:milk_bucket"),
        f("pancakes", 8, 0.8f, false, true, "pumpkin_pie", "minecraft:wheat", "minecraft:egg", "minecraft:milk_bucket"),
        f("waffles", 8, 0.75f, false, true, "cookie", "minecraft:wheat", "minecraft:egg", "minecraft:honey_bottle"),
        f("omelette", 7, 0.7f, true, true, "cooked_chicken", "minecraft:egg", "omnitrix:onion", "minecraft:milk_bucket"),
        f("toast", 4, 0.4f, false, true, "bread", "minecraft:bread", "minecraft:honey_bottle"),
        f("oatmeal", 7, 0.9f, true, true, "mushroom_stew", "minecraft:wheat", "minecraft:milk_bucket", "minecraft:sweet_berries"),
        f("vegetable_soup", 7, 0.85f, true, true, "beetroot_soup", "minecraft:bowl", "minecraft:carrot", "omnitrix:lettuce"),
        f("beef_stew", 9, 0.8f, true, true, "rabbit_stew", "minecraft:beef", "minecraft:carrot", "minecraft:potato", "minecraft:bowl"),
        f("curry", 8, 0.7f, false, true, "rabbit_stew", "minecraft:beef", "omnitrix:sweet_pepper", "omnitrix:rice"),
        f("ramen", 8, 0.75f, true, true, "rabbit_stew", "minecraft:bowl", "minecraft:wheat", "minecraft:chicken", "minecraft:egg"),
        f("sushi", 7, 0.8f, true, true, "cooked_cod", "omnitrix:rice", "minecraft:kelp", "minecraft:salmon"),
        f("dumplings", 8, 0.7f, true, true, "bread", "minecraft:wheat", "minecraft:porkchop", "omnitrix:onion"),
        f("noodles", 7, 0.65f, true, true, "bread", "minecraft:wheat", "minecraft:egg", "minecraft:carrot"),
        f("fried_rice", 8, 0.8f, true, true, "cooked_rabbit", "omnitrix:rice", "minecraft:egg", "minecraft:carrot"),
        f("fish_and_chips", 9, 0.65f, false, true, "cooked_cod", "minecraft:cod", "minecraft:potato", "minecraft:wheat"),
        f("grilled_salmon", 9, 0.9f, true, true, "cooked_salmon", "minecraft:salmon", "minecraft:carrot"),
        f("seafood_chowder", 8, 0.85f, true, true, "mushroom_stew", "minecraft:cod", "minecraft:milk_bucket", "minecraft:bowl"),
        f("apple_pie", 8, 0.75f, false, true, "apple", "minecraft:apple", "minecraft:wheat", "minecraft:egg"),
        f("chocolate_cake", 10, 0.7f, false, true, "cake", "minecraft:wheat", "minecraft:cocoa_beans", "minecraft:egg", "minecraft:milk_bucket"),
        f("donut", 6, 0.5f, false, true, "cookie", "minecraft:wheat", "minecraft:honey_bottle", "minecraft:egg"),
        f("cookies", 5, 0.45f, false, true, "cookie", "minecraft:wheat", "minecraft:cocoa_beans", "minecraft:honey_bottle"),
        f("ice_cream", 7, 0.7f, false, true, "snowball", "minecraft:milk_bucket", "minecraft:snowball", "minecraft:sweet_berries"),
        f("chocolate_bar", 5, 0.4f, false, false, "cookie", "minecraft:cocoa_beans", "minecraft:honey_bottle"),
        f("fruit_smoothie", 8, 0.95f, true, true, "honey_bottle", "minecraft:apple", "minecraft:sweet_berries", "minecraft:milk_bucket"),
        f("orange_juice", 6, 0.85f, true, true, "honey_bottle", "minecraft:golden_carrot", "minecraft:bowl"),
        f("apple_juice", 6, 0.8f, true, true, "honey_bottle", "minecraft:apple", "minecraft:bowl"),
        f("lemonade", 6, 0.8f, true, true, "honey_bottle", "minecraft:sweet_berries", "minecraft:sugar", "minecraft:bowl"),
        f("milkshake", 8, 0.8f, false, true, "honey_bottle", "minecraft:milk_bucket", "minecraft:sweet_berries", "minecraft:sugar"),
        f("coffee", 4, 0.35f, false, true, "honey_bottle", "minecraft:cocoa_beans", "minecraft:milk_bucket", "minecraft:bowl"),
        f("tea", 4, 0.5f, true, true, "honey_bottle", "minecraft:kelp", "minecraft:honey_bottle", "minecraft:bowl"),
        f("mint_tea", 4, 0.6f, true, true, "honey_bottle", "minecraft:kelp", "minecraft:sweet_berries", "minecraft:bowl"),
        f("tomato_juice", 5, 0.75f, true, true, "honey_bottle", "omnitrix:tomato", "minecraft:bowl"),
        f("gazpacho", 7, 0.9f, true, true, "beetroot_soup", "omnitrix:tomato", "omnitrix:sweet_pepper", "minecraft:bowl"),
        f("grilled_vegetables", 7, 0.9f, true, true, "baked_potato", "minecraft:carrot", "minecraft:potato", "omnitrix:sweet_pepper"),
        f("stuffed_pepper", 9, 0.9f, true, true, "cooked_beef", "omnitrix:sweet_pepper", "omnitrix:rice", "minecraft:beef"),
        f("corn_cob", 6, 0.65f, true, true, "baked_potato", "omnitrix:corn", "minecraft:stick"),
        f("baked_beans", 7, 0.7f, true, true, "beetroot_soup", "minecraft:beetroot", "minecraft:bowl", "omnitrix:onion"),
        f("hummus", 7, 0.85f, true, true, "beetroot_soup", "minecraft:beetroot", "minecraft:wheat", "minecraft:bowl"),
        f("falafel", 8, 0.8f, true, true, "cooked_beef", "minecraft:beetroot", "minecraft:wheat", "omnitrix:onion"),
        f("pita_wrap", 7, 0.75f, true, true, "bread", "minecraft:wheat", "omnitrix:lettuce", "omnitrix:tomato"),
        f("kebab", 9, 0.8f, true, true, "cooked_mutton", "minecraft:mutton", "omnitrix:onion", "omnitrix:sweet_pepper"),
        f("kofta", 9, 0.75f, true, true, "cooked_beef", "minecraft:beef", "minecraft:wheat", "omnitrix:onion"),
        f("tabbouleh", 7, 0.9f, true, true, "beetroot_soup", "omnitrix:lettuce", "omnitrix:tomato", "omnitrix:rice"),
        f("fattoush", 7, 0.85f, true, true, "beetroot_soup", "omnitrix:lettuce", "omnitrix:tomato", "minecraft:bread"),
        f("lentil_soup", 8, 0.9f, true, true, "mushroom_stew", "minecraft:wheat", "minecraft:bowl", "minecraft:carrot"),
        f("hummus_plate", 8, 0.9f, true, true, "beetroot_soup", "minecraft:beetroot", "minecraft:bread", "minecraft:bowl"),
        f("kebab_wrap", 9, 0.8f, true, true, "cooked_mutton", "minecraft:bread", "minecraft:mutton", "omnitrix:lettuce"),
        f("foul_medames", 8, 0.9f, true, true, "beetroot_soup", "minecraft:beetroot", "minecraft:bowl", "omnitrix:onion"),
        f("shakshuka", 8, 0.9f, true, true, "beetroot_soup", "minecraft:egg", "omnitrix:tomato", "omnitrix:sweet_pepper"),
        f("musakhan", 9, 0.8f, true, true, "cooked_chicken", "minecraft:chicken", "omnitrix:onion", "minecraft:bread"),
        f("manakeesh", 8, 0.8f, true, true, "bread", "minecraft:wheat", "omnitrix:tomato", "minecraft:milk_bucket"),
        f("kunafa", 9, 0.75f, false, true, "cake", "minecraft:wheat", "minecraft:honey_bottle", "minecraft:milk_bucket"),
        f("maamoul", 7, 0.65f, false, true, "cookie", "minecraft:wheat", "minecraft:honey_bottle", "minecraft:sweet_berries"),
        f("luqaimat", 7, 0.6f, false, true, "honey_bottle", "minecraft:wheat", "minecraft:honey_bottle"),
        f("qatayef", 8, 0.7f, false, true, "cookie", "minecraft:wheat", "minecraft:milk_bucket", "minecraft:honey_bottle"),
        f("harissa", 9, 0.85f, true, true, "mushroom_stew", "minecraft:wheat", "minecraft:chicken", "minecraft:bowl"),
        f("chicken_mandi", 10, 1.0f, true, true, "cooked_chicken", "minecraft:chicken", "minecraft:carrot", "omnitrix:rice", "minecraft:bowl"),
        f("chicken_kabsa", 10, 1.0f, true, true, "cooked_chicken", "minecraft:chicken", "omnitrix:sweet_pepper", "omnitrix:rice", "minecraft:bowl"),
        f("harees", 9, 0.95f, true, true, "mushroom_stew", "minecraft:wheat", "minecraft:chicken", "minecraft:bowl"),
        f("thareed", 9, 0.8f, true, true, "rabbit_stew", "minecraft:bread", "minecraft:beef", "minecraft:carrot"),
        f("margoog", 9, 0.85f, true, true, "rabbit_stew", "minecraft:wheat", "minecraft:beef", "minecraft:carrot"),
        f("haneeth", 10, 0.95f, true, true, "cooked_mutton", "minecraft:mutton", "minecraft:carrot", "omnitrix:sweet_pepper"),
        f("saltah", 9, 0.9f, true, true, "mushroom_stew", "minecraft:beef", "omnitrix:sweet_pepper", "minecraft:bowl"),
        f("malawah", 8, 0.75f, false, true, "bread", "minecraft:wheat", "minecraft:honey_bottle", "minecraft:egg"),
        f("qishr", 5, 0.65f, true, true, "honey_bottle", "minecraft:cocoa_beans", "minecraft:honey_bottle", "minecraft:bowl"),
        f("arsiya", 9, 0.95f, true, true, "mushroom_stew", "minecraft:chicken", "omnitrix:rice", "minecraft:bowl"),

        f("tomato", 3, 0.4f, true, true, "beetroot", new String[0]),
        f("lettuce", 2, 0.3f, true, true, "carrot", new String[0]),
        f("rice", 2, 0.25f, true, true, "wheat", new String[0]),
        f("sweet_pepper", 3, 0.4f, true, true, "beetroot", new String[0]),
        f("corn", 3, 0.45f, true, true, "wheat", new String[0]),
        f("onion", 2, 0.3f, true, true, "beetroot", new String[0])
    );

    private static final List<Crop> CROPS = List.of(
        new Crop("tomato", "wheat_stage"),
        new Crop("lettuce", "carrots_stage"),
        new Crop("rice", "wheat_stage"),
        new Crop("sweet_pepper", "beetroots_stage"),
        new Crop("corn", "wheat_stage"),
        new Crop("onion", "beetroots_stage")
    );

    private FoodRegistry() {}

    public static void registerAll() {
        ResourceKey<Item> spoiledKey = itemKey("spoiled_meal");
        ITEMS.put("spoiled_meal", Registry.register(BuiltInRegistries.ITEM, spoiledKey,
            new FreshFoodItem.Spoiled(new Item.Properties().setId(spoiledKey))));
        for (Food food : FOODS) {
            ResourceKey<Item> key = itemKey(food.id());
            Item item = Registry.register(BuiltInRegistries.ITEM, key, new FreshFoodItem(
                new Item.Properties().setId(key),
                food.nutrition(),
                food.saturation(),
                food.healthy(),
                food.perishable() ? ITEMS.get("spoiled_meal") : null));
            ITEMS.put(food.id(), item);
        }

        registerCrops();
        registerChestLoot();
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
            .register(entries -> ITEMS.values().forEach(entries::accept));
    }

    public static void tickPlayer(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level) || level.getGameTime() % 20 != 0) return;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.getItem() instanceof FreshFoodItem food && food.hasSpoiled(stack, level.getGameTime())) {
                ItemStack spoiled = new ItemStack(food.spoiledFood(), stack.getCount());
                DyedItemColor color = stack.get(DataComponents.DYED_COLOR);
                if (color != null) spoiled.set(DataComponents.DYED_COLOR, color);
                Component name = stack.get(DataComponents.CUSTOM_NAME);
                if (name != null) spoiled.set(DataComponents.CUSTOM_NAME, name);
                player.getInventory().setItem(slot, spoiled);
            }
        }
    }

    public static ItemStack createStarterGuide() {
        List<Filterable<Component>> pages = new ArrayList<>();
        pages.add(Filterable.passThrough(Component.literal(
            "FOOD FIELD GUIDE\n\nPlant seeds on farmland, wait for crops to mature, and harvest ingredients. " +
            "Combine each recipe's ingredients in any order in a crafting grid. Prepared dishes are ready to eat; " +
            "no furnace step is needed.\n\nDye a finished food with red, green, yellow, or blue dye to change its color.")));

        StringBuilder page = new StringBuilder("RECIPES\n\n");
        int entries = 0;
        for (Food food : FOODS) {
            if (food.ingredients().isEmpty()) continue;
            if (entries == 5) {
                pages.add(Filterable.passThrough(Component.literal(page.toString())));
                page = new StringBuilder("RECIPES (continued)\n\n");
                entries = 0;
            }
            page.append(title(food.id())).append(": ");
            page.append(food.ingredients().stream().map(FoodRegistry::titleIngredient)
                .reduce((left, right) -> left + " + " + right).orElse("Harvest from a ripe crop"));
            page.append('\n');
            entries++;
        }
        if (entries > 0) pages.add(Filterable.passThrough(Component.literal(page.toString())));
        pages.add(Filterable.passThrough(Component.literal(
            "GROWING CROPS\n\nUse tomato, lettuce, rice, pepper, corn, and onion seeds on farmland. " +
            "Harvest mature crops for produce and more seeds. Village and shipwreck chests can contain meals, " +
            "ingredients, and crop seeds.\n\nPerishable food spoils after two in-game days in your inventory. " +
            "Spoiled meals cause hunger and nausea.")));

        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
            Filterable.passThrough("Food Field Guide"), "Creature Shift", 0, pages, true));
        book.set(DataComponents.CUSTOM_NAME, Component.literal("Food Field Guide"));
        return book;
    }

    private static void registerCrops() {
        for (Crop crop : CROPS) {
            String blockId = crop.id() + "_crop";
            ResourceKey<Block> blockKey = ResourceKey.create(
                Registries.BLOCK, Identifier.fromNamespaceAndPath(OmnitrixMod.MOD_ID, blockId));
            Supplier<ItemLike> seedSupplier = () -> SEEDS.get(crop.id() + "_seeds");
            Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, new FoodCropBlock(
                BlockBehaviour.Properties.of().noCollision().noOcclusion().randomTicks().instabreak()
                    .sound(SoundType.CROP).setId(blockKey),
                seedSupplier));

            String seedId = crop.id() + "_seeds";
            Item seed = Registry.register(BuiltInRegistries.ITEM, itemKey(seedId),
                new BlockItem(block, new Item.Properties().setId(itemKey(seedId))));
            SEEDS.put(crop.id(), seed);
            ITEMS.put(seedId, seed);
        }
    }

    private static void registerChestLoot() {
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            String path = key.identifier().getPath();
            if (!key.identifier().getNamespace().equals("minecraft")
                    || !(path.startsWith("chests/village/") || path.startsWith("chests/shipwreck_"))) return;

            LootPool.Builder pool = LootPool.lootPool()
                .setRolls(Holder.direct(new ConstantValue(1)));
            ITEMS.values().forEach(item -> pool.add(LootItem.lootTableItem(item)));
            table.withPool(pool);
        });
    }

    private static ResourceKey<Item> itemKey(String id) {
        return ResourceKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath(OmnitrixMod.MOD_ID, id));
    }

    private static String titleIngredient(String id) {
        int separator = id.indexOf(':');
        return title(separator >= 0 ? id.substring(separator + 1) : id);
    }

    private static String title(String id) {
        StringBuilder result = new StringBuilder();
        for (String word : id.split("_")) {
            if (!result.isEmpty()) result.append(' ');
            result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return result.toString();
    }

    private static Food f(String id, int nutrition, float saturation, boolean healthy,
                          boolean perishable, String icon, String... ingredients) {
        return new Food(id, nutrition, saturation, healthy, perishable, icon, List.of(ingredients));
    }
}
