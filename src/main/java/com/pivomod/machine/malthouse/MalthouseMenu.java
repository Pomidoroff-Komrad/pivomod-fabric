package com.pivomod.machine.malthouse;

import com.pivomod.machine.MachineMenu;
import com.pivomod.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class MalthouseMenu extends MachineMenu {
    public static final int CYCLE_MODE = 0;
    // Slot frame positions (top-left of the 18x18 frame) in the GUI texture.
    public static final int BARLEY_X = 25, BARLEY_Y = 20;
    public static final int WATER_X = 25, WATER_Y = 74;
    public static final int FUEL_X = 87, FUEL_Y = 74;
    public static final int MALT_X = 149, MALT_Y = 20;
    public static final int BUCKET_X = 149, BUCKET_Y = 74;

    public MalthouseMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.MALTHOUSE, containerId, container, data);
        this.addMachineSlot(MalthouseBlockEntity.SLOT_BARLEY, BARLEY_X, BARLEY_Y, "malthouse.barley");
        this.addMachineSlot(MalthouseBlockEntity.SLOT_WATER, WATER_X, WATER_Y, "malthouse.water");
        this.addMachineSlot(MalthouseBlockEntity.SLOT_FUEL, FUEL_X, FUEL_Y, "fuel");
        this.addMachineSlot(MalthouseBlockEntity.SLOT_MALT, MALT_X, MALT_Y, "malthouse.malt");
        this.addMachineSlot(MalthouseBlockEntity.SLOT_BUCKET_OUT, BUCKET_X, BUCKET_Y, "bucket");
        this.addPlayerSlots(inventory);
    }

    /** Client-side constructor. */
    public MalthouseMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(MalthouseBlockEntity.SIZE), new SimpleContainerData(MalthouseBlockEntity.DATA_COUNT));
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        return id == CYCLE_MODE && stillValid(player) && container instanceof MalthouseBlockEntity malthouse
                && malthouse.cycleMode();
    }
}
