package com.omnitrix;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Supplier;

public final class FoodCropBlock extends CropBlock {
    private final Supplier<ItemLike> seed;

    public FoodCropBlock(BlockBehaviour.Properties properties, Supplier<ItemLike> seed) {
        super(properties);
        this.seed = seed;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return seed.get();
    }
}
