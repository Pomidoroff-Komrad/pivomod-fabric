package com.pivomod.client.screen;

import com.pivomod.client.widget.ThermometerWidget;
import com.pivomod.machine.fermenter.FermenterBlockEntity;
import com.pivomod.machine.fermenter.FermenterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class FermenterScreen extends MachineScreen<FermenterMenu> {
    public FermenterScreen(FermenterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "fermenter");
    }

    @Override
    protected void renderMachine(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int stage = menu.getData(FermenterBlockEntity.DATA_STAGE);
        int progress = menu.getData(FermenterBlockEntity.DATA_PROGRESS);
        float temp = menu.getData(FermenterBlockEntity.DATA_TEMP) / 10.0F;
        int overheat = menu.getData(FermenterBlockEntity.DATA_OVERHEAT);

        drawArrow(graphics, 115, 22, progress);
        ThermometerWidget.render(graphics, font, leftPos + 190, topPos + 6, temp,
                FermenterBlockEntity.OPTIMAL_MIN, FermenterBlockEntity.OPTIMAL_MAX);

        int color = overheat > 0 ? 0xB03030 : 0x3F3F3F;
        drawStatus(graphics, Component.translatable("gui.pivomod.fermenter.stage." + stage), progress, color);
    }
}
