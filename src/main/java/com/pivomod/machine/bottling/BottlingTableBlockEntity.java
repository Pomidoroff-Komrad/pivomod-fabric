package com.pivomod.machine.bottling;

import com.pivomod.beer.BeerStyle;
import com.pivomod.beer.BeerStyles;
import com.pivomod.component.BeerData;
import com.pivomod.component.GreenBeerData;
import com.pivomod.item.AbstractBeerContainerItem;
import com.pivomod.machine.MachineBlockEntity;
import com.pivomod.registry.ModBlockEntities;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Bottling table: one bucket of green beer (1000 ml) + sugar + 2 empty bottles (2 x 500 ml)
 * -> 2 bottles that condition for 36 000 ticks (1.5 game days).
 * Numbers: README.md
 */
public class BottlingTableBlockEntity extends MachineBlockEntity {
    public static final int SLOT_GREEN_BEER_IN = 0;
    public static final int SLOT_SUGAR = 1;
    public static final int SLOT_BOTTLES = 2;
    public static final int SLOT_BUCKET_OUT = 3;
    public static final int SLOT_BOTTLES_OUT = 4;
    public static final int SIZE = 5;

    public static final int STAGE_IDLE = 0;
    public static final int STAGE_RUNNING = 1;

    public static final int TIME = 200;
    public static final int CONDITION_TICKS = 36000;
    public static final int BOTTLES_PER_BATCH = 2;

    public static final int DATA_STAGE = 0;
    public static final int DATA_PROGRESS = 1;
    public static final int DATA_COUNT = 2;

    private int stage = STAGE_IDLE;
    private int progress;

    public BottlingTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BOTTLING_TABLE, pos, state, SIZE);
    }

    @Override
    protected void tickMachine(ServerLevel level, BlockPos pos, BlockState state) {
        if (stage == STAGE_IDLE) {
            if (canWork()) {
                stage = STAGE_RUNNING;
                progress = 0;
                setChanged();
            }
            return;
        }
        if (!canWork()) {
            stage = STAGE_IDLE;
            progress = 0;
            setChanged();
            return;
        }
        progress++;
        setChanged();
        if (progress >= TIME) {
            complete(level);
        }
    }

    private boolean canWork() {
        return items.get(SLOT_GREEN_BEER_IN).is(ModItems.GREEN_BEER_BUCKET)
                && items.get(SLOT_SUGAR).is(Items.SUGAR)
                && items.get(SLOT_BOTTLES).is(ModItems.EMPTY_BOTTLE)
                && items.get(SLOT_BOTTLES).getCount() >= BOTTLES_PER_BATCH
                && canAccept(SLOT_BUCKET_OUT, new ItemStack(Items.BUCKET))
                && items.get(SLOT_BOTTLES_OUT).isEmpty();
    }

    private void complete(ServerLevel level) {
        // The input stays in its saved slot until completion, including across world reloads.
        GreenBeerData batch = items.get(SLOT_GREEN_BEER_IN).getOrDefault(ModComponents.GREEN_BEER_DATA, GreenBeerData.EMPTY);
        BeerStyle style = BeerStyles.resolve(batch.wort(), batch.spoiled(), batch.bottomFermentation(), batch.orangeJuice());
        long readyAt = level.getGameTime() + CONDITION_TICKS;
        ItemStack out = new ItemStack(ModItems.BEER_BOTTLE, BOTTLES_PER_BATCH);
        AbstractBeerContainerItem.withBeer(out,
                new BeerData(style.id(), readyAt, BeerData.BOTTLE_VOLUME), batch.wort().primarySpice());
        items.get(SLOT_GREEN_BEER_IN).shrink(1);
        items.get(SLOT_SUGAR).shrink(1);
        items.get(SLOT_BOTTLES).shrink(BOTTLES_PER_BATCH);
        addToSlot(SLOT_BUCKET_OUT, new ItemStack(Items.BUCKET));
        addToSlot(SLOT_BOTTLES_OUT, out);
        progress = 0;
        stage = STAGE_IDLE;
        setChanged();
    }

    @Override
    public boolean isActive() {
        return stage == STAGE_RUNNING;
    }

    @Override
    protected boolean isOutputSlot(int slot) {
        return slot == SLOT_BUCKET_OUT || slot == SLOT_BOTTLES_OUT;
    }

    @Override
    protected boolean isValidForSlot(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_GREEN_BEER_IN -> stack.is(ModItems.GREEN_BEER_BUCKET);
            case SLOT_SUGAR -> stack.is(Items.SUGAR);
            case SLOT_BOTTLES -> stack.is(ModItems.EMPTY_BOTTLE);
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
            case DATA_STAGE -> stage;
            case DATA_PROGRESS -> progress * 1000 / TIME;
            default -> 0;
        };
    }

    public int getStage() {
        return stage;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgressForTest(int progress) {
        this.progress = progress;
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
        return Component.translatable("container.pivomod.bottling_table");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new BottlingTableMenu(containerId, inventory, this, createData());
    }
}
