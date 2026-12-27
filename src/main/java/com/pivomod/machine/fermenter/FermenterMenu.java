package com.pivomod.machine.fermenter;

import com.pivomod.machine.MachineMenu;
import com.pivomod.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class FermenterMenu extends MachineMenu {
    public static final int WORT_X = 87, WORT_Y = 20;
    public static final int YEAST_X = 25, YEAST_Y = 20;
    public static final int BUCKET_X = 149, BUCKET_Y = 74;
    public static final int GREEN_X = 149, GREEN_Y = 20;
    public static final int YEAST_OUT_X = 87, YEAST_OUT_Y = 74;

    public FermenterMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.FERMENTER, containerId, container, data);
        this.addMachineSlot(FermenterBlockEntity.SLOT_WORT_IN, WORT_X, WORT_Y, "fermenter.wort");
        this.addMachineSlot(FermenterBlockEntity.SLOT_YEAST, YEAST_X, YEAST_Y, "fermenter.yeast");
        this.addMachineSlot(FermenterBlockEntity.SLOT_BUCKET_OUT, BUCKET_X, BUCKET_Y, "bucket");
        this.addMachineSlot(FermenterBlockEntity.SLOT_GREEN_BEER_OUT, GREEN_X, GREEN_Y, "fermenter.green");
        this.addMachineSlot(FermenterBlockEntity.SLOT_YEAST_OUT, YEAST_OUT_X, YEAST_OUT_Y, "fermenter.yeast_out");
        this.addPlayerSlots(inventory);
    }

    public FermenterMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(FermenterBlockEntity.SIZE), new SimpleContainerData(FermenterBlockEntity.DATA_COUNT));
    }
}
