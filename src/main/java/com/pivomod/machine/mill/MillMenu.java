package com.pivomod.machine.mill;

import com.pivomod.machine.MachineMenu;
import com.pivomod.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class MillMenu extends MachineMenu {
    public static final int INPUT_X = 25, INPUT_Y = 20;
    public static final int OUTPUT_X = 149, OUTPUT_Y = 20;

    public MillMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.MILL, containerId, container, data);
        this.addMachineSlot(MillBlockEntity.SLOT_INPUT, INPUT_X, INPUT_Y, "mill.input");
        this.addMachineSlot(MillBlockEntity.SLOT_OUTPUT, OUTPUT_X, OUTPUT_Y, "mill.output");
        this.addPlayerSlots(inventory);
    }

    public MillMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(MillBlockEntity.SIZE), new SimpleContainerData(MillBlockEntity.DATA_COUNT));
    }
}
