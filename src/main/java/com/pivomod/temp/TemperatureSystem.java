package com.pivomod.temp;

import com.pivomod.machine.MachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Ambient temperature in Celsius at any position. Pure function of the world state, so it is
 * computed identically on the server (machines, thermometer) and on the client (HUD).
 * Formula: README.md
 */
public final class TemperatureSystem {
    public static final float MIN_AMBIENT = -25.0F;
    public static final float MAX_AMBIENT = 55.0F;
    public static final int SCAN_RADIUS = 4;

    private TemperatureSystem() {
    }

    public static float ambient(Level level, BlockPos pos) {
        float biome = biomeTemperature(level, pos);
        float time = timeOfDay(level);
        float weather = weather(level);
        float altitude = altitude(pos.getY());
        float local = localOffset(level, pos);
        return Mth.clamp(biome + time + weather + altitude + local, MIN_AMBIENT, MAX_AMBIENT);
    }

    /**
     * Ambient temperature around a machine for its own heating model: the same formula as
     * {@link #ambient}, but the machine's own block is skipped. A lit machine already models its
     * own fire through {@code ambient + heatDelta}; counting its own heat as "ambient" too would
     * add it twice and push the vessel far above its design temperature (a mash tun would stall
     * above 72 C instead of holding 62-67 C). Neighbouring heat and cold sources still count.
     */
    public static float machineAmbient(Level level, BlockPos pos) {
        float biome = biomeTemperature(level, pos);
        float time = timeOfDay(level);
        float weather = weather(level);
        float altitude = altitude(pos.getY());
        float local = localOffset(level, pos, true);
        return Mth.clamp(biome + time + weather + altitude + local, MIN_AMBIENT, MAX_AMBIENT);
    }

    /** Biome contribution: -5 + 25 * base temperature, clamped to [-15, 35]. */
    public static float biomeTemperature(Level level, BlockPos pos) {
        float base = level.getBiome(pos).value().getBaseTemperature();
        return Mth.clamp(-5.0F + 25.0F * base, -15.0F, 35.0F);
    }

    /** Diurnal swing: +/- 4 C, warmest at 8000 ticks, coldest at 20000 ticks. */
    public static float timeOfDay(Level level) {
        long dayTime = level.getDayTime();
        if (level.dimensionType().fixedTime().isPresent()) {
            dayTime = level.dimensionType().fixedTime().getAsLong();
        }
        double angle = ((dayTime % 24000L) - 8000L) / 24000.0 * Math.PI * 2.0;
        return (float) (4.0 * Math.cos(angle));
    }

    public static float weather(Level level) {
        if (level.isThundering()) {
            return -4.0F;
        }
        if (level.isRaining()) {
            return -3.0F;
        }
        return 0.0F;
    }

    /** Altitude contribution: -(y - 63) * 0.06, clamped to [-10, 8]. */
    public static float altitude(int y) {
        return Mth.clamp(-(y - 63) * 0.06F, -10.0F, 8.0F);
    }

    /** Heat and cold of nearby blocks (cube of radius 4). */
    public static float localOffset(Level level, BlockPos origin) {
        return localOffset(level, origin, false);
    }

    /** Local heat/cold offset; {@code skipOrigin} ignores the block at {@code origin} itself. */
    public static float localOffset(Level level, BlockPos origin, boolean skipOrigin) {
        float heat = 0.0F;
        float cold = 0.0F;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -SCAN_RADIUS; dx <= SCAN_RADIUS; dx++) {
            for (int dy = -SCAN_RADIUS; dy <= SCAN_RADIUS; dy++) {
                for (int dz = -SCAN_RADIUS; dz <= SCAN_RADIUS; dz++) {
                    if (skipOrigin && dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    if (state.isAir()) {
                        continue;
                    }
                    float h = heatPoints(state);
                    float c = coldPoints(state);
                    if (h == 0.0F && c == 0.0F) {
                        continue;
                    }
                    float weight = 1.0F / (1.0F + Mth.sqrt(dx * dx + dy * dy + dz * dz));
                    heat += h * weight;
                    cold += c * weight;
                }
            }
        }
        return 30.0F * heat / (heat + 10.0F) - 18.0F * cold / (cold + 10.0F);
    }

    public static float heatPoints(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof MachineBlock machine) {
            return lit(state) ? machine.heatOutput() : 0.0F;
        }
        if (block == Blocks.FIRE) return 6.0F;
        if (block == Blocks.SOUL_FIRE) return 5.0F;
        if (block == Blocks.CAMPFIRE || block == Blocks.SOUL_CAMPFIRE) return lit(state) ? 6.0F : 0.0F;
        if (block == Blocks.LAVA) return 10.0F;
        if (block == Blocks.MAGMA_BLOCK) return 4.0F;
        if (block == Blocks.TORCH || block == Blocks.WALL_TORCH) return 1.0F;
        if (block == Blocks.LANTERN || block == Blocks.SOUL_LANTERN) return 1.5F;
        if (block == Blocks.FURNACE || block == Blocks.SMOKER) return lit(state) ? 3.0F : 0.0F;
        if (block == Blocks.BLAST_FURNACE) return lit(state) ? 4.0F : 0.0F;
        return 0.0F;
    }

    public static float coldPoints(BlockState state) {
        Block block = state.getBlock();
        if (block == Blocks.ICE) return 3.0F;
        if (block == Blocks.PACKED_ICE) return 5.0F;
        if (block == Blocks.BLUE_ICE) return 8.0F;
        if (block == Blocks.SNOW_BLOCK) return 3.0F;
        if (block == Blocks.POWDER_SNOW) return 4.0F;
        if (block == Blocks.SNOW) return 1.0F;
        if (block == Blocks.WATER_CAULDRON) return 2.0F;
        if (block == Blocks.WATER) return 0.5F;
        return 0.0F;
    }

    private static boolean lit(BlockState state) {
        return state.hasProperty(BlockStateProperties.LIT) && state.getValue(BlockStateProperties.LIT);
    }
}
