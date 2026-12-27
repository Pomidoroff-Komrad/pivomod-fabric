package com.pivomod.machine.mill;

import com.pivomod.machine.MachineBlockEntity;
import com.pivomod.machine.malthouse.MaltType;
import com.pivomod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Malt mill: 1 malt (light, dark or roasted) -> 1 matching crushed malt in 60 ticks, no fuel. */
public class MillBlockEntity extends MachineBlockEntity {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;
    public static final int SIZE = 2;

    public static final int STAGE_IDLE = 0;
    public static final int STAGE_WORKING = 1;
    public static final int TIME_PER_ITEM = 60;

    public static final int DATA_STAGE = 0;
    public static final int DATA_PROGRESS = 1;
    public static final int DATA_COUNT = 2;

    private int stage = STAGE_IDLE;
    private int progress;

    public MillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MILL, pos, state, SIZE);
    }

    private ItemStack currentResult() {
        MaltType type = MaltType.byMalt(items.get(SLOT_INPUT));
        return type == null ? ItemStack.EMPTY : new ItemStack(type.crushedItem());
    }

    @Override
    protected void tickMachine(ServerLevel level, BlockPos pos, BlockState state) {
        ItemStack result = currentResult();
        if (stage == STAGE_IDLE) {
            if (!result.isEmpty() && canAccept(SLOT_OUTPUT, result)) {
                stage = STAGE_WORKING;
                progress = 0;
                setChanged();
            }
            return;
        }
        if (result.isEmpty() || !canAccept(SLOT_OUTPUT, result)) {
            stage = STAGE_IDLE;
            progress = 0;
            setChanged();
            return;
        }
        progress++;
        setChanged();
        if (progress >= TIME_PER_ITEM) {
            items.get(SLOT_INPUT).shrink(1);
            addToSlot(SLOT_OUTPUT, result);
            progress = 0;
            stage = STAGE_IDLE;
            setChanged();
        }
    }

    @Override
    public boolean isActive() {
        return stage == STAGE_WORKING;
    }

    @Override
    protected boolean isOutputSlot(int slot) {
        return slot == SLOT_OUTPUT;
    }

    @Override
    protected boolean isValidForSlot(int slot, ItemStack stack) {
        return slot == SLOT_INPUT && MaltType.byMalt(stack) != null;
    }

    @Override
    public int getDataCount() {
        return DATA_COUNT;
    }

    @Override
    public int getData(int index) {
        return switch (index) {
            case DATA_STAGE -> stage;
            case DATA_PROGRESS -> progress * 1000 / TIME_PER_ITEM;
            default -> 0;
        };
    }

    public int getStage() {
        return stage;
    }

    public int getProgress() {
        return progress;
    }

    @Override
    protected void saveMachine(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("Stage", stage);
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadMachine(CompoundTag tag, HolderLookup.Provider registries) {
        stage = tag.getInt("Stage");
        progress = tag.getInt("Progress");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.pivomod.mill");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new MillMenu(containerId, inventory, this, createData());
    }
}
