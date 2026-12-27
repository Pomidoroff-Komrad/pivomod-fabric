package com.pivomod.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared menu code for all machines. Machine slots use the top-left corner of their 18x18
 * frame in the GUI texture; the player inventory is centred for the 220x224 machine window
 * (3x9 rows at y=142, hotbar at y=200).
 *
 * <p>Every machine slot carries a {@link SlotHint}: a short visible caption drawn right under
 * the slot, a full name and a short explanation shown as a tooltip on hover. Empty slots stay
 * empty (no fake item icons): what to do is written on the paper note next to the machine
 * window and repeated in the slot tooltips.
 */
public abstract class MachineMenu extends AbstractContainerMenu {
    /** Help for one machine slot: what belongs there, why, and the caption under the slot. */
    public record SlotHint(Component name, Component desc, Component label) {
        public List<Component> lines() {
            return List.of(
                    name.copy().withStyle(ChatFormatting.GOLD),
                    desc.copy().withStyle(ChatFormatting.GRAY));
        }
    }

    protected final Container container;
    private final ContainerData data;
    private final Map<Integer, SlotHint> slotHints = new HashMap<>();

    protected MachineMenu(MenuType<?> menuType, int containerId, Container container, ContainerData data) {
        super(menuType, containerId);
        this.container = container;
        this.data = data;
        this.addDataSlots(data);
    }

    /** Value of a synced machine field (see the DATA_* constants of the block entity). */
    public int getData(int index) {
        return data.get(index);
    }

    /**
     * Adds a machine slot with its hint; x and y are the top-left corner of the 18x18 frame in
     * the GUI texture and {@code hintKey} is a lang key prefix ({@code gui.pivomod.slot.<key>.name},
     * {@code .desc} and the short visible {@code .label} drawn under the slot).
     */
    protected void addMachineSlot(int index, int x, int y, String hintKey) {
        this.addSlot(new MachineSlot(container, index, x + 1, y + 1));
        // Hints are looked up by menu slot index (menu.getSlot(i) / hoveredSlot.index), which
        // may differ from the container index when slots are added in a visual order (fermenter).
        int menuIndex = this.slots.size() - 1;
        this.slotHints.put(menuIndex, new SlotHint(
                Component.translatable("gui.pivomod.slot." + hintKey + ".name"),
                Component.translatable("gui.pivomod.slot." + hintKey + ".desc"),
                Component.translatable("gui.pivomod.slot." + hintKey + ".label")));
    }

    /** Number of machine slots: they occupy the first indices of {@link #slots}, before the player inventory. */
    public int machineSlotCount() {
        return container.getContainerSize();
    }

    /** Hint of a machine slot by its index (0-based, machine slots only), or {@code null}. */
    @Nullable
    public SlotHint slotHint(int index) {
        return slotHints.get(index);
    }

    protected void addPlayerSlots(Inventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 30 + col * 18, 142 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 30 + col * 18, 200));
        }
    }

    @Override
    public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int machineSlots = container.getContainerSize();
        if (index < machineSlots) {
            if (!this.moveItemStackTo(stack, machineSlots, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!this.moveItemStackTo(stack, 0, machineSlots, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean stillValid(net.minecraft.world.entity.player.Player player) {
        return container.stillValid(player);
    }
}
