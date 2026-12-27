package com.pivomod.client.screen;

import com.pivomod.beer.BeerSpices;
import com.pivomod.beer.BeerStyle;
import com.pivomod.beer.BeerStyles;
import com.pivomod.client.widget.ParchmentButton;
import com.pivomod.client.widget.ThermometerWidget;
import com.pivomod.machine.fermenter.Fermentation;
import com.pivomod.machine.fermenter.FermenterBlockEntity;
import com.pivomod.machine.fermenter.FermenterMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;

import static com.pivomod.machine.fermenter.FermenterBlockEntity.*;

public class FermenterScreen extends MachineScreen<FermenterMenu> {
    private ParchmentButton start;

    public FermenterScreen(FermenterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "fermenter");
    }

    @Override
    protected void init() {
        super.init();
        start = addRenderableWidget(new ParchmentButton(leftPos + 70, topPos + 106, 80, 18,
                Component.translatable("gui.pivomod.fermenter.start"), () -> {
            if (minecraft != null && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, FermenterMenu.START);
            }
        }));
        start.active = menu.getData(DATA_CAN_START) != 0;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        start.active = menu.getData(DATA_CAN_START) != 0;
    }

    /** Hovering Start explains what the button will do, or why it is disabled. */
    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        // Geometric hit test: disabled widgets report isMouseOver() == false, but the locked
        // Start button should still explain what is missing.
        if (start != null && mouseX >= start.getX() && mouseX < start.getX() + start.getWidth()
                && mouseY >= start.getY() && mouseY < start.getY() + start.getHeight()) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("gui.pivomod.fermenter.start").copy().withStyle(ChatFormatting.GOLD));
            if (start.active) {
                lines.add(Component.translatable("gui.pivomod.fermenter.start_tip").withStyle(ChatFormatting.GRAY));
                lines.add(Component.translatable("gui.pivomod.fermenter.start_tip_juice").withStyle(ChatFormatting.DARK_GRAY));
            } else {
                lines.add(Component.translatable("gui.pivomod.fermenter.start_tip_locked").withStyle(ChatFormatting.GRAY));
            }
            graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
            return;
        }
        super.renderTooltip(graphics, mouseX, mouseY);
    }

    private static List<ResourceLocation> styleIds() {
        return new ArrayList<>(BeerStyles.all().keySet());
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

        // Predicted style line (colour swatch + name). Keep it left of the thermometer
        // (x <= 186) and fall back to a compact "Style · Spice" or plain style name if needed.
        int styleIdx = menu.getData(DATA_PREVIEW_STYLE);
        List<ResourceLocation> ids = styleIds();
        if (styleIdx >= 0 && styleIdx < ids.size()) {
            BeerStyle style = BeerStyles.get(ids.get(styleIdx));
            BeerSpices.Spice spice = BeerSpices.byIndex(menu.getData(DATA_PREVIEW_SPICE));
            ResourceLocation spiceId = spice == null ? null : spice.id();
            int usable = PANEL_W - 34; // 186 px: left of the thermometer at x = 190
            int maxText = usable - 11 - 2;
            Component label = BeerStyles.displayName(style.id(), spiceId);
            if (font.width(label) > maxText && spice != null) {
                label = style.displayName().copy().append(Component.literal(" · ")).append(spice.shortName());
            }
            if (font.width(label) > maxText) {
                label = style.displayName();
            }
            int color = BeerStyles.color(style.id(), spiceId);
            int textW = font.width(label);
            int startX = leftPos + Math.max(0, (usable - (textW + 11)) / 2);
            int afterSwatch = drawSwatch(graphics, startX, topPos + 50, color);
            graphics.drawString(font, label, afterSwatch, topPos + 50, 0x3A2A1A, false);
        }
        if (mode != null) {
            String key = mode == Fermentation.TOP ? "top" : "bottom";
            Component info = Component.translatable("gui.pivomod.fermenter.mode_info",
                    Component.translatable("gui.pivomod.fermenter." + key),
                    mode.optimalMin + "–" + mode.optimalMax + " °C");
            graphics.drawString(font, info, leftPos + (PANEL_W - font.width(info)) / 2, topPos + 59,
                    0x4A3A2A, false);
            drawProgressBar(graphics, 62, 69, 96, 4, progress, 0x4F7A3A);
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
                overheat > 0 ? 0xB03030 : 0x3F3528);
    }
}
