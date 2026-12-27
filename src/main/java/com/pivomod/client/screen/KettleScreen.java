package com.pivomod.client.screen;

import com.pivomod.client.widget.ThermometerWidget;
import com.pivomod.machine.kettle.KettleBlockEntity;
import com.pivomod.machine.kettle.KettleMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class KettleScreen extends MachineScreen<KettleMenu> {
    public KettleScreen(KettleMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "kettle");
    }

    @Override
    protected void renderMachine(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int stage = menu.getData(KettleBlockEntity.DATA_STAGE);
        int progress = menu.getData(KettleBlockEntity.DATA_PROGRESS);
        float temp = menu.getData(KettleBlockEntity.DATA_TEMP) / 10.0F;

        drawArrow(graphics, 115, 22, progress);
        boolean burning = stage == KettleBlockEntity.STAGE_HEATING || stage == KettleBlockEntity.STAGE_BOILING;
        drawFlame(graphics, 54, 24, burning ? menu.getData(KettleBlockEntity.DATA_BURN) : 0,
                burning ? menu.getData(KettleBlockEntity.DATA_BURN_TOTAL) : 0);

        boolean cooling = stage == KettleBlockEntity.STAGE_COOLING;
        ThermometerWidget.render(graphics, font, leftPos + 190, topPos + 6, temp,
                cooling ? 0.0F : KettleBlockEntity.BOIL_KEEP_TEMP,
                cooling ? KettleBlockEntity.PITCH_TEMP : KettleBlockEntity.MAX_TEMP);

        int color = 0x3F3F3F;
        if (stage == KettleBlockEntity.STAGE_HEATING && temp >= KettleBlockEntity.BOIL_START_TEMP) {
            color = 0xB03030;
        }
        drawStatus(graphics, Component.translatable("gui.pivomod.kettle.stage." + stage), progress, color);
    }
}
