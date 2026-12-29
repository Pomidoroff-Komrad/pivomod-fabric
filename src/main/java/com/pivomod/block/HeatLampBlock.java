package com.pivomod.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Heat lamp: emits full light and warms the air around it (see TemperatureSystem).
 * Crops within {@link #RANGE} horizontal blocks and {@link #VERTICAL_RANGE} vertical blocks
 * grow faster while the lamp is lit and set their {@code quality} property:
 * one nearby lamp = quality 1 (x2 growth attempts), two or more lamps = quality 2 (x3).
 * The lamp also counts as local warmth and wakes crops from seasonal dormancy.
 *
 * <p>The lamp is a surface fixture: {@link #FACING} points away from the supporting block,
 * so it can be mounted on the floor ({@code up}), on the ceiling ({@code down}) or on a wall
 * ({@code north/south/east/west}).</p>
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

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final MapCodec<HeatLampBlock> CODEC = simpleCodec(HeatLampBlock::new);

    // Grow-light bar (see models/block/heat_lamp.json): a ballast box on the mounting
    // surface, two thin hangers, collars and a long magenta LED tube with end caps.
    // The default model points UP (support below), with the tube centered at y=8.
    private static final VoxelShape SHAPE_UP = Shapes.or(
            lampBox(4, 0, 6, 12, 2, 10),
            lampBox(4.5, 2, 7.5, 5.5, 6.7, 8.5),
            lampBox(10.5, 2, 7.5, 11.5, 6.7, 8.5),
            lampBox(0.5, 6.5, 6.5, 15.5, 9.5, 9.5));
    private static final VoxelShape SHAPE_DOWN = Shapes.or(
            lampBox(4, 14, 6, 12, 16, 10),
            lampBox(4.5, 9.3, 7.5, 5.5, 14, 8.5),
            lampBox(10.5, 9.3, 7.5, 11.5, 14, 8.5),
            lampBox(0.5, 6.5, 6.5, 15.5, 9.5, 9.5));
    private static final VoxelShape SHAPE_NORTH = Shapes.or(
            lampBox(4, 6, 14, 12, 10, 16),
            lampBox(4.5, 7.5, 9.3, 5.5, 8.5, 14),
            lampBox(10.5, 7.5, 9.3, 11.5, 8.5, 14),
            lampBox(0.5, 6.5, 6.5, 15.5, 9.5, 9.5));
    private static final VoxelShape SHAPE_SOUTH = Shapes.or(
            lampBox(4, 6, 0, 12, 10, 2),
            lampBox(4.5, 7.5, 2, 5.5, 8.5, 6.7),
            lampBox(10.5, 7.5, 2, 11.5, 8.5, 6.7),
            lampBox(0.5, 6.5, 6.5, 15.5, 9.5, 9.5));
    private static final VoxelShape SHAPE_EAST = Shapes.or(
            lampBox(0, 6, 4, 2, 10, 12),
            lampBox(2, 7.5, 4.5, 6.7, 8.5, 5.5),
            lampBox(2, 7.5, 10.5, 6.7, 8.5, 11.5),
            lampBox(6.5, 6.5, 0.5, 9.5, 9.5, 15.5));
    private static final VoxelShape SHAPE_WEST = Shapes.or(
            lampBox(14, 6, 4, 16, 10, 12),
            lampBox(9.3, 7.5, 4.5, 14, 8.5, 5.5),
            lampBox(9.3, 7.5, 10.5, 14, 8.5, 11.5),
            lampBox(6.5, 6.5, 0.5, 9.5, 9.5, 15.5));

    private static VoxelShape lampBox(double x1, double y1, double z1, double x2, double y2, double z2) {
        return Shapes.box(x1 / 16.0, y1 / 16.0, z1 / 16.0, x2 / 16.0, y2 / 16.0, z2 / 16.0);
    }

    public HeatLampBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState().setValue(FACING, context.getClickedFace());
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos supportPos = pos.relative(facing.getOpposite());
        return level.getBlockState(supportPos).isFaceSturdy(level, supportPos, facing);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        Direction support = state.getValue(FACING).getOpposite();
        if (direction == support && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state.getValue(FACING));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state.getValue(FACING));
    }

    private static VoxelShape shapeFor(Direction facing) {
        return switch (facing) {
            case DOWN -> SHAPE_DOWN;
            case NORTH -> SHAPE_NORTH;
            case SOUTH -> SHAPE_SOUTH;
            case EAST -> SHAPE_EAST;
            case WEST -> SHAPE_WEST;
            default -> SHAPE_UP;
        };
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
