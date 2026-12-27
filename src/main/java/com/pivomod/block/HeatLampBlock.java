package com.pivomod.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Heat lamp: emits full light and warms the air around it (see TemperatureSystem).
 * Crops within {@link #RANGE} horizontal blocks and {@link #VERTICAL_RANGE} vertical blocks
 * grow faster while the lamp is lit and set their {@code quality} property:
 * one nearby lamp = quality 1 (x2 growth attempts), two or more lamps = quality 2 (x3).
 * The lamp also counts as local warmth and wakes crops from seasonal dormancy.
 */
public class HeatLampBlock extends Block {
    public static final int LIGHT_LEVEL = 15;
    /** Horizontal square radius (circle) around the lamp that affects crops. */
    public static final int RANGE = 4;
    /** Vertical reach of the lamp: -3..+3 blocks around the crop. */
    public static final int VERTICAL_RANGE = 3;
    /** Heat points reported to {@link com.pivomod.temp.TemperatureSystem}. */
    public static final float HEAT_POINTS = 4.0F;
    public static final int MAX_LEVEL = 2;

    public static final MapCodec<HeatLampBlock> CODEC = simpleCodec(HeatLampBlock::new);

    public HeatLampBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    /**
     * Crop quality / speed tier at {@code pos}: 0 = no lamp, 1 = one lamp nearby,
     * 2 = two or more lamps nearby (capped at {@link #MAX_LEVEL}).
     */
    public static int lampLevel(BlockGetter level, BlockPos pos) {
        int found = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -RANGE; dx <= RANGE; dx++) {
            for (int dz = -RANGE; dz <= RANGE; dz++) {
                if (dx * dx + dz * dz > RANGE * RANGE) {
                    continue;
                }
                for (int dy = -VERTICAL_RANGE; dy <= VERTICAL_RANGE; dy++) {
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (level.getBlockState(cursor).getBlock() instanceof HeatLampBlock) {
                        found++;
                        if (found >= MAX_LEVEL) {
                            return MAX_LEVEL;
                        }
                    }
                }
            }
        }
        return found;
    }
}
