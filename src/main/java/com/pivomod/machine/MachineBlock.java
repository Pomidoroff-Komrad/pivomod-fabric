package com.pivomod.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Base block of all machines. A machine is a small multiblock: the block at the controller
 * position ({@code part=0}) owns the block entity, renders the (larger) model and opens the
 * menu; the other footprint cells are invisible {@code part>0} blocks of the same block that
 * still have collision and forward any interaction to the controller. Breaking any part
 * removes the whole machine and drops one machine item plus its contents.
 */
public abstract class MachineBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    /** Burning/fire state (heater running); drives the furnace fire animations. */
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** Process state: true while the machine is carrying out a recipe, even without fire. */
    public static final BooleanProperty WORKING = BooleanProperty.create("working");
    /** 0 = controller, 1..3 = other footprint cells (machine-specific order). */
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 3);
    public static final int MAX_PARTS = 4;

    private List<BlockPos> partOffsetsCache;

    protected MachineBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(LIT, false)
                .setValue(WORKING, false)
                .setValue(PART, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT, WORKING, PART);
    }

    // ------------------------------------------------------------------ multiblock footprint

    /** Footprint width (local x, perpendicular to the front) for rectangular footprints. */
    protected int footprintWidth() {
        return 1;
    }

    /** Footprint depth (local z, from front to back) for rectangular footprints. */
    protected int footprintDepth() {
        return 1;
    }

    /**
     * Local footprint cell offsets relative to the controller, in north-facing orientation.
     * Index in this list is the block state's {@code part} value; index 0 is always the controller.
     */
    public List<BlockPos> partOffsets() {
        if (partOffsetsCache == null) {
            List<BlockPos> list = new ArrayList<>();
            int width = Math.max(1, footprintWidth());
            int depth = Math.max(1, footprintDepth());
            for (int dz = 0; dz < depth; dz++) {
                for (int dx = 0; dx < width; dx++) {
                    list.add(new BlockPos(dx, 0, dz));
                }
            }
            if (list.isEmpty()) {
                list.add(BlockPos.ZERO);
            }
            partOffsetsCache = List.copyOf(list);
        }
        return partOffsetsCache;
    }

    public boolean isController(BlockState state) {
        return !state.hasProperty(PART) || state.getValue(PART) == 0;
    }

    /** Rotates a local cell offset by the block's facing, matching the blockstate y rotations. */
    public static int[] rotateCell(int dx, int dz, Direction facing) {
        return switch (facing) {
            case EAST -> new int[]{-dz, dx};
            case SOUTH -> new int[]{-dx, -dz};
            case WEST -> new int[]{dz, -dx};
            default -> new int[]{dx, dz};
        };
    }

    /** Controller position for any part of the machine. For part 0 it is the position itself. */
    public BlockPos getControllerPos(BlockPos pos, BlockState state) {
        int part = state.hasProperty(PART) ? state.getValue(PART) : 0;
        List<BlockPos> offsets = partOffsets();
        if (part <= 0 || part >= offsets.size()) {
            return pos;
        }
        BlockPos local = offsets.get(part);
        int[] offset = rotateCell(local.getX(), local.getZ(), state.getValue(FACING));
        return pos.offset(-offset[0], 0, -offset[1]);
    }

    /** Resolves the controller position from any block, or returns {@code pos} for non-machines. */
    public static BlockPos controllerPos(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof MachineBlock machine) {
            return machine.getControllerPos(pos, state);
        }
        return pos;
    }

    /** All part positions of the machine whose controller is at {@code controllerPos}. */
    public List<BlockPos> partPositions(BlockPos controllerPos, BlockState controllerState) {
        Direction facing = controllerState.hasProperty(FACING) ? controllerState.getValue(FACING) : Direction.NORTH;
        List<BlockPos> result = new ArrayList<>(partOffsets().size());
        for (BlockPos local : partOffsets()) {
            int[] offset = rotateCell(local.getX(), local.getZ(), facing);
            result.add(controllerPos.offset(offset[0], 0, offset[1]));
        }
        return result;
    }

    /**
     * Fills missing footprint cells of a placed controller. Only air / replaceable blocks are
     * taken, so an old single-block machine in an existing world can grow its footprint on the
     * next tick without destroying anything a player built next to it.
     */
    public void ensureParts(Level level, BlockPos controllerPos, BlockState controllerState) {
        if (level.isClientSide || !isController(controllerState)) {
            return;
        }
        List<BlockPos> positions = partPositions(controllerPos, controllerState);
        for (int i = 1; i < positions.size(); i++) {
            BlockPos partPos = positions.get(i);
            if (level.isOutsideBuildHeight(partPos)) {
                continue;
            }
            BlockState existing = level.getBlockState(partPos);
            if (existing.getBlock() == this || !(existing.isAir() || existing.canBeReplaced())) {
                continue;
            }
            level.setBlock(partPos, controllerState.setValue(PART, i).setValue(LIT, false)
                    .setValue(WORKING, false), Block.UPDATE_ALL);
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        Level level = context.getLevel();
        BlockPos origin = context.getClickedPos();
        for (BlockPos local : partOffsets()) {
            int[] offset = rotateCell(local.getX(), local.getZ(), facing);
            BlockPos partPos = origin.offset(offset[0], 0, offset[1]);
            if (level.isOutsideBuildHeight(partPos) || !level.getBlockState(partPos).canBeReplaced(context)) {
                return null;
            }
        }
        return this.defaultBlockState().setValue(FACING, facing);
    }

    // ------------------------------------------------------------------ state / rendering

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return isController(state) ? RenderShape.MODEL : RenderShape.INVISIBLE;
    }

    /**
     * True when the held item has its own block interaction that must run before (instead of)
     * opening the machine menu. Minecraft asks the block before the held item: by default a
     * right-click opens the machine menu and the item's {@code useOn} never runs.
     */
    protected boolean isHandledByItem(ItemStack stack) {
        return false;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (isHandledByItem(stack)) {
            // Skip the default block interaction so an item's own useOn can handle the click.
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockPos controllerPos = getControllerPos(pos, state);
        BlockEntity blockEntity = level.getBlockEntity(controllerPos);
        if (blockEntity instanceof MenuProvider provider) {
            player.openMenu(provider);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    // ------------------------------------------------------------------ lifecycle

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity entity, ItemStack stack) {
        super.setPlacedBy(level, pos, state, entity, stack);
        ensureParts(level, pos, state);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            BlockPos controllerPos = getControllerPos(pos, state);
            BlockState controllerState = level.getBlockState(controllerPos);
            if (controllerState.getBlock() == this && isController(controllerState)) {
                BlockEntity blockEntity = level.getBlockEntity(controllerPos);
                if (!player.isCreative()) {
                    // Loot table of the controller drops the machine item; parts drop nothing.
                    Block.dropResources(controllerState, level, controllerPos, blockEntity, player, player.getMainHandItem());
                }
                // Removing the controller drops its contents in onRemove and clears the footprint.
                level.setBlock(controllerPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
            BlockState remaining = level.getBlockState(pos);
            if (remaining.getBlock() == this) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !movedByPiston) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof MachineBlockEntity machine) {
                machine.releaseTicket();
                if (!level.isClientSide) {
                    Containers.dropContents(level, pos, machine);
                }
            }
            if (!level.isClientSide && state.hasProperty(PART)) {
                if (isController(state)) {
                    // Controller removed by command/explosion: clear the rest of the footprint.
                    for (BlockPos partPos : partPositions(pos, state)) {
                        if (partPos.equals(pos)) {
                            continue;
                        }
                        BlockState partState = level.getBlockState(partPos);
                        if (partState.getBlock() == this && !isController(partState)) {
                            level.setBlock(partPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                        }
                    }
                } else {
                    // A part was removed externally: take the controller (and with it the rest) down.
                    BlockPos controllerPos = getControllerPos(pos, state);
                    BlockState controllerState = level.getBlockState(controllerPos);
                    if (controllerPos != pos && controllerState.getBlock() == this && isController(controllerState)) {
                        level.setBlock(controllerPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isController(state) ? createBlockEntity(pos, state) : null;
    }

    protected abstract MachineBlockEntity createBlockEntity(BlockPos pos, BlockState state);

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || !isController(state)) {
            return null;
        }
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof MachineBlockEntity machine && tickLevel instanceof ServerLevel serverLevel) {
                machine.serverTick(serverLevel, pos, tickState);
            }
        };
    }

    /** Heat points this machine radiates while lit (used by the temperature system). */
    public float heatOutput() {
        return 0.0F;
    }
}
