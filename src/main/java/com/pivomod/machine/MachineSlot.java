package com.pivomod.machine;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Slot of a machine container: honours the container's own slot filter. */
public class MachineSlot extends Slot {
    public MachineSlot(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return this.container.canPlaceItem(this.getContainerSlot(), stack);
    }
}
