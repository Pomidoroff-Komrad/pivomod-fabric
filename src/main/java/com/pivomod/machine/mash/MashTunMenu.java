package com.pivomod.machine.mash;

import com.pivomod.machine.MachineMenu;
import com.pivomod.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class MashTunMenu extends MachineMenu {
    public static final int MALT_X = 25, MALT_Y = 20;
    public static final int WATER_X = 25, WATER_Y = 74;
    public static final int FUEL_X = 87, FUEL_Y = 20;
    public static final int BUCKET_X = 149, BUCKET_Y = 74;
    public static final int WORT_X = 149, WORT_Y = 20;
    public static final int SPENT_X = 87, SPENT_Y = 74;

    public MashTunMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.MASH_TUN, containerId, container, data);
        this.addMachineSlot(MashTunBlockEntity.SLOT_MALT, MALT_X, MALT_Y, "mash.malt");
        this.addMachineSlot(MashTunBlockEntity.SLOT_WATER, WATER_X, WATER_Y, "mash.water");
        this.addMachineSlot(MashTunBlockEntity.SLOT_FUEL, FUEL_X, FUEL_Y, "fuel");
        this.addMachineSlot(MashTunBlockEntity.SLOT_BUCKET_OUT, BUCKET_X, BUCKET_Y, "bucket");
        this.addMachineSlot(MashTunBlockEntity.SLOT_WORT_OUT, WORT_X, WORT_Y, "mash.wort");
        this.addMachineSlot(MashTunBlockEntity.SLOT_SPENT_GRAIN_OUT, SPENT_X, SPENT_Y, "mash.spent");
        this.addPlayerSlots(inventory);
    }

    public MashTunMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(MashTunBlockEntity.SIZE), new SimpleContainerData(MashTunBlockEntity.DATA_COUNT));
    }
}
