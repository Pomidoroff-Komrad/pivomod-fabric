package com.pivomod.client.screen;

import com.pivomod.machine.bottling.BottlingTableBlockEntity;
import com.pivomod.machine.bottling.BottlingTableMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BottlingTableScreen extends MachineScreen<BottlingTableMenu> {
    public BottlingTableScreen(BottlingTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "bottling_table");
    }

    @Override
    protected void renderMachine(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int stage = menu.getData(BottlingTableBlockEntity.DATA_STAGE);
        int progress = menu.getData(BottlingTableBlockEntity.DATA_PROGRESS);
        drawArrow(graphics, 53, 21, progress);
        drawStatus(graphics, Component.translatable("gui.pivomod.bottling_table.stage." + stage), progress);
    }
}
