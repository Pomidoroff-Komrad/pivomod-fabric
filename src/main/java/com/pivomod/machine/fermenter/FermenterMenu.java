package com.pivomod.machine.fermenter;

import com.pivomod.machine.MachineMenu;
import com.pivomod.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class FermenterMenu extends MachineMenu {
    public static final int START = 0;
    public static final int BOTTOM_X = 25, BOTTOM_Y = 74;
    public static final int TOP_X = 25, TOP_Y = 20;
    public static final int JUICE_X = 87, JUICE_Y = 20;
    public static final int BUCKET_X = 149, BUCKET_Y = 74;
    public static final int GREEN_X = 149, GREEN_Y = 20;
    public static final int YEAST_OUT_X = 87, YEAST_OUT_Y = 74;

    public FermenterMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.FERMENTER, containerId, container, data);
        this.addMachineSlot(FermenterBlockEntity.SLOT_BOTTOM, BOTTOM_X, BOTTOM_Y, "fermenter.bottom");
        this.addMachineSlot(FermenterBlockEntity.SLOT_TOP, TOP_X, TOP_Y, "fermenter.top");
        this.addMachineSlot(FermenterBlockEntity.SLOT_JUICE, JUICE_X, JUICE_Y, "fermenter.juice");
        this.addMachineSlot(FermenterBlockEntity.SLOT_BUCKET_OUT, BUCKET_X, BUCKET_Y, "bucket");
        this.addMachineSlot(FermenterBlockEntity.SLOT_GREEN_BEER_OUT, GREEN_X, GREEN_Y, "fermenter.green");
        this.addMachineSlot(FermenterBlockEntity.SLOT_YEAST_OUT, YEAST_OUT_X, YEAST_OUT_Y, "fermenter.yeast_out");
        this.addPlayerSlots(inventory);
    }

    public FermenterMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(FermenterBlockEntity.SIZE) {
            @Override
            public boolean canPlaceItem(int slot, ItemStack stack) {
                return FermenterBlockEntity.accepts(this, slot, stack);
            }
        }, new SimpleContainerData(FermenterBlockEntity.DATA_COUNT));
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        return id == START && stillValid(player) && container instanceof FermenterBlockEntity fermenter
                && fermenter.startBatch(player);
    }
}
