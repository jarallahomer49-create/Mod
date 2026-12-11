package com.omnitrix;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public final class FreshFoodItem extends Item {
    private static final String SPOILS_AT = "omnitrix_spoils_at";
    private static final long DEFAULT_SHELF_LIFE = 48_000L;
    private final Item spoiledFood;
    private final int nutrition;
    private final boolean healthy;

    public FreshFoodItem(Properties properties, int nutrition, float saturation, boolean healthy, Item spoiledFood) {
        super(properties.food(new FoodProperties(nutrition, saturation, false)));
        this.nutrition = nutrition;
        this.healthy = healthy;
        this.spoiledFood = spoiledFood;
    }

    public boolean hasSpoiled(ItemStack stack, long now) {
        if (spoiledFood == null || stack.isEmpty()) return false;
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        long spoilsAt = data.copyTag().getLongOr(SPOILS_AT, -1L);
        if (spoilsAt < 0) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putLong(SPOILS_AT, now + DEFAULT_SHELF_LIFE));
            return false;
        }
        return now >= spoilsAt;
    }

    public Item spoiledFood() {
        return spoiledFood;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable(healthy
                ? "item.omnitrix.food_profile.healthy"
                : "item.omnitrix.food_profile.treat")
            .withStyle(healthy ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.accept(Component.translatable("item.omnitrix.food_nutrition", nutrition)
            .withStyle(ChatFormatting.GRAY));
        if (spoiledFood != null) {
            tooltip.accept(Component.translatable("item.omnitrix.food_spoil_hint")
                .withStyle(ChatFormatting.YELLOW));
        }
    }

    public static final class Spoiled extends Item {
        public Spoiled(Properties properties) {
            super(properties.food(new FoodProperties(1, 0.1f, true)));
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
            ItemStack result = super.finishUsingItem(stack, level, entity);
            if (!level.isClientSide() && entity instanceof Player player) {
                player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 20 * 20, 0));
                player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 20 * 10, 0));
            }
            return result;
        }

        @Override
        public void appendHoverText(
                ItemStack stack, TooltipContext context, TooltipDisplay display,
                Consumer<Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
            super.appendHoverText(stack, context, display, tooltip, flag);
            tooltip.accept(Component.translatable("item.omnitrix.food_profile.spoiled")
                .withStyle(ChatFormatting.RED));
        }
    }
}
