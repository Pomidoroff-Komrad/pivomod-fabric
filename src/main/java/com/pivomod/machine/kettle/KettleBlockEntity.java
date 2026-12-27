package com.pivomod.machine.kettle;

import com.pivomod.beer.BeerSpices;
import com.pivomod.beer.BeerStyles;
import com.pivomod.component.HoppedWortData;
import com.pivomod.component.WortData;
import com.pivomod.machine.MachineBlock;
import com.pivomod.machine.MachineBlockEntity;
import com.pivomod.machine.MachineFuels;
import com.pivomod.machine.malthouse.MaltType;
import com.pivomod.registry.ModBlockEntities;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import com.pivomod.temp.ThermalProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Brew kettle: heat wort to a boil, boil for 6000 ticks and cool to 28 C or below.
 * Hops are optional: one hop cone added before 80% of the boil gives bitterness,
 * a second one added at 80% or later gives aroma. One pinch of any spice is optional
 * too and changes the colour and name of the finished beer.
 * Numbers: README.md
 */
public class KettleBlockEntity extends MachineBlockEntity {
    public static final int SLOT_WORT_IN = 0;
    public static final int SLOT_HOPS = 1;
    public static final int SLOT_SPICES = 2;
    public static final int SLOT_FUEL = 3;
    public static final int SLOT_BUCKET_OUT = 4;
    public static final int SLOT_COOLED_OUT = 5;
    public static final int SIZE = 6;

    public static final int STAGE_IDLE = 0;
    public static final int STAGE_HEATING = 1;
    public static final int STAGE_BOILING = 2;
    public static final int STAGE_COOLING = 3;

    public static final int BOIL_TIME = 6000;
    public static final int LATE_HOP_TICK = 4800;
    public static final float BOIL_START_TEMP = 98.0F;
    public static final float BOIL_KEEP_TEMP = 96.0F;
    public static final float PITCH_TEMP = 28.0F;
    public static final float MAX_TEMP = 100.0F;
    public static final int MAX_HOPS = 3;

    public static final int DATA_TEMP = 0;
    public static final int DATA_STAGE = 1;
    public static final int DATA_PROGRESS = 2;
    public static final int DATA_BURN = 3;
    public static final int DATA_BURN_TOTAL = 4;
    public static final int DATA_AMBIENT = 5;
    public static final int DATA_HOPS = 6;
    public static final int DATA_SPICE = 7;
    public static final int DATA_GRAIN = 8;
    public static final int DATA_COUNT = 9;

    public static final ThermalProfile PROFILE = new ThermalProfile(200.0F, 0.08F, 0.0009F, MAX_TEMP);

    private int stage = STAGE_IDLE;
    private int progress;
    private boolean lateHopDone;
    private HoppedWortData batch = HoppedWortData.EMPTY;

    public KettleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.KETTLE, pos, state, SIZE);
    }

    @Override
    protected void emitBurningParticles(ServerLevel level, BlockPos pos, BlockState state) {
        long time = level.getGameTime();
        Direction facing = state.hasProperty(MachineBlock.FACING) ? state.getValue(MachineBlock.FACING) : Direction.NORTH;
        // steam puffing out of the central copper stack flaring at the top of the kettle
        if (time % 6L == 0L) {
            double[] chimney = rotateOffset(0.0, 0.0, facing);
            level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5 + chimney[0], pos.getY() + 1.66, pos.getZ() + 0.5 + chimney[1],
                    1, 0.03, 0.02, 0.03, 0.008);
        }
        // smoke and the odd spark escaping the cast-iron fire door of the furnace
        if (time % 5L == 0L) {
            double[] door = rotateOffset(0.0, -0.49, facing);
            level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5 + door[0], pos.getY() + 0.25, pos.getZ() + 0.5 + door[1],
                    1, 0.1, 0.04, 0.1, 0.003);
            if (time % 15L == 0L) {
                level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5 + door[0], pos.getY() + 0.22, pos.getZ() + 0.5 + door[1],
                        1, 0.14, 0.03, 0.14, 0.002);
            }
        }
    }

    @Override
    protected void tickMachine(ServerLevel level, BlockPos pos, BlockState state) {
        switch (stage) {
            case STAGE_IDLE -> {
                tickHeat(PROFILE, false);
                if (canStart()) {
                    WortData wort = items.get(SLOT_WORT_IN).getOrDefault(ModComponents.WORT_DATA, WortData.EMPTY);
                    batch = HoppedWortData.fromWort(wort);
                    items.get(SLOT_WORT_IN).shrink(1);
                    addToSlot(SLOT_BUCKET_OUT, new ItemStack(Items.BUCKET));
                    progress = 0;
                    lateHopDone = false;
                    stage = STAGE_HEATING;
                    setChanged();
                }
            }
            case STAGE_HEATING -> {
                // Hops and spices are optional; heat the wort even when the additions are empty.
                tickHeat(PROFILE, temperature < BOIL_START_TEMP);
                setChanged();
                if (temperature >= BOIL_START_TEMP) {
                    takeEarlyHops();
                    stage = STAGE_BOILING;
                    progress = 0;
                    lateHopDone = false;
                    setChanged();
                }
            }
            case STAGE_BOILING -> {
                tickHeat(PROFILE, true);
                takeSpiceIfNeeded();
                // Before the late window hops added to the slot become bittering hops,
                // keeping one cone back for the aroma addition at 80%.
                if (progress < LATE_HOP_TICK) {
                    takeEarlyHops();
                }
                if (temperature >= BOIL_KEEP_TEMP) {
                    progress++;
                    if (progress >= LATE_HOP_TICK && !lateHopDone) {
                        if (takeLateHop()) {
                            lateHopDone = true;
                        }
                    }
                    if (progress >= BOIL_TIME) {
                        progress = 0;
                        stage = STAGE_COOLING;
                    }
                    setChanged();
                }
            }
            case STAGE_COOLING -> {
                tickHeat(PROFILE, false);
                setChanged();
                if (temperature <= PITCH_TEMP) {
                    ItemStack out = new ItemStack(ModItems.COOLED_WORT_BUCKET);
                    out.set(ModComponents.HOPPED_WORT_DATA, batch);
                    if (canAccept(SLOT_COOLED_OUT, out)) {
                        addToSlot(SLOT_COOLED_OUT, out);
                        batch = HoppedWortData.EMPTY;
                        lateHopDone = false;
                        stage = STAGE_IDLE;
                        setChanged();
                    }
                }
            }
            default -> {
            }
        }
    }

    private boolean canStart() {
        return items.get(SLOT_WORT_IN).is(ModItems.WORT_BUCKET)
                && canAccept(SLOT_BUCKET_OUT, new ItemStack(Items.BUCKET));
    }

    /**
     * Consumes bittering (early) hops: 3+ cones in the slot mean two bittering hops and one
     * reserved aroma hop; otherwise one bittering hop is taken and the second cone waits for 80%.
     */
    private void takeEarlyHops() {
        if (!items.get(SLOT_HOPS).is(ModItems.HOPS)) {
            return;
        }
        int count = items.get(SLOT_HOPS).getCount();
        int early = batch.totalEarlyHops();
        if (early >= 2 || count <= 0) {
            return;
        }
        int take;
        if (early == 0) {
            take = count >= 3 ? 2 : 1;
        } else {
            take = count >= 2 ? 1 : 0;
        }
        take = Math.min(take, 2 - early);
        if (take <= 0) {
            return;
        }
        items.get(SLOT_HOPS).shrink(take);
        for (int i = 0; i < take; i++) {
            batch = batch.withEarlyHop(BeerStyles.HOP_HOPS, 1);
        }
        setChanged();
    }

    /** Consumes one hop cone as the aroma (late) addition, if none was recorded yet. */
    private boolean takeLateHop() {
        if (batch.totalLateHops() > 0 || !items.get(SLOT_HOPS).is(ModItems.HOPS)) {
            return false;
        }
        items.get(SLOT_HOPS).shrink(1);
        batch = batch.withLateHop(BeerStyles.HOP_HOPS, 1);
        setChanged();
        return true;
    }

    /** Consumes one pinch of the spice in the spice slot, if the batch has no spice yet. */
    private void takeSpiceIfNeeded() {
        if (batch.totalSpices() > 0) {
            return;
        }
        BeerSpices.Spice spice = BeerSpices.byStack(items.get(SLOT_SPICES));
        if (spice == null) {
            return;
        }
        items.get(SLOT_SPICES).shrink(1);
        batch = batch.withSpice(spice.id(), 1);
        setChanged();
    }

    @Override
    public boolean isActive() {
        return stage != STAGE_IDLE;
    }

    @Override
    protected int fuelSlot() {
        return SLOT_FUEL;
    }

    @Override
    protected boolean isOutputSlot(int slot) {
        return slot == SLOT_BUCKET_OUT || slot == SLOT_COOLED_OUT;
    }

    @Override
    protected boolean isValidForSlot(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_WORT_IN -> stack.is(ModItems.WORT_BUCKET);
            case SLOT_HOPS -> stack.is(ModItems.HOPS);
            case SLOT_SPICES -> BeerSpices.isSpice(stack);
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
            case DATA_AMBIENT -> ambientTenths();
            case DATA_HOPS -> batch.totalEarlyHops() + batch.totalLateHops();
            case DATA_SPICE -> BeerSpices.indexOf(batch.primarySpice());
            case DATA_GRAIN -> grainIndex();
            default -> 0;
        };
    }

    private int grainIndex() {
        for (var grain : batch.grains().keySet()) {
            MaltType type = MaltType.byGrainId(grain);
            if (type != null) {
                return type.ordinal() + 1;
            }
        }
        return 0;
    }

    public static MaltType grainFromIndex(int index) {
        MaltType[] values = MaltType.values();
        return index >= 1 && index <= values.length ? values[index - 1] : null;
    }

    private int progressPermille() {
        return switch (stage) {
            case STAGE_HEATING -> (int) (Mth.clamp(temperature / BOIL_START_TEMP, 0.0F, 1.0F) * 1000.0F);
            case STAGE_BOILING -> progress * 1000 / BOIL_TIME;
            case STAGE_COOLING -> (int) (Mth.clamp((MAX_TEMP - temperature) / (MAX_TEMP - PITCH_TEMP), 0.0F, 1.0F) * 1000.0F);
            default -> 0;
        };
    }

    public int getStage() {
        return stage;
    }

    public int getProgress() {
        return progress;
    }

    public boolean isLateHopDone() {
        return lateHopDone;
    }

    public HoppedWortData getBatch() {
        return batch;
    }

    public int getBurnTime() {
        return burnTime;
    }

    public void setStageForTest(int stage, int progress, boolean lateHopDone, HoppedWortData batch) {
        this.stage = stage;
        this.progress = progress;
        this.lateHopDone = lateHopDone;
        this.batch = batch;
    }

    public void setBurnTimeForTest(int burnTime) {
        this.burnTime = burnTime;
        this.burnTimeTotal = burnTime;
    }

    @Override
    protected void saveMachine(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("Stage", stage);
        tag.putInt("Progress", progress);
        tag.putBoolean("LateHopDone", lateHopDone);
        HoppedWortData.CODEC.encodeStart(NbtOps.INSTANCE, batch)
                .resultOrPartial(error -> {
                })
                .ifPresent(t -> tag.put("Batch", t));
    }

    @Override
    protected void loadMachine(CompoundTag tag, HolderLookup.Provider registries) {
        stage = tag.getInt("Stage");
        progress = tag.getInt("Progress");
        lateHopDone = tag.getBoolean("LateHopDone");
        Tag batchTag = tag.get("Batch");
        if (batchTag != null) {
            batch = HoppedWortData.CODEC.parse(NbtOps.INSTANCE, batchTag).result().orElse(HoppedWortData.EMPTY);
        } else {
            batch = HoppedWortData.EMPTY;
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.pivomod.kettle");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new KettleMenu(containerId, inventory, this, createData());
    }
}
