package com.pivomod.block;

import com.mojang.serialization.MapCodec;
import com.pivomod.registry.ModItems;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

/** Cultivated hops. Planted with hop seeds or a hop rhizome, 8 stages like wheat. */
public class HopCropBlock extends BrewingCropBlock {
    public HopCropBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends CropBlock> codec() {
        return simpleCodec(HopCropBlock::new);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.HOP_SEEDS;
    }

    @Override
    protected ItemLike produceItem() {
        return ModItems.HOPS;
    }
}
