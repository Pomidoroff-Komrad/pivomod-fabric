package com.pivomod.client.screen;

import com.pivomod.machine.mill.MillBlockEntity;
import com.pivomod.machine.mill.MillMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class MillScreen extends MachineScreen<MillMenu> {
    public MillScreen(MillMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "mill");
    }

    @Override
    protected void renderMachine(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int stage = menu.getData(MillBlockEntity.DATA_STAGE);
        int progress = menu.getData(MillBlockEntity.DATA_PROGRESS);
        drawArrow(graphics, 84, 21, progress);
        drawStatus(graphics, Component.translatable("gui.pivomod.mill.stage." + stage), progress);
    }
}
