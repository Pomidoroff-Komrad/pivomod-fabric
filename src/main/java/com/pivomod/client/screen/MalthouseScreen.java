package com.pivomod.client.screen;

import com.pivomod.client.widget.ThermometerWidget;
import com.pivomod.machine.malthouse.MalthouseBlockEntity;
import com.pivomod.machine.malthouse.MalthouseMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class MalthouseScreen extends MachineScreen<MalthouseMenu> {
    public MalthouseScreen(MalthouseMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "malthouse");
    }

    @Override
    protected void renderMachine(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int stage = menu.getData(MalthouseBlockEntity.DATA_STAGE);
        int progress = menu.getData(MalthouseBlockEntity.DATA_PROGRESS);
        drawArrow(graphics, 84, 22, progress);
        boolean kiln = stage == MalthouseBlockEntity.STAGE_KILNING;
        drawFlame(graphics, 89, 45, kiln ? menu.getData(MalthouseBlockEntity.DATA_BURN) : 0,
                kiln ? menu.getData(MalthouseBlockEntity.DATA_BURN_TOTAL) : 0);

        float temp = menu.getData(MalthouseBlockEntity.DATA_TEMP) / 10.0F;
        ThermometerWidget.render(graphics, font, leftPos + 190, topPos + 6, temp,
                kiln ? MalthouseBlockEntity.KILN_MIN : ThermometerWidget.NO_ZONE,
                kiln ? MalthouseBlockEntity.KILN_MAX : ThermometerWidget.NO_ZONE);
        drawStatus(graphics, Component.translatable("gui.pivomod.malthouse.stage." + stage), progress);
    }
}
