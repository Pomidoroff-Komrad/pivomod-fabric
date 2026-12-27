package com.pivomod.client.screen;

import com.pivomod.client.widget.ThermometerWidget;
import com.pivomod.machine.fermenter.Fermentation;
import com.pivomod.machine.fermenter.FermenterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.pivomod.machine.fermenter.FermenterBlockEntity.*;

public class FermenterScreen extends MachineScreen<FermenterMenu> {
    private Button start;

    public FermenterScreen(FermenterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "fermenter");
    }

    @Override
    protected void init() {
        super.init();
        start = addRenderableWidget(Button.builder(Component.translatable("gui.pivomod.fermenter.start"), button -> {
            if (minecraft != null && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, FermenterMenu.START);
            }
        }).bounds(leftPos + 61, topPos + 20, 70, 20).build());
        start.active = menu.getData(DATA_CAN_START) != 0;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        start.active = menu.getData(DATA_CAN_START) != 0;
    }

    @Override
    protected void renderMachine(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int stage = menu.getData(DATA_STAGE);
        int progress = menu.getData(DATA_PROGRESS);
        float temp = menu.getData(DATA_TEMP) / 10.0F;
        int overheat = menu.getData(DATA_OVERHEAT);
        Fermentation mode = switch (menu.getData(DATA_MODE)) {
            case 1 -> Fermentation.TOP;
            case 2 -> Fermentation.BOTTOM;
            default -> null;
        };
        if (mode != null) {
            String key = mode == Fermentation.TOP ? "top" : "bottom";
            center(graphics, Component.translatable("gui.pivomod.fermenter." + key), 44);
            center(graphics, Component.literal(mode.optimalMin + "–" + mode.optimalMax + " °C"), 55);
            graphics.fill(leftPos + 62, topPos + 66, leftPos + 130, topPos + 70, 0xFF777777);
            graphics.fill(leftPos + 62, topPos + 66, leftPos + 62 + 68 * progress / 1000, topPos + 70, 0xFF437A38);
        }
        ThermometerWidget.render(graphics, font, leftPos + 190, topPos + 6, temp,
                mode == null ? ThermometerWidget.NO_ZONE : mode.optimalMin,
                mode == null ? ThermometerWidget.NO_ZONE : mode.optimalMax);

        String status = "stage." + stage;
        if (stage == STAGE_IDLE && menu.getData(DATA_CAN_START) != 0) {
            status = "ready";
        } else if (stage == STAGE_IDLE && menu.getSlot(SLOT_TOP).hasItem() && menu.getSlot(SLOT_BOTTOM).hasItem()) {
            status = "bucket_full";
        } else if (stage == STAGE_FERMENTING && mode != null && mode.rate(temp) == 0) {
            status = temp < mode.optimalMin ? "cold" : "hot";
        }
        drawStatus(graphics, Component.translatable("gui.pivomod.fermenter." + status), progress,
                overheat > 0 ? 0xB03030 : 0x3F3F3F);
    }

    private void center(GuiGraphics graphics, Component text, int y) {
        graphics.drawString(font, text, leftPos + 96 - font.width(text) / 2, topPos + y, 0x333333, false);
    }
}
