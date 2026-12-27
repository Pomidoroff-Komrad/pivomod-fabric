package com.pivomod.machine.fermenter;

import com.pivomod.component.GreenBeerData;
import com.pivomod.component.HoppedWortData;
import com.pivomod.machine.MachineBlockEntity;
import com.pivomod.registry.ModBlockEntities;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fermenter: 2.5 game days of fermentation at 18-22 C (half speed at 16-18 / 22-25 C).
 * The vessel warms itself by +3.5 C while fermenting. Over 30 C for 2000 ticks in a row
 * spoils the batch. Harvested yeast comes back.
 * Numbers: README.md
 */
public class FermenterBlockEntity extends MachineBlockEntity {
    public static final int SLOT_WORT_IN = 0;
    public static final int SLOT_YEAST = 1;
    public static final int SLOT_BUCKET_OUT = 2;
    public static final int SLOT_GREEN_BEER_OUT = 3;
    public static final int SLOT_YEAST_OUT = 4;
    public static final int SIZE = 5;

    public static final int STAGE_IDLE = 0;
    public static final int STAGE_FERMENTING = 1;
    public static final int STAGE_OUTPUT = 2;

    public static final int FERMENT_TIME = 60000;
    public static final int OVERHEAT_TICKS = 2000;
    public static final float FERMENT_HEAT = 3.5F;
    public static final float OPTIMAL_MIN = 18.0F;
    public static final float OPTIMAL_MAX = 22.0F;
    public static final float RANGE_MIN = 16.0F;
    public static final float RANGE_MAX = 25.0F;
    public static final float OVERHEAT_TEMP = 30.0F;

    public static final int DATA_TEMP = 0;
    public static final int DATA_STAGE = 1;
    public static final int DATA_PROGRESS = 2;
    public static final int DATA_AMBIENT = 3;
    public static final int DATA_OVERHEAT = 4;
    public static final int DATA_COUNT = 5;

    private int stage = STAGE_IDLE;
    private float progress;
    private int spoilTicks;
    private boolean spoiled;
    private HoppedWortData batch = HoppedWortData.EMPTY;

    public FermenterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FERMENTER, pos, state, SIZE);
    }

    @Override
    protected void tickMachine(ServerLevel level, BlockPos pos, BlockState state) {
        // lit=true while fermenting: drives the bubbling sight-glass model variant
        setLit(stage == STAGE_FERMENTING);
        switch (stage) {
            case STAGE_IDLE -> {
                if (canStart()) {
                    batch = items.get(SLOT_WORT_IN).getOrDefault(ModComponents.HOPPED_WORT_DATA, HoppedWortData.EMPTY);
                    items.get(SLOT_WORT_IN).shrink(1);
                    items.get(SLOT_YEAST).shrink(1);
                    addToSlot(SLOT_BUCKET_OUT, new ItemStack(Items.BUCKET));
                    progress = 0.0F;
                    spoilTicks = 0;
                    spoiled = false;
                    stage = STAGE_FERMENTING;
                    setChanged();
                }
            }
            case STAGE_FERMENTING -> {
                float temp = currentTemperature();
                if (temp > OVERHEAT_TEMP) {
                    spoilTicks++;
                    if (spoilTicks >= OVERHEAT_TICKS) {
                        spoiled = true;
                    }
                } else {
                    spoilTicks = 0;
                }
                float rate = fermentationRate(temp);
                if (rate > 0.0F) {
                    progress = Math.min(FERMENT_TIME, progress + rate);
                }
                setChanged();
                if (progress >= FERMENT_TIME) {
                    stage = STAGE_OUTPUT;
                    setChanged();
                }
            }
            case STAGE_OUTPUT -> {
                ItemStack green = new ItemStack(ModItems.GREEN_BEER_BUCKET);
                green.set(ModComponents.GREEN_BEER_DATA, new GreenBeerData(batch, spoiled));
                ItemStack yeast = new ItemStack(ModItems.ALE_YEAST);
                if (canAccept(SLOT_GREEN_BEER_OUT, green) && canAccept(SLOT_YEAST_OUT, yeast)) {
                    addToSlot(SLOT_GREEN_BEER_OUT, green);
                    addToSlot(SLOT_YEAST_OUT, yeast);
                    batch = HoppedWortData.EMPTY;
                    progress = 0.0F;
                    spoilTicks = 0;
                    spoiled = false;
                    stage = STAGE_IDLE;
                    setChanged();
                }
            }
            default -> {
            }
        }
    }

    /** Fermentation speed at the given vessel temperature: 1.0, 0.5 or 0.0. */
    public static float fermentationRate(float temp) {
        if (temp >= OPTIMAL_MIN && temp <= OPTIMAL_MAX) {
            return 1.0F;
        }
        if ((temp >= RANGE_MIN && temp < OPTIMAL_MIN) || (temp > OPTIMAL_MAX && temp <= RANGE_MAX)) {
            return 0.5F;
        }
        return 0.0F;
    }

    /** Vessel temperature: ambient plus self-heating while fermenting. */
    public float currentTemperature() {
        return ambient + (stage == STAGE_FERMENTING ? FERMENT_HEAT : 0.0F);
    }

    private boolean canStart() {
        return items.get(SLOT_WORT_IN).is(ModItems.COOLED_WORT_BUCKET)
                && items.get(SLOT_YEAST).is(ModItems.ALE_YEAST)
                && canAccept(SLOT_BUCKET_OUT, new ItemStack(Items.BUCKET));
    }

    @Override
    public boolean isActive() {
        return stage == STAGE_FERMENTING;
    }

    @Override
    protected boolean isOutputSlot(int slot) {
        return slot == SLOT_BUCKET_OUT || slot == SLOT_GREEN_BEER_OUT || slot == SLOT_YEAST_OUT;
    }

    @Override
    protected boolean isValidForSlot(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_WORT_IN -> stack.is(ModItems.COOLED_WORT_BUCKET);
            case SLOT_YEAST -> stack.is(ModItems.ALE_YEAST);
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
            case DATA_TEMP -> Math.round(currentTemperature() * 10.0F);
            case DATA_STAGE -> stage;
            case DATA_PROGRESS -> (int) (progress * 1000.0F / FERMENT_TIME);
            case DATA_AMBIENT -> ambientTenths();
            case DATA_OVERHEAT -> spoiled ? 1000 : spoilTicks * 1000 / OVERHEAT_TICKS;
            default -> 0;
        };
    }

    public int getStage() {
        return stage;
    }

    public float getProgress() {
        return progress;
    }

    public boolean isSpoiled() {
        return spoiled;
    }

    public int getSpoilTicks() {
        return spoilTicks;
    }

    public HoppedWortData getBatch() {
        return batch;
    }

    public void setStageForTest(int stage, float progress, int spoilTicks, boolean spoiled, HoppedWortData batch) {
        this.stage = stage;
        this.progress = progress;
        this.spoilTicks = spoilTicks;
        this.spoiled = spoiled;
        this.batch = batch;
    }

    /** Test hook: use {@link #lockAmbientForTest(float)} instead to keep the value pinned. */
    @Deprecated
    public void setAmbientForTest(float ambient) {
        lockAmbientForTest(ambient);
    }

    @Override
    protected void saveMachine(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("Stage", stage);
        tag.putFloat("Progress", progress);
        tag.putInt("SpoilTicks", spoilTicks);
        tag.putBoolean("Spoiled", spoiled);
        HoppedWortData.CODEC.encodeStart(NbtOps.INSTANCE, batch)
                .resultOrPartial(error -> {
                })
                .ifPresent(t -> tag.put("Batch", t));
    }

    @Override
    protected void loadMachine(CompoundTag tag, HolderLookup.Provider registries) {
        stage = tag.getInt("Stage");
        progress = tag.getFloat("Progress");
        spoilTicks = tag.getInt("SpoilTicks");
        spoiled = tag.getBoolean("Spoiled");
        Tag batchTag = tag.get("Batch");
        if (batchTag != null) {
            batch = HoppedWortData.CODEC.parse(NbtOps.INSTANCE, batchTag).result().orElse(HoppedWortData.EMPTY);
        } else {
            batch = HoppedWortData.EMPTY;
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.pivomod.fermenter");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new FermenterMenu(containerId, inventory, this, createData());
    }
}
