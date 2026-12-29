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

/** Small mandarin/orange tree: a short log trunk with a rounded, layered canopy. */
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

        // Wide, rounded crown: three 5x5 layers from the low skirt to the top log level.
        // Corners are clipped (the top layer may keep one for an irregular outline) and a few
        // loose edge leaves give the silhouette a softer, organic shape.
        for (int dy = top - 2; dy <= top; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx == 0 && dz == 0 && dy <= top) {
                        continue;
                    }
                    boolean corner = Math.abs(dx) == 2 && Math.abs(dz) == 2;
                    if (corner && (dy != top || random.nextBoolean())) {
                        continue;
                    }
                    boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                    if (edge && random.nextFloat() < 0.10F) {
                        continue;
                    }
                    placeLeaf(level, origin.offset(dx, dy, dz), leaves);
                }
            }
        }
        // Smaller 3x3 layer above the crown.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1 && random.nextFloat() < 0.55F) {
                    continue;
                }
                placeLeaf(level, origin.offset(dx, top + 1, dz), leaves);
            }
        }
        // Rounded cap: a plus shape with at most one diagonal leaf.
        for (int[] cell : new int[][]{{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            placeLeaf(level, origin.offset(cell[0], top + 2, cell[1]), leaves);
        }
        if (random.nextBoolean()) {
            int[][] diagonals = {{1, 1}, {-1, -1}, {1, -1}, {-1, 1}};
            int[] diagonal = diagonals[random.nextInt(diagonals.length)];
            placeLeaf(level, origin.offset(diagonal[0], top + 2, diagonal[1]), leaves);
        }
        return true;
    }

    private static void placeLeaf(LevelAccessor level, BlockPos pos, BlockState leaves) {
        BlockState existing = level.getBlockState(pos);
        if (replaceable(existing) || existing.is(ModBlocks.ORANGE_LEAVES)) {
            level.setBlock(pos, leaves, Block.UPDATE_ALL);
        }
    }

    private static boolean replaceable(BlockState state) {
        return state.isAir() || state.is(ModBlocks.ORANGE_SAPLING) || state.is(BlockTags.LEAVES)
                || state.is(BlockTags.REPLACEABLE_BY_TREES) || state.canBeReplaced();
    }
}
