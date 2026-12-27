package com.pivomod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import sereneseasons.init.ModConfig;
import sereneseasons.init.ModFertility;
import sereneseasons.init.ModTags;

/** Brewing crops go dormant when Serene Seasons would only slow their growth. */
abstract class BrewingCropBlock extends CropBlock {
    protected BrewingCropBlock(Properties properties) {
        super(properties);
    }

    private boolean dormant(Level level, BlockPos pos, BlockState state) {
        if (!ModConfig.fertility.seasonalCrops || !ModFertility.isCrop(state)) return false;
        String id = BuiltInRegistries.BLOCK.getKey(this).toString();
        if (ModFertility.isCropFertile(id, level, pos)) return false;

        // Match Serene Seasons' private greenhouse check, including custom glass tags.
        for (int height = 1; height <= 16; height++) {
            if (level.getBlockState(pos.above(height)).is(ModTags.Blocks.GREENHOUSE_GLASS)) return false;
        }
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!dormant(level, pos, state)) super.randomTick(state, level, pos, random);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader reader, BlockPos pos, BlockState state) {
        return super.isValidBonemealTarget(reader, pos, state)
                && (!(reader instanceof Level level) || !dormant(level, pos, state));
    }

    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        if (!dormant(level, pos, state)) super.growCrops(level, pos, state);
    }
}
