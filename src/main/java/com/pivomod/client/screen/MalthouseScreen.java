package com.pivomod.client.screen;

import com.pivomod.client.widget.ParchmentButton;
import com.pivomod.client.widget.ThermometerWidget;
import com.pivomod.machine.malthouse.MaltType;
import com.pivomod.machine.malthouse.MalthouseBlockEntity;
import com.pivomod.machine.malthouse.MalthouseMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public class MalthouseScreen extends MachineScreen<MalthouseMenu> {
    private ParchmentButton modeButton;

    public MalthouseScreen(MalthouseMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "malthouse");
    }

    @Override
    protected void init() {
        super.init();
        modeButton = addRenderableWidget(new ParchmentButton(leftPos + 65, topPos + 20, 62, 18,
                currentMode().displayName(), () -> {
            if (minecraft != null && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, MalthouseMenu.CYCLE_MODE);
            }
        }));
        updateButton();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateButton();
    }

    private void updateButton() {
        if (modeButton == null) {
            return;
        }
        modeButton.setLabel(currentMode().displayName());
        modeButton.active = menu.getData(MalthouseBlockEntity.DATA_STAGE) == MalthouseBlockEntity.STAGE_IDLE;
    }

    private MaltType currentMode() {
        int index = menu.getData(MalthouseBlockEntity.DATA_MODE);
        MaltType[] values = MaltType.values();
        return values[Math.max(0, Math.min(values.length - 1, index))];
    }

    /** Hovering the mode button explains the selected kiln mode and how to change it. */
    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        // Geometric hit test: AbstractWidget.isMouseOver() is false for disabled widgets,
        // but the locked mode button still needs to explain why it cannot be clicked.
        if (modeButton != null && mouseX >= modeButton.getX() && mouseX < modeButton.getX() + modeButton.getWidth()
                && mouseY >= modeButton.getY() && mouseY < modeButton.getY() + modeButton.getHeight()) {
            MaltType mode = currentMode();
            graphics.renderComponentTooltip(font, List.of(
                    mode.displayName().copy().withStyle(ChatFormatting.GOLD),
                    Component.translatable("gui.pivomod.malthouse.mode_tip." + mode.key).withStyle(ChatFormatting.GRAY),
                    Component.translatable(modeButton.active
                            ? "gui.pivomod.malthouse.mode_tip_change"
                            : "gui.pivomod.malthouse.mode_tip_locked").withStyle(ChatFormatting.DARK_GRAY)
            ), mouseX, mouseY);
            return;
        }
        super.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderMachine(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int stage = menu.getData(MalthouseBlockEntity.DATA_STAGE);
        int progress = menu.getData(MalthouseBlockEntity.DATA_PROGRESS);
        MaltType mode = currentMode();
        boolean kiln = stage == MalthouseBlockEntity.STAGE_KILNING;
        drawFlame(graphics, 89, 45, kiln ? menu.getData(MalthouseBlockEntity.DATA_BURN) : 0,
                kiln ? menu.getData(MalthouseBlockEntity.DATA_BURN_TOTAL) : 0);
        drawProgressBar(graphics, 45, 61, 130, 6, progress, mode.swatchColor);

        float temp = menu.getData(MalthouseBlockEntity.DATA_TEMP) / 10.0F;
        ThermometerWidget.render(graphics, font, leftPos + 190, topPos + 6, temp,
                kiln ? mode.minTemp : ThermometerWidget.NO_ZONE,
                kiln ? mode.maxTemp : ThermometerWidget.NO_ZONE);

        String range = Math.round(mode.minTemp) + "–" + Math.round(mode.maxTemp) + " °C";
        Component info = Component.translatable("gui.pivomod.malthouse.mode_info",
                mode.displayName(), range, mode.durationText());
        int textWidth = font.width(info);
        int startX = leftPos + (PANEL_W - (textWidth + 11)) / 2;
        int y = topPos + 108;
        int afterSwatch = drawSwatch(graphics, startX, y, mode.swatchColor);
        graphics.drawString(font, info, afterSwatch, y, 0x4A3A2A, false);
        drawStatus(graphics, Component.translatable("gui.pivomod.malthouse.stage." + stage), progress);
    }
}
