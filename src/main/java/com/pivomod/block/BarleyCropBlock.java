package com.pivomod.block;

import com.mojang.serialization.MapCodec;
import com.pivomod.registry.ModItems;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

/** Cultivated barley. Planted with barley seeds, 8 stages like wheat. */
public class BarleyCropBlock extends BrewingCropBlock {
    public BarleyCropBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends CropBlock> codec() {
        return simpleCodec(BarleyCropBlock::new);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.BARLEY_SEEDS;
    }

    @Override
    protected ItemLike produceItem() {
        return ModItems.BARLEY;
    }
}
