package com.pivomod.client.screen;

import com.pivomod.client.widget.ThermometerWidget;
import com.pivomod.machine.mash.MashTunBlockEntity;
import com.pivomod.machine.mash.MashTunMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class MashTunScreen extends MachineScreen<MashTunMenu> {
    public MashTunScreen(MashTunMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "mash_tun");
    }

    @Override
    protected void renderMachine(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int stage = menu.getData(MashTunBlockEntity.DATA_STAGE);
        int progress = menu.getData(MashTunBlockEntity.DATA_PROGRESS);
        float temp = menu.getData(MashTunBlockEntity.DATA_TEMP) / 10.0F;

        drawArrow(graphics, 115, 21, progress);
        boolean burning = stage == MashTunBlockEntity.STAGE_HEATING || stage == MashTunBlockEntity.STAGE_READY
                || stage == MashTunBlockEntity.STAGE_MASHING;
        drawFlame(graphics, 58, 22, burning ? menu.getData(MashTunBlockEntity.DATA_BURN) : 0,
                burning ? menu.getData(MashTunBlockEntity.DATA_BURN_TOTAL) : 0);
        ThermometerWidget.render(graphics, font, leftPos + 190, topPos + 6, temp,
                MashTunBlockEntity.OPTIMAL_MIN, MashTunBlockEntity.OPTIMAL_MAX);

        int color = stage == MashTunBlockEntity.STAGE_MASHING && MashTunBlockEntity.conversionRate(temp) == 0.0F
                ? 0xB03030 : 0x3F3528;
        drawStatus(graphics, Component.translatable("gui.pivomod.mash_tun.stage." + stage), progress, color);
    }
}
