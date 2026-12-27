package com.pivomod.machine.malthouse;

import com.pivomod.machine.MachineBlock;
import com.pivomod.machine.MachineBlockEntity;
import com.pivomod.machine.MachineFuels;
import com.pivomod.registry.ModBlockEntities;
import com.pivomod.registry.ModItems;
import com.pivomod.temp.ThermalProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Malthouse: barley + water -> steep (3000) -> germinate (8000) -> kiln dry at the selected
 * mode's temperature range -> light, dark or roasted malt.
 * Numbers: README.md
 */
public class MalthouseBlockEntity extends MachineBlockEntity {
    public static final int SLOT_BARLEY = 0;
    public static final int SLOT_WATER = 1;
    public static final int SLOT_FUEL = 2;
    public static final int SLOT_MALT = 3;
    public static final int SLOT_BUCKET_OUT = 4;
    public static final int SIZE = 5;

    public static final int STAGE_IDLE = 0;
    public static final int STAGE_STEEPING = 1;
    public static final int STAGE_GERMINATING = 2;
    public static final int STAGE_KILNING = 3;
    public static final int STAGE_OUTPUT = 4;

    public static final int TIME_STEEP = 3000;
    public static final int TIME_GERM = 8000;
    public static final int TIME_KILN = 2400;
    public static final int MAX_BATCH = 8;

    public static final int DATA_TEMP = 0;
    public static final int DATA_STAGE = 1;
    public static final int DATA_PROGRESS = 2;
    public static final int DATA_BURN = 3;
    public static final int DATA_BURN_TOTAL = 4;
    public static final int DATA_BATCH = 5;
    public static final int DATA_AMBIENT = 6;
    public static final int DATA_MODE = 7;
    public static final int DATA_COUNT = 8;

    /**
     * Heat output 135 °C above ambient: even at the coldest ambient (-25 °C) the kiln can reach
     * the 110 °C target of the roasted mode. Heating stops at the selected mode's target anyway.
     */
    public static final ThermalProfile PROFILE = new ThermalProfile(135.0F, 0.04F, 0.0008F, 130.0F);

    private int stage = STAGE_IDLE;
    private int progress;
    private int batchSize;
    private MaltType mode = MaltType.PALE;

    public MalthouseBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MALTHOUSE, pos, state, SIZE);
    }

    @Override
    protected void emitBurningParticles(ServerLevel level, BlockPos pos, BlockState state) {
        if (level.getGameTime() % 8L != 0L) {
            return;
        }
        Direction facing = state.hasProperty(MachineBlock.FACING) ? state.getValue(MachineBlock.FACING) : Direction.NORTH;
        // wood smoke curling out of the pagoda cowl at the top of the kiln
        double[] chimney = rotateOffset(0.0, 0.0, facing);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5 + chimney[0], pos.getY() + 1.51, pos.getZ() + 0.5 + chimney[1],
                1, 0.03, 0.02, 0.03, 0.012);
    }

    @Override
    protected void tickMachine(ServerLevel level, BlockPos pos, BlockState state) {
        switch (stage) {
            case STAGE_IDLE -> {
                tickHeat(PROFILE, false);
                if (canStart()) {
                    int count = Math.min(MAX_BATCH, items.get(SLOT_BARLEY).getCount());
                    items.get(SLOT_BARLEY).shrink(count);
                    items.get(SLOT_WATER).shrink(1);
                    addToSlot(SLOT_BUCKET_OUT, new ItemStack(Items.BUCKET));
                    batchSize = count;
                    progress = 0;
                    stage = STAGE_STEEPING;
                    setChanged();
                }
            }
            case STAGE_STEEPING -> {
                tickHeat(PROFILE, false);
                progress++;
                setChanged();
                if (progress >= TIME_STEEP) {
                    progress = 0;
                    stage = STAGE_GERMINATING;
                }
            }
            case STAGE_GERMINATING -> {
                tickHeat(PROFILE, false);
                progress++;
                setChanged();
                if (progress >= TIME_GERM) {
                    progress = 0;
                    stage = STAGE_KILNING;
                }
            }
            case STAGE_KILNING -> {
                tickHeat(PROFILE, temperature < mode.targetTemp);
                setChanged();
                if (temperature >= mode.minTemp && temperature <= mode.maxTemp) {
                    progress++;
                }
                if (progress >= mode.durationTicks) {
                    progress = 0;
                    stage = STAGE_OUTPUT;
                }
            }
            case STAGE_OUTPUT -> {
                tickHeat(PROFILE, false);
                ItemStack result = mode.maltStack(batchSize);
                if (batchSize > 0 && canAccept(SLOT_MALT, result)) {
                    addToSlot(SLOT_MALT, result);
                    batchSize = 0;
                    progress = 0;
                    stage = STAGE_IDLE;
                    setChanged();
                }
            }
            default -> {
            }
        }
    }

    private boolean canStart() {
        return items.get(SLOT_BARLEY).is(ModItems.BARLEY)
                && items.get(SLOT_WATER).is(Items.WATER_BUCKET)
                && canAccept(SLOT_BUCKET_OUT, new ItemStack(Items.BUCKET));
    }

    /** Cycles the kiln mode while idle; the mode is locked for the running batch. */
    public boolean cycleMode() {
        if (stage != STAGE_IDLE) {
            return false;
        }
        mode = mode.next();
        setChanged();
        return true;
    }

    public MaltType getMode() {
        return mode;
    }

    public void setModeForTest(MaltType mode) {
        this.mode = mode;
    }

    @Override
    public boolean isActive() {
        return stage == STAGE_STEEPING || stage == STAGE_GERMINATING || stage == STAGE_KILNING;
    }

    @Override
    protected int fuelSlot() {
        return SLOT_FUEL;
    }

    @Override
    protected boolean isOutputSlot(int slot) {
        return slot == SLOT_MALT || slot == SLOT_BUCKET_OUT;
    }

    @Override
    protected boolean isValidForSlot(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BARLEY -> stack.is(ModItems.BARLEY);
            case SLOT_WATER -> stack.is(Items.WATER_BUCKET);
            case SLOT_FUEL -> MachineFuels.isValidFuel(stack);
            default -> false;
        };
    }

    @Override
    public int getDataCount() {
        return DATA_COUNT;
    }

    @Override
    public int getData(int index) {
        return switch (index) {
            case DATA_TEMP -> tempTenths();
            case DATA_STAGE -> stage;
            case DATA_PROGRESS -> progressPermille();
            case DATA_BURN -> burnTime;
            case DATA_BURN_TOTAL -> burnTimeTotal;
            case DATA_BATCH -> batchSize;
            case DATA_AMBIENT -> ambientTenths();
            case DATA_MODE -> mode.ordinal();
            default -> 0;
        };
    }

    private int progressPermille() {
        return switch (stage) {
            case STAGE_STEEPING -> progress * 1000 / TIME_STEEP;
            case STAGE_GERMINATING -> progress * 1000 / TIME_GERM;
            case STAGE_KILNING -> progress * 1000 / mode.durationTicks;
            case STAGE_OUTPUT -> 1000;
            default -> 0;
        };
    }

    // Getters/setters for GameTests and screens.

    public int getStage() {
        return stage;
    }

    public int getProgress() {
        return progress;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setStageForTest(int stage, int progress, int batchSize) {
        this.stage = stage;
        this.progress = progress;
        this.batchSize = batchSize;
    }

    public void setBurnTimeForTest(int burnTime) {
        this.burnTime = burnTime;
        this.burnTimeTotal = burnTime;
    }

    public int getBurnTime() {
        return burnTime;
    }

    @Override
    protected void saveMachine(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("Stage", stage);
        tag.putInt("Progress", progress);
        tag.putInt("Batch", batchSize);
        tag.putString("Mode", mode.key);
    }

    @Override
    protected void loadMachine(CompoundTag tag, HolderLookup.Provider registries) {
        stage = tag.getInt("Stage");
        progress = tag.getInt("Progress");
        batchSize = tag.getInt("Batch");
        mode = MaltType.byName(tag.getString("Mode"));
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.pivomod.malthouse");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        ContainerData data = createData();
        return new MalthouseMenu(containerId, inventory, this, data);
    }
}
