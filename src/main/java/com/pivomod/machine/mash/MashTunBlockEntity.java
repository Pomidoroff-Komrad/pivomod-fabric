package com.pivomod.machine.mash;

import com.pivomod.component.WortData;
import com.pivomod.machine.MachineBlockEntity;
import com.pivomod.machine.MachineFuels;
import com.pivomod.machine.malthouse.MaltType;
import com.pivomod.registry.ModBlockEntities;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import com.pivomod.temp.ThermalProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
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
 * Mash tun: heat to 60 C, dough in with the mash paddle, saccharify at 62-67 C for 6000
 * conversion ticks, lauter for 1200 ticks, then output wort + spent grain.
 * Numbers: README.md
 */
public class MashTunBlockEntity extends MachineBlockEntity {
    public static final int SLOT_MALT = 0;
    public static final int SLOT_WATER = 1;
    public static final int SLOT_FUEL = 2;
    public static final int SLOT_BUCKET_OUT = 3;
    public static final int SLOT_WORT_OUT = 4;
    public static final int SLOT_SPENT_GRAIN_OUT = 5;
    public static final int SIZE = 6;

    public static final int STAGE_IDLE = 0;
    public static final int STAGE_HEATING = 1;
    public static final int STAGE_READY = 2;
    public static final int STAGE_MASHING = 3;
    public static final int STAGE_LAUTERING = 4;
    public static final int STAGE_OUTPUT = 5;

    public static final int TIME_MASH = 6000;
    public static final int TIME_LAUTER = 1200;

    public static final float STRIKE_TEMP = 60.0F;
    public static final float OPTIMAL_MIN = 62.0F;
    public static final float OPTIMAL_MAX = 67.0F;
    public static final float RANGE_MIN = 60.0F;
    public static final float RANGE_MAX = 70.0F;
    /** Thermostat set point: in the middle of the optimal 62-67 °C range. */
    public static final float HOLD_TEMP = 64.5F;

    public static final int DATA_TEMP = 0;
    public static final int DATA_STAGE = 1;
    public static final int DATA_PROGRESS = 2;
    public static final int DATA_BURN = 3;
    public static final int DATA_BURN_TOTAL = 4;
    public static final int DATA_AMBIENT = 5;
    public static final int DATA_COUNT = 6;

    /**
     * The thermostat only fuels the heater while the tun is below {@link #HOLD_TEMP}, so the
     * mash stays in the optimal range in any biome (ambient -25..55 °C) and does not burn fuel
     * while waiting for the paddle or holding temperature. 90 °C above ambient still lets the
     * coldest ambient (-25 °C) reach 64.5 °C.
     */
    public static final ThermalProfile PROFILE = new ThermalProfile(90.0F, 0.05F, 0.00003F, 100.0F);

    private int stage = STAGE_IDLE;
    private float conversion;
    private int lauterProgress;
    private MaltType grainType = MaltType.PALE;

    public MashTunBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MASH_TUN, pos, state, SIZE);
    }

    @Override
    protected void tickMachine(ServerLevel level, BlockPos pos, BlockState state) {
        switch (stage) {
            case STAGE_IDLE -> {
                tickHeat(PROFILE, false);
                if (canStart()) {
                    grainType = MaltType.byCrushed(items.get(SLOT_MALT));
                    items.get(SLOT_MALT).shrink(1);
                    items.get(SLOT_WATER).shrink(1);
                    addToSlot(SLOT_BUCKET_OUT, new ItemStack(Items.BUCKET));
                    conversion = 0.0F;
                    lauterProgress = 0;
                    stage = STAGE_HEATING;
                    setChanged();
                }
            }
            case STAGE_HEATING -> {
                tickHeat(PROFILE, temperature < HOLD_TEMP);
                setChanged();
                if (temperature >= STRIKE_TEMP) {
                    stage = STAGE_READY;
                    setChanged();
                }
            }
            case STAGE_READY -> {
                tickHeat(PROFILE, temperature < HOLD_TEMP);
                setChanged();
                if (temperature < STRIKE_TEMP) {
                    stage = STAGE_HEATING;
                    setChanged();
                }
            }
            case STAGE_MASHING -> {
                tickHeat(PROFILE, temperature < HOLD_TEMP);
                conversion = Math.min(TIME_MASH, conversion + conversionRate(temperature));
                setChanged();
                if (conversion >= TIME_MASH) {
                    stage = STAGE_LAUTERING;
                    lauterProgress = 0;
                    setChanged();
                }
            }
            case STAGE_LAUTERING -> {
                tickHeat(PROFILE, false);
                lauterProgress++;
                setChanged();
                if (lauterProgress >= TIME_LAUTER) {
                    stage = STAGE_OUTPUT;
                    setChanged();
                }
            }
            case STAGE_OUTPUT -> {
                tickHeat(PROFILE, false);
                ItemStack wort = new ItemStack(ModItems.WORT_BUCKET);
                wort.set(ModComponents.WORT_DATA, WortData.of(grainType.grainId(), 1));
                ItemStack spentGrain = new ItemStack(ModItems.SPENT_GRAIN, 2);
                if (canAccept(SLOT_WORT_OUT, wort) && canAccept(SLOT_SPENT_GRAIN_OUT, spentGrain)) {
                    addToSlot(SLOT_WORT_OUT, wort);
                    addToSlot(SLOT_SPENT_GRAIN_OUT, spentGrain);
                    conversion = 0.0F;
                    lauterProgress = 0;
                    stage = STAGE_IDLE;
                    setChanged();
                }
            }
            default -> {
            }
        }
    }

    /** Conversion speed (ticks of mash progress per game tick) at the given temperature. */
    public static float conversionRate(float temp) {
        if (temp >= OPTIMAL_MIN && temp <= OPTIMAL_MAX) {
            return 1.0F;
        }
        if ((temp >= RANGE_MIN && temp < OPTIMAL_MIN) || (temp > OPTIMAL_MAX && temp <= RANGE_MAX)) {
            return 0.5F;
        }
        return 0.0F;
    }

    private boolean canStart() {
        return MaltType.byCrushed(items.get(SLOT_MALT)) != null
                && items.get(SLOT_WATER).is(Items.WATER_BUCKET)
                && canAccept(SLOT_BUCKET_OUT, new ItemStack(Items.BUCKET));
    }

    /** Called by the mash paddle: starts saccharification when the mash is ready at 60+ C. */
    public boolean doughIn() {
        if (stage != STAGE_READY) {
            return false;
        }
        stage = STAGE_MASHING;
        conversion = 0.0F;
        setChanged();
        return true;
    }

    @Override
    public boolean isActive() {
        return stage == STAGE_HEATING || stage == STAGE_MASHING || stage == STAGE_LAUTERING;
    }

    @Override
    protected int fuelSlot() {
        return SLOT_FUEL;
    }

    @Override
    protected boolean isOutputSlot(int slot) {
        return slot == SLOT_BUCKET_OUT || slot == SLOT_WORT_OUT || slot == SLOT_SPENT_GRAIN_OUT;
    }

    @Override
    protected boolean isValidForSlot(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_MALT -> MaltType.byCrushed(stack) != null;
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
            case DATA_AMBIENT -> ambientTenths();
            default -> 0;
        };
    }

    private int progressPermille() {
        return switch (stage) {
            case STAGE_HEATING -> (int) (Mth.clamp(temperature / STRIKE_TEMP, 0.0F, 1.0F) * 1000.0F);
            case STAGE_READY, STAGE_OUTPUT -> 1000;
            case STAGE_MASHING -> (int) (conversion * 1000.0F / TIME_MASH);
            case STAGE_LAUTERING -> lauterProgress * 1000 / TIME_LAUTER;
            default -> 0;
        };
    }

    public int getStage() {
        return stage;
    }

    public float getConversion() {
        return conversion;
    }

    public int getLauterProgress() {
        return lauterProgress;
    }

    public int getBurnTime() {
        return burnTime;
    }

    public void setStageForTest(int stage, float conversion, int lauterProgress) {
        this.stage = stage;
        this.conversion = conversion;
        this.lauterProgress = lauterProgress;
    }

    public void setBurnTimeForTest(int burnTime) {
        this.burnTime = burnTime;
        this.burnTimeTotal = burnTime;
    }

    public MaltType getGrainType() {
        return grainType;
    }

    public void setGrainTypeForTest(MaltType grainType) {
        this.grainType = grainType;
    }

    @Override
    protected void saveMachine(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("Stage", stage);
        tag.putFloat("Conversion", conversion);
        tag.putInt("LauterProgress", lauterProgress);
        tag.putString("Grain", grainType.key);
    }

    @Override
    protected void loadMachine(CompoundTag tag, HolderLookup.Provider registries) {
        stage = tag.getInt("Stage");
        conversion = tag.getFloat("Conversion");
        lauterProgress = tag.getInt("LauterProgress");
        grainType = MaltType.byName(tag.getString("Grain"));
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.pivomod.mash_tun");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new MashTunMenu(containerId, inventory, this, createData());
    }
}
