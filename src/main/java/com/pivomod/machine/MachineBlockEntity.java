package com.pivomod.machine;

import com.pivomod.temp.TemperatureSystem;
import com.pivomod.temp.ThermalProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.NonNullList;
import org.jetbrains.annotations.Nullable;

/**
 * Shared behaviour of all machines: slots, temperature, fuel, chunk ticket and menu data.
 * Subclasses implement the process itself (tickMachine), slot rules and menu data indices.
 */
public abstract class MachineBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    protected final NonNullList<ItemStack> items;
    protected float temperature;
    protected float ambient = 15.0F;
    protected int burnTime;
    protected int burnTimeTotal;
    private int ambientTimer;
    private boolean ambientLocked;
    private boolean ticketHeld;
    private boolean partsChecked;
    private int[] allSlots;

    protected MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slotCount) {
        super(type, pos, state);
        this.items = NonNullList.withSize(slotCount, ItemStack.EMPTY);
    }

    // ------------------------------------------------------------------ ticking

    /** Called every game tick on the server. */
    public final void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        if (!partsChecked) {
            partsChecked = true;
            // Grows the footprint of an old single-block machine loaded from an earlier save.
            if (state.getBlock() instanceof MachineBlock machine && machine.isController(state)) {
                machine.ensureParts(level, pos, state);
            }
        }
        if (!ambientLocked && --ambientTimer <= 0) {
            // Own block excluded: the machine's fire is modelled by heatDelta, not by ambient.
            ambient = TemperatureSystem.machineAmbient(level, pos);
            ambientTimer = 20;
        }
        tickMachine(level, pos, state);
        setWorking(isActive());
        updateTicket(level);
    }

    /** Test hook: pins the ambient temperature so that thermal behaviour is deterministic. */
    public void lockAmbientForTest(float fixedAmbient) {
        this.ambient = fixedAmbient;
        this.ambientLocked = true;
    }

    /** The process logic of a concrete machine. */
    protected abstract void tickMachine(ServerLevel level, BlockPos pos, BlockState state);

    /** True while the machine has work in progress that requires ticking (chunk ticket). */
    public abstract boolean isActive();

    private void updateTicket(ServerLevel level) {
        boolean active = isActive();
        if (active && !ticketHeld) {
            MachineChunkLoader.acquire(level, worldPosition);
            ticketHeld = true;
        } else if (!active && ticketHeld) {
            MachineChunkLoader.release(level, worldPosition);
            ticketHeld = false;
        }
    }

    /** Releases the chunk ticket, if held. Called when the block is removed or the BE unloads. */
    public void releaseTicket() {
        if (ticketHeld && level instanceof ServerLevel serverLevel) {
            MachineChunkLoader.release(serverLevel, worldPosition);
        }
        ticketHeld = false;
    }

    @Override
    public void setRemoved() {
        releaseTicket();
        super.setRemoved();
    }

    // ------------------------------------------------------------------ heat and fuel

    /** Slot index of the fuel slot, or -1 if the machine has no heater. */
    protected int fuelSlot() {
        return -1;
    }

    protected void refuel() {
        int slot = fuelSlot();
        if (slot < 0) {
            return;
        }
        ItemStack fuel = items.get(slot);
        int ticks = MachineFuels.burnTicks(fuel);
        if (ticks > 0) {
            burnTime = burnTimeTotal = ticks;
            fuel.shrink(1);
            setChanged();
        }
    }

    /**
     * Advances the thermal model by one tick. When {@code heatWanted} is true the machine
     * burns fuel (refuelling from the fuel slot) and heats towards ambient + heatDelta;
     * otherwise it cools towards ambient.
     */
    protected void tickHeat(ThermalProfile profile, boolean heatWanted) {
        boolean burning = false;
        if (heatWanted) {
            if (burnTime <= 0) {
                refuel();
            }
            if (burnTime > 0) {
                burnTime--;
                burning = true;
                if (burnTime == 0) {
                    burnTimeTotal = 0;
                }
            }
        }
        setLit(burning);
        if (burning && level instanceof ServerLevel serverLevel) {
            emitBurningParticles(serverLevel, worldPosition, getBlockState());
        }

        float target = burning ? ambient + profile.heatDelta() : ambient;
        if (temperature < target) {
            temperature = Math.min(target, temperature + profile.heatSpeed());
        } else {
            temperature -= (temperature - ambient) * profile.cooling();
            if (temperature < ambient) {
                temperature = ambient;
            }
        }
        temperature = Mth.clamp(temperature, -30.0F, profile.maxTemp());
    }

    /**
     * Called every tick while the heater burns. Machines with a fire door or a chimney emit
     * smoke, steam and embers here (server side, so every player nearby sees them).
     */
    protected void emitBurningParticles(ServerLevel level, BlockPos pos, BlockState state) {
    }

    /**
     * Rotates a model-space offset (x east, z south, model front facing north) into world
     * space for the machine's current facing, matching the blockstate y rotations.
     */
    protected static double[] rotateOffset(double lx, double lz, Direction facing) {
        return switch (facing) {
            case EAST -> new double[]{-lz, lx};
            case SOUTH -> new double[]{-lx, -lz};
            case WEST -> new double[]{lz, -lx};
            default -> new double[]{lx, lz};
        };
    }

    protected void setLit(boolean lit) {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        if (state.hasProperty(MachineBlock.LIT) && state.getValue(MachineBlock.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(MachineBlock.LIT, lit), Block.UPDATE_ALL);
        }
    }

    /**
     * Mirrors {@link #isActive()} into the block state so the in-world machine model can switch
     * to its animated working variant while a process is running (and back to idle after).
     */
    protected void setWorking(boolean working) {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        if (state.hasProperty(MachineBlock.WORKING) && state.getValue(MachineBlock.WORKING) != working) {
            level.setBlock(worldPosition, state.setValue(MachineBlock.WORKING, working), Block.UPDATE_ALL);
        }
    }

    /** Sets temperature directly (used by GameTests). */
    public void setTemperature(float temperature) {
        this.temperature = temperature;
    }

    public float getTemperature() {
        return temperature;
    }

    public float getAmbient() {
        return ambient;
    }

    public int tempTenths() {
        return Math.round(temperature * 10.0F);
    }

    public int ambientTenths() {
        return Math.round(ambient * 10.0F);
    }

    // ------------------------------------------------------------------ slot rules

    /** True if the slot only accepts output items and cannot be filled by players/hoppers. */
    protected abstract boolean isOutputSlot(int slot);

    /** Slot filter for manual insertion / hoppers. */
    protected abstract boolean isValidForSlot(int slot, ItemStack stack);

    protected boolean canAccept(int slot, ItemStack incoming) {
        return canAccept(items.get(slot), incoming);
    }

    public static boolean canAccept(ItemStack existing, ItemStack incoming) {
        if (incoming.isEmpty()) {
            return true;
        }
        if (existing.isEmpty()) {
            return incoming.getCount() <= incoming.getMaxStackSize();
        }
        if (!ItemStack.isSameItemSameComponents(existing, incoming)) {
            return false;
        }
        return existing.getCount() + incoming.getCount() <= existing.getMaxStackSize();
    }

    protected void addToSlot(int slot, ItemStack incoming) {
        ItemStack existing = items.get(slot);
        if (existing.isEmpty()) {
            items.set(slot, incoming.copy());
        } else {
            existing.grow(incoming.getCount());
        }
        setChanged();
    }

    // ------------------------------------------------------------------ menu data

    public abstract int getDataCount();

    /** Returns the value of a synced menu field. See README.md */
    public abstract int getData(int index);

    public ContainerData createData() {
        return new ContainerData() {
            @Override
            public int getCount() {
                return getDataCount();
            }

            @Override
            public int get(int index) {
                return getData(index);
            }

            @Override
            public void set(int index, int value) {
                // All fields are server-authoritative.
            }
        };
    }

    @Override
    public abstract Component getDisplayName();

    // ------------------------------------------------------------------ persistence

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putFloat("Temperature", temperature);
        tag.putInt("BurnTime", burnTime);
        tag.putInt("BurnTimeTotal", burnTimeTotal);
        saveMachine(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, items, registries);
        temperature = tag.getFloat("Temperature");
        burnTime = tag.getInt("BurnTime");
        burnTimeTotal = tag.getInt("BurnTimeTotal");
        loadMachine(tag, registries);
    }

    protected abstract void saveMachine(CompoundTag tag, HolderLookup.Provider registries);

    protected abstract void loadMachine(CompoundTag tag, HolderLookup.Provider registries);

    // ------------------------------------------------------------------ Container / WorldlyContainer

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
        if (!removed.isEmpty()) {
            setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (!stack.isEmpty() && stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return !isOutputSlot(slot) && isValidForSlot(slot, stack);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (allSlots == null) {
            allSlots = new int[items.size()];
            for (int i = 0; i < allSlots.length; i++) {
                allSlots[i] = i;
            }
        }
        return allSlots;
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        return canPlaceItem(index, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return isOutputSlot(index);
    }
}
