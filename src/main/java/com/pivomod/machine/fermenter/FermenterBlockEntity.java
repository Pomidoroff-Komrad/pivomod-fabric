package com.pivomod.machine.fermenter;

import com.pivomod.beer.BeerSpices;
import com.pivomod.beer.BeerStyle;
import com.pivomod.beer.BeerStyles;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** The server starts a batch only on a menu button click and locks its mode until output. */
public class FermenterBlockEntity extends MachineBlockEntity {
    public static final int SLOT_BOTTOM = 0;
    public static final int SLOT_TOP = 1;
    public static final int SLOT_BUCKET_OUT = 2;
    public static final int SLOT_GREEN_BEER_OUT = 3;
    public static final int SLOT_YEAST_OUT = 4;
    public static final int SLOT_JUICE = 5;
    public static final int SIZE = 6;

    public static final int STAGE_IDLE = 0;
    public static final int STAGE_FERMENTING = 1;
    public static final int STAGE_OUTPUT = 2;

    public static final float FERMENT_HEAT = 3.5F;
    public static final int OVERHEAT_TICKS = 2000;
    public static final float OVERHEAT_TEMP = 30.0F;

    public static final int DATA_TEMP = 0;
    public static final int DATA_STAGE = 1;
    public static final int DATA_PROGRESS = 2;
    public static final int DATA_AMBIENT = 3;
    public static final int DATA_MODE = 4;
    public static final int DATA_CAN_START = 5;
    public static final int DATA_PREVIEW_STYLE = 6;
    public static final int DATA_PREVIEW_SPICE = 7;
    public static final int DATA_OVERHEAT = 8;
    public static final int DATA_COUNT = 9;

    private Fermentation mode = Fermentation.TOP;

    private int stage = STAGE_IDLE;
    private float progress;
    private int spoilTicks;
    private boolean spoiled;
    private boolean orangeJuice;
    private HoppedWortData batch = HoppedWortData.EMPTY;

    public FermenterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FERMENTER, pos, state, SIZE);
    }

    @Override
    protected void tickMachine(ServerLevel level, BlockPos pos, BlockState state) {
        // lit=true while fermenting: drives the bubbling sight-glass model variant
        setLit(stage == STAGE_FERMENTING);
        switch (stage) {
            case STAGE_FERMENTING -> {
                // Fermentation runs at a constant pace; temperature only matters if the vessel
                // overheats badly and spoils the batch.
                if (currentTemperature() > OVERHEAT_TEMP) {
                    spoilTicks++;
                    if (spoilTicks >= OVERHEAT_TICKS) {
                        spoiled = true;
                    }
                } else {
                    spoilTicks = 0;
                }
                progress = Math.min(mode.duration, progress + 1.0F);
                setChanged();
                if (progress >= mode.duration) {
                    stage = STAGE_OUTPUT;
                    setChanged();
                }
            }
            case STAGE_OUTPUT -> {
                ItemStack green = new ItemStack(ModItems.GREEN_BEER_BUCKET);
                green.set(ModComponents.GREEN_BEER_DATA, new GreenBeerData(batch, spoiled, mode == Fermentation.BOTTOM, orangeJuice));
                ItemStack yeast = new ItemStack(ModItems.ALE_YEAST);
                if (canAccept(SLOT_GREEN_BEER_OUT, green) && canAccept(SLOT_YEAST_OUT, yeast)) {
                    addToSlot(SLOT_GREEN_BEER_OUT, green);
                    addToSlot(SLOT_YEAST_OUT, yeast);
                    batch = HoppedWortData.EMPTY;
                    progress = 0.0F;
                    spoilTicks = 0;
                    spoiled = false;
                    orangeJuice = false;
                    stage = STAGE_IDLE;
                    setChanged();
                }
            }
            default -> {
            }
        }
    }

    /** Vessel temperature shown in the GUI and by the thermometer (ambient plus self-heating). */
    public float currentTemperature() {
        return ambient + (stage == STAGE_FERMENTING ? FERMENT_HEAT : 0.0F);
    }

    private boolean hasPair(int yeast, int wort) {
        return items.get(yeast).is(ModItems.ALE_YEAST) && items.get(wort).is(ModItems.COOLED_WORT_BUCKET);
    }

    private boolean canStart() {
        return stage == STAGE_IDLE && (hasPair(SLOT_TOP, SLOT_BOTTOM) || hasPair(SLOT_BOTTOM, SLOT_TOP))
                && canAccept(SLOT_BUCKET_OUT, new ItemStack(Items.BUCKET))
                && items.get(SLOT_GREEN_BEER_OUT).isEmpty()
                && canAccept(SLOT_YEAST_OUT, new ItemStack(ModItems.ALE_YEAST));
    }

    public boolean startBatch() {
        return startBatch(null);
    }

    public boolean startBatch(@Nullable Player player) {
        if (!(level instanceof ServerLevel) || !canStart()) return false;
        boolean bottom = items.get(SLOT_BOTTOM).is(ModItems.ALE_YEAST);
        mode = bottom ? Fermentation.BOTTOM : Fermentation.TOP;
        ItemStack wortStack = items.get(bottom ? SLOT_TOP : SLOT_BOTTOM);
        batch = wortStack.getOrDefault(ModComponents.HOPPED_WORT_DATA, HoppedWortData.EMPTY);
        // Orange juice is only used up when it actually turns this wort into Orange Beer;
        // otherwise the bottle stays in the Juice slot so the player keeps it.
        boolean wantsJuice = items.get(SLOT_JUICE).is(ModItems.ORANGE_JUICE);
        orangeJuice = wantsJuice && BeerStyles.resolve(batch, false, bottom, true) == BeerStyles.ORANGE_BEER;
        if (orangeJuice) {
            items.get(SLOT_JUICE).shrink(1);
            ItemStack empty = new ItemStack(ModItems.EMPTY_BOTTLE);
            if (player != null) {
                if (!player.getInventory().add(empty)) {
                    player.drop(empty, false);
                }
            } else if (level instanceof ServerLevel serverLevel) {
                net.minecraft.world.level.block.Block.popResource(serverLevel, worldPosition, empty);
            }
        }
        items.get(SLOT_TOP).shrink(1);
        items.get(SLOT_BOTTOM).shrink(1);
        addToSlot(SLOT_BUCKET_OUT, new ItemStack(Items.BUCKET));
        progress = 0.0F;
        spoilTicks = 0;
        spoiled = false;
        stage = STAGE_FERMENTING;
        setChanged();
        return true;
    }

    private int displayedMode() {
        if (stage != STAGE_IDLE) return mode == Fermentation.TOP ? 1 : 2;
        ItemStack top = items.get(SLOT_TOP);
        ItemStack bottom = items.get(SLOT_BOTTOM);
        if (top.isEmpty() && bottom.isEmpty()) return 0;
        return top.is(ModItems.ALE_YEAST) || bottom.is(ModItems.COOLED_WORT_BUCKET) ? 1 : 2;
    }

    /** Style that the current (or fermenting) batch will become, or {@code null}. */
    @Nullable
    private ResourceLocation previewStyleId() {
        HoppedWortData wort;
        boolean bottom;
        boolean juice;
        if (stage == STAGE_IDLE) {
            boolean alePair = hasPair(SLOT_TOP, SLOT_BOTTOM);
            boolean lagerPair = hasPair(SLOT_BOTTOM, SLOT_TOP);
            if (!alePair && !lagerPair) {
                return null;
            }
            bottom = lagerPair;
            ItemStack wortStack = items.get(bottom ? SLOT_TOP : SLOT_BOTTOM);
            wort = wortStack.getOrDefault(ModComponents.HOPPED_WORT_DATA, HoppedWortData.EMPTY);
            juice = items.get(SLOT_JUICE).is(ModItems.ORANGE_JUICE);
        } else {
            wort = batch;
            bottom = mode == Fermentation.BOTTOM;
            juice = orangeJuice;
        }
        BeerStyle style = BeerStyles.resolve(wort, false, bottom, juice);
        return style.id();
    }

    @Nullable
    private ResourceLocation previewSpiceId() {
        if (stage == STAGE_IDLE) {
            boolean yeastTop = hasPair(SLOT_TOP, SLOT_BOTTOM);
            boolean yeastBottom = hasPair(SLOT_BOTTOM, SLOT_TOP);
            if (!yeastTop && !yeastBottom) return null;
            ItemStack wortStack = items.get(yeastBottom ? SLOT_TOP : SLOT_BOTTOM);
            return wortStack.getOrDefault(ModComponents.HOPPED_WORT_DATA, HoppedWortData.EMPTY).primarySpice();
        }
        return batch.primarySpice();
    }

    private int styleIndex(@Nullable ResourceLocation id) {
        if (id == null) {
            return -1;
        }
        int index = 0;
        for (ResourceLocation styleId : BeerStyles.all().keySet()) {
            if (styleId.equals(id)) {
                return index;
            }
            index++;
        }
        return -1;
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
        return accepts(this, slot, stack);
    }

    static boolean accepts(Container container, int slot, ItemStack stack) {
        if (slot == SLOT_JUICE) {
            return stack.is(ModItems.ORANGE_JUICE);
        }
        if (slot != SLOT_BOTTOM && slot != SLOT_TOP) return false;
        ItemStack other = container.getItem(slot == SLOT_BOTTOM ? SLOT_TOP : SLOT_BOTTOM);
        return (stack.is(ModItems.ALE_YEAST) && (other.isEmpty() || other.is(ModItems.COOLED_WORT_BUCKET)))
                || (stack.is(ModItems.COOLED_WORT_BUCKET) && (other.isEmpty() || other.is(ModItems.ALE_YEAST)));
    }

    @Override
    public int getDataCount() {
        return DATA_COUNT;
    }

    @Override
    public int getData(int index) {
        return switch (index) {
            case DATA_MODE -> displayedMode();
            case DATA_CAN_START -> canStart() ? 1 : 0;
            case DATA_TEMP -> Math.round(currentTemperature() * 10.0F);
            case DATA_STAGE -> stage;
            case DATA_PROGRESS -> (int) (progress * 1000.0F / mode.duration);
            case DATA_AMBIENT -> ambientTenths();
            case DATA_OVERHEAT -> spoiled ? 1000 : spoilTicks * 1000 / OVERHEAT_TICKS;
            case DATA_PREVIEW_STYLE -> styleIndex(previewStyleId());
            case DATA_PREVIEW_SPICE -> BeerSpices.indexOf(previewSpiceId());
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

    public void setStageForTest(int stage, float progress, HoppedWortData batch) {
        setStageForTest(stage, progress, 0, false, batch);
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
        tag.putBoolean("BottomFermentation", mode == Fermentation.BOTTOM);
        tag.putInt("Stage", stage);
        tag.putFloat("Progress", progress);
        tag.putInt("SpoilTicks", spoilTicks);
        tag.putBoolean("Spoiled", spoiled);
        tag.putBoolean("OrangeJuice", orangeJuice);
        HoppedWortData.CODEC.encodeStart(NbtOps.INSTANCE, batch)
                .resultOrPartial(error -> {
                })
                .ifPresent(t -> tag.put("Batch", t));
    }

    @Override
    protected void loadMachine(CompoundTag tag, HolderLookup.Provider registries) {
        mode = tag.getBoolean("BottomFermentation") ? Fermentation.BOTTOM : Fermentation.TOP;
        stage = tag.getInt("Stage");
        progress = tag.getFloat("Progress");
        spoilTicks = tag.getInt("SpoilTicks");
        spoiled = tag.getBoolean("Spoiled");
        orangeJuice = tag.getBoolean("OrangeJuice");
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
