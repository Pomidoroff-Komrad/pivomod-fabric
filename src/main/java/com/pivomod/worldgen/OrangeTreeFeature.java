package com.pivomod.worldgen;

import com.mojang.serialization.Codec;
import com.pivomod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Small orange tree: a trunk of orange logs with a round canopy of orange leaves. */
public class OrangeTreeFeature extends Feature<NoneFeatureConfiguration> {
    public OrangeTreeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        BlockState below = level.getBlockState(origin.below());
        if (!below.is(BlockTags.DIRT) && !below.is(Blocks.FARMLAND)) {
            return false;
        }
        if (!replaceable(level.getBlockState(origin))) {
            return false;
        }
        return growTree(level, origin, context.random(), 4 + context.random().nextInt(2));
    }

    /** Grows a tree from a sapling position (the sapling block itself is replaced by the trunk). */
    public static boolean growTree(LevelAccessor level, BlockPos origin, RandomSource random) {
        return growTree(level, origin, random, 4 + random.nextInt(2));
    }

    public static boolean growTree(LevelAccessor level, BlockPos origin, RandomSource random, int trunkHeight) {
        for (int dy = 0; dy < trunkHeight; dy++) {
            if (!replaceable(level.getBlockState(origin.above(dy)))) {
                return false;
            }
        }
        BlockState log = ModBlocks.ORANGE_LOG.defaultBlockState();
        for (int dy = 0; dy < trunkHeight; dy++) {
            level.setBlock(origin.above(dy), log, Block.UPDATE_ALL);
        }
        int top = trunkHeight - 1;
        BlockState leaves = ModBlocks.ORANGE_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 1);
        for (int dy = top - 2; dy <= top + 1; dy++) {
            int radius = dy >= top ? 1 : 2;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx == 0 && dz == 0 && dy <= top) {
                        continue;
                    }
                    if (Math.abs(dx) == radius && Math.abs(dz) == radius
                            && (dy == top + 1 || random.nextBoolean())) {
                        continue;
                    }
                    if (dy == top + 1 && Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                        continue;
                    }
                    BlockPos leafPos = origin.offset(dx, dy, dz);
                    BlockState existing = level.getBlockState(leafPos);
                    if (replaceable(existing) || existing.is(ModBlocks.ORANGE_LEAVES)) {
                        level.setBlock(leafPos, leaves, Block.UPDATE_ALL);
                    }
                }
            }
        }
        return true;
    }

    private static boolean replaceable(BlockState state) {
        return state.isAir() || state.is(ModBlocks.ORANGE_SAPLING) || state.is(BlockTags.LEAVES)
                || state.is(BlockTags.REPLACEABLE_BY_TREES) || state.canBeReplaced();
    }
}
