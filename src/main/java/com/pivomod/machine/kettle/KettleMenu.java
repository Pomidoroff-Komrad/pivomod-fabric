package com.pivomod.machine.kettle;

import com.pivomod.machine.MachineMenu;
import com.pivomod.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class KettleMenu extends MachineMenu {
    public static final int WORT_X = 25, WORT_Y = 20;
    public static final int EARLY_X = 87, EARLY_Y = 20;
    public static final int LATE_X = 25, LATE_Y = 74;
    public static final int FUEL_X = 149, FUEL_Y = 20;
    public static final int BUCKET_X = 87, BUCKET_Y = 74;
    public static final int COOLED_X = 149, COOLED_Y = 74;

    public KettleMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.KETTLE, containerId, container, data);
        this.addMachineSlot(KettleBlockEntity.SLOT_WORT_IN, WORT_X, WORT_Y, "kettle.wort");
        this.addMachineSlot(KettleBlockEntity.SLOT_EARLY_HOPS, EARLY_X, EARLY_Y, "kettle.early");
        this.addMachineSlot(KettleBlockEntity.SLOT_LATE_HOPS, LATE_X, LATE_Y, "kettle.late");
        this.addMachineSlot(KettleBlockEntity.SLOT_FUEL, FUEL_X, FUEL_Y, "fuel");
        this.addMachineSlot(KettleBlockEntity.SLOT_BUCKET_OUT, BUCKET_X, BUCKET_Y, "bucket");
        this.addMachineSlot(KettleBlockEntity.SLOT_COOLED_OUT, COOLED_X, COOLED_Y, "kettle.cooled");
        this.addPlayerSlots(inventory);
    }

    public KettleMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(KettleBlockEntity.SIZE), new SimpleContainerData(KettleBlockEntity.DATA_COUNT));
    }
}
