package com.pivomod.machine.bottling;

import com.pivomod.machine.MachineMenu;
import com.pivomod.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class BottlingTableMenu extends MachineMenu {
    public static final int GREEN_BEER_X = 25, GREEN_BEER_Y = 20;
    public static final int SUGAR_X = 87, SUGAR_Y = 20;
    public static final int BOTTLES_X = 149, BOTTLES_Y = 20;
    public static final int BUCKET_X = 149, BUCKET_Y = 74;
    public static final int OUTPUT_X = 87, OUTPUT_Y = 74;

    public BottlingTableMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.BOTTLING_TABLE, containerId, container, data);
        this.addMachineSlot(BottlingTableBlockEntity.SLOT_GREEN_BEER_IN, GREEN_BEER_X, GREEN_BEER_Y, "bottling.green");
        this.addMachineSlot(BottlingTableBlockEntity.SLOT_SUGAR, SUGAR_X, SUGAR_Y, "bottling.sugar");
        this.addMachineSlot(BottlingTableBlockEntity.SLOT_BOTTLES, BOTTLES_X, BOTTLES_Y, "bottling.bottles");
        this.addMachineSlot(BottlingTableBlockEntity.SLOT_BUCKET_OUT, BUCKET_X, BUCKET_Y, "bucket");
        this.addMachineSlot(BottlingTableBlockEntity.SLOT_BOTTLES_OUT, OUTPUT_X, OUTPUT_Y, "bottling.output");
        this.addPlayerSlots(inventory);
    }

    public BottlingTableMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(BottlingTableBlockEntity.SIZE), new SimpleContainerData(BottlingTableBlockEntity.DATA_COUNT));
    }
}
