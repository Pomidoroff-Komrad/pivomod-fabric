package com.pivomod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import sereneseasons.init.ModConfig;
import sereneseasons.init.ModFertility;
import sereneseasons.init.ModTags;

/**
 * Brewing crops (barley and hops) go dormant when Serene Seasons would only slow their growth.
 * A nearby heat lamp warms them: it lifts seasonal dormancy, speeds up random growth ticks
 * (x2 for one lamp, x3 for two or more) and marks the crop with a quality 0..2 property.
 * Quality-grown mature crops give bonus produce when harvested by a player.
 */
abstract class BrewingCropBlock extends CropBlock {
    /** 0 = grown without a lamp, 1 = one lamp nearby, 2 = two or more lamps nearby. */
    public static final IntegerProperty QUALITY = IntegerProperty.create("quality", 0, 2);
    public static final int MAX_QUALITY = 2;

    protected BrewingCropBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(this.getAgeProperty(), 0)
                .setValue(QUALITY, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(QUALITY);
    }

    /** The harvested produce (barley or hops); seeds/rhizome come from {@link #getBaseSeedId()}. */
    protected abstract ItemLike produceItem();

    private boolean dormant(BlockState state, Level level, BlockPos pos) {
        if (HeatLampBlock.lampLevel(level, pos) > 0) {
            // A heat lamp keeps the microclimate warm enough for out-of-season growth.
            return false;
        }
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
        if (dormant(state, level, pos)) {
            return;
        }
        int lamps = HeatLampBlock.lampLevel(level, pos);
        int attempts = 1 + lamps;
        for (int attempt = 0; attempt < attempts; attempt++) {
            BlockState current = level.getBlockState(pos);
            if (!(current.getBlock() instanceof BrewingCropBlock) || !current.hasProperty(QUALITY)) {
                return;
            }
            if (current.getValue(getAgeProperty()) >= getMaxAge()) {
                return;
            }
            int ageBefore = current.getValue(getAgeProperty());
            super.randomTick(current, level, pos, random);
            BlockState after = level.getBlockState(pos);
            if (after.getBlock() instanceof BrewingCropBlock && after.hasProperty(QUALITY)
                    && after.getValue(getAgeProperty()) > ageBefore && lamps > 0) {
                int quality = Math.min(MAX_QUALITY, Math.max(after.getValue(QUALITY), lamps));
                if (quality != after.getValue(QUALITY)) {
                    level.setBlock(pos, after.setValue(QUALITY, quality), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        if (dormant(state, level, pos)) {
            return;
        }
        int lamps = HeatLampBlock.lampLevel(level, pos);
        int newAge = Math.min(getMaxAge(), state.getValue(getAgeProperty()) + getBonemealAgeIncrease(level));
        BlockState grown = getStateForAge(newAge).setValue(QUALITY, state.getValue(QUALITY));
        if (lamps > 0) {
            grown = grown.setValue(QUALITY, Math.min(MAX_QUALITY, Math.max(state.getValue(QUALITY), lamps)));
        }
        level.setBlock(pos, grown, Block.UPDATE_CLIENTS);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader reader, BlockPos pos, BlockState state) {
        return super.isValidBonemealTarget(reader, pos, state)
                && (!(reader instanceof Level level) || !dormant(state, level, pos));
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        if (level.isClientSide || state.getValue(getAgeProperty()) < getMaxAge()) {
            return;
        }
        int quality = state.getValue(QUALITY);
        if (quality <= 0) {
            return;
        }
        // One lamp (quality 1): +1 produce. Two lamps (quality 2): +2 produce and +1 seed/rhizome.
        Block.popResource(level, pos, new ItemStack(produceItem(), quality));
        if (quality >= MAX_QUALITY) {
            Block.popResource(level, pos, new ItemStack(getBaseSeedId(), 1));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int quality = state.getValue(QUALITY);
        if (quality <= 0 || random.nextFloat() >= 0.06F * quality) {
            return;
        }
        double x = pos.getX() + 0.2 + random.nextDouble() * 0.6;
        double y = pos.getY() + 0.25 + random.nextDouble() * 0.45;
        double z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
        level.addParticle(quality >= MAX_QUALITY ? ParticleTypes.WAX_ON : ParticleTypes.HAPPY_VILLAGER,
                x, y, z, 0.0, 0.01, 0.0);
    }
}
