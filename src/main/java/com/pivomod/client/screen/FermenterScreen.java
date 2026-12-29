package com.pivomod.client.screen;

import com.pivomod.beer.BeerSpices;
import com.pivomod.beer.BeerStyle;
import com.pivomod.beer.BeerStyles;
import com.pivomod.client.MachineFx;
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
        boolean hot = overheat > 0 || (stage == STAGE_FERMENTING && temp > OVERHEAT_TEMP);

        int liquidColor = 0xC98A3A;
        int styleIdx = menu.getData(DATA_PREVIEW_STYLE);
        List<ResourceLocation> ids = styleIds();
        ResourceLocation previewSpiceId = null;
        if (styleIdx >= 0 && styleIdx < ids.size()) {
            BeerStyle style = BeerStyles.get(ids.get(styleIdx));
            BeerSpices.Spice spice = BeerSpices.byIndex(menu.getData(DATA_PREVIEW_SPICE));
            previewSpiceId = spice == null ? null : spice.id();
            liquidColor = BeerStyles.color(style.id(), previewSpiceId);
        }

        drawFermentScene(graphics, stage, progress, mode, liquidColor, hot);

        // Predicted style line (colour swatch + name). Keep it left of the thermometer
        // (x <= 186) and fall back to a compact "Style -> Spice" or plain style name if needed.
        if (styleIdx >= 0 && styleIdx < ids.size()) {
            BeerStyle style = BeerStyles.get(ids.get(styleIdx));
            BeerSpices.Spice spice = BeerSpices.byIndex(menu.getData(DATA_PREVIEW_SPICE));
            int usable = PANEL_W - 34; // 186 px: left of the thermometer at x = 190
            int maxText = usable - 11 - 2;
            Component label = BeerStyles.displayName(style.id(), previewSpiceId);
            if (font.width(label) > maxText && spice != null) {
                label = style.displayName().copy().append(Component.literal(" · ")).append(spice.shortName());
            }
            if (font.width(label) > maxText) {
                label = style.displayName();
            }
            int textW = font.width(label);
            int startX = leftPos + Math.max(0, (usable - (textW + 11)) / 2);
            int afterSwatch = drawSwatch(graphics, startX, topPos + 50, liquidColor);
            graphics.drawString(font, label, afterSwatch, topPos + 50, 0x3A2A1A, false);
        }
        if (mode != null) {
            String key = mode == Fermentation.TOP ? "top" : "bottom";
            Component info = Component.translatable("gui.pivomod.fermenter.mode_info",
                    Component.translatable("gui.pivomod.fermenter." + key),
                    mode.duration / 1200);
            graphics.drawString(font, info, leftPos + (PANEL_W - font.width(info)) / 2, topPos + 59,
                    0x4A3A2A, false);
        }
        drawFermentTube(graphics, progress, mode != null, liquidColor, hot);
        ThermometerWidget.render(graphics, font, leftPos + 190, topPos + 6, temp,
                ThermometerWidget.NO_ZONE, ThermometerWidget.NO_ZONE);

        String status = "stage." + stage;
        if (stage == STAGE_IDLE && menu.getData(DATA_CAN_START) != 0) {
            status = "ready";
        } else if (stage == STAGE_IDLE && menu.getSlot(SLOT_TOP).hasItem() && menu.getSlot(SLOT_BOTTOM).hasItem()) {
            status = "bucket_full";
        } else if (stage == STAGE_FERMENTING && temp > OVERHEAT_TEMP) {
            status = "overheat";
        }
        drawStatus(graphics, Component.translatable("gui.pivomod.fermenter." + status), progress,
                overheat > 0 || (stage == STAGE_FERMENTING && temp > OVERHEAT_TEMP) ? 0xB03030 : 0x3F3528);
    }

    /**
     * Animated fermentation scene: two tall glass carboys flanking the panel, CO2 bubbles
     * drifting through the gaps between slots, a foaming tub and a small carboy in the lower
     * corners, plus warm alert haze when the batch overheats.
     */
    private void drawFermentScene(GuiGraphics graphics, int stage, int progress, Fermentation mode,
                                  int liquidColor, boolean hot) {
        int ox = leftPos;
        int oy = topPos;
        double t = MachineFx.time();
        int liquid = liquidColor & 0xFFFFFF;
        if (hot) {
            liquid = MachineFx.mix(liquid, 0xFFD04A2E, 0.45F);
        }
        boolean fermenting = stage == STAGE_FERMENTING;
        double bubbleSpeed = fermenting ? (mode == Fermentation.BOTTOM ? 0.42 : 0.62) : 0.2;
        int bubbleOutline = MachineFx.mix(liquid, 0xFF5A3A1B, 0.55F);

        // tall glass carboys on both sides of the slot grid
        drawSideCarboy(graphics, ox + 12, oy + 24, oy + 112, liquid, t, bubbleSpeed, hot);
        drawSideCarboy(graphics, ox + 185, oy + 24, oy + 112, liquid, t + 1.7, bubbleSpeed * 0.9, hot);

        // CO2 bubbles floating in the pockets between the slot columns
        MachineFx.risingBubbles(graphics, ox + 46, oy + 21, 38, 16, t, 4, 1, bubbleOutline,
                bubbleSpeed * 0.7, 2, 195);
        MachineFx.risingBubbles(graphics, ox + 108, oy + 21, 38, 16, t + 0.9, 4, 2, bubbleOutline,
                bubbleSpeed * 0.65, 2, 195);
        MachineFx.risingBubbles(graphics, ox + 46, oy + 75, 38, 16, t + 0.4, 5, 3, bubbleOutline,
                bubbleSpeed * 0.8, 2, 205);
        MachineFx.risingBubbles(graphics, ox + 108, oy + 75, 38, 16, t + 1.3, 5, 4, bubbleOutline,
                bubbleSpeed * 0.75, 2, 205);

        // foaming wooden tub in the lower-left corner beside the Start button
        drawFoamTub(graphics, ox + 32, oy + 108, liquid, t, bubbleSpeed, hot);
        // small round carboy in the lower-right corner
        drawSmallCarboy(graphics, ox + 171, oy + 105, liquid, t + 2.1, bubbleSpeed, hot);

        // alert haze when overheating
        if (hot) {
            MachineFx.steam(graphics, ox + 60, oy + 104, 80, t * 1.5, 6, 5,
                    0xFFFFB27A, 28, 5, 120, 0.75);
        }
    }

    private static void drawSideCarboy(GuiGraphics graphics, int cx, int topY, int bottomY,
                                       int liquid, double t, double bubbleSpeed, boolean hot) {
        int outline = hot ? 0xB8553A : 0xFF3B5560;
        int glass = 0xFFE5EFE6;
        int halfW = 6;

        // floor shadow
        MachineFx.ellipse(graphics, cx, bottomY + 2, 10, 3, 0x22553C22);
        // neck/cork
        graphics.fill(cx - 4, topY - 1, cx + 5, topY + 6, outline);
        graphics.fill(cx - 3, topY, cx + 4, topY + 5, 0xFF8B6238);
        graphics.fill(cx - 2, topY, cx + 2, topY + 2, 0xFFC7985A);
        // glass wall and rounded top/bottom
        graphics.fill(cx - halfW, topY + 5, cx + halfW + 1, bottomY, outline);
        MachineFx.ellipse(graphics, cx, topY + 5, halfW, 4, outline);
        MachineFx.ellipse(graphics, cx, bottomY - 1, halfW, 3, outline);
        graphics.fill(cx - halfW + 1, topY + 5, cx + halfW, bottomY - 1, glass);
        MachineFx.ellipse(graphics, cx, topY + 5, halfW - 1, 3, glass);
        MachineFx.ellipse(graphics, cx, bottomY - 1, halfW - 1, 2, glass);

        // coloured liquid with a sloshing surface
        int innerBottom = bottomY - 3;
        int innerTop = topY + 10;
        int liquidHeight = (int) Math.round((innerBottom - innerTop) * 0.72);
        int surface = innerBottom - liquidHeight;
        int light = MachineFx.mix(liquid, 0xFFFFEAB0, 0.5F);
        int dark = MachineFx.mix(liquid, 0xFF3E2612, 0.35F);
        for (int x = cx - halfW + 2; x <= cx + halfW - 1; x++) {
            int wave = (int) Math.round(Math.sin(t * (hot ? 5.0 : 2.2) + x * 0.6) * 1.1);
            int y0 = Math.max(innerTop, Math.min(innerBottom - 1, surface + wave));
            graphics.fill(x, y0, x + 1, innerBottom, liquid);
            graphics.fill(x, innerBottom - 1, x + 1, innerBottom, dark);
            graphics.fill(x, y0, x + 1, Math.min(innerBottom, y0 + 2), light);
        }
        // foam cap
        for (int i = 0; i < 3; i++) {
            int fx = cx - 5 + i * 4 + (int) Math.round(Math.sin(t * 1.8 + i) * 0.7);
            int fy = surface - 2 + (int) Math.round(Math.cos(t * 2.0 + i * 1.4) * 0.7);
            graphics.fill(fx, fy, fx + 4, fy + 2, 0xFFFFF5DD);
        }
        // rising bubbles
        MachineFx.risingBubbles(graphics, cx - 5, surface, 11, innerBottom - surface,
                t, hot ? 7 : 5, cx, hot ? 0xFFE07A5A : 0xFF8C6B2E, bubbleSpeed, 2, 205);
        // glass highlight
        graphics.fill(cx - halfW + 2, topY + 10, cx - halfW + 3, bottomY - 6, 0xAAFFFFFF);
        graphics.fill(cx + halfW - 2, topY + 12, cx + halfW - 1, bottomY - 14, 0x55FFFFFF);
        // tiny escaping CO2 above the cork while fermenting
        if (bubbleSpeed > 0.3) {
            MachineFx.risingBubbles(graphics, cx - 4, topY - 8, 8, 8, t, 2, cx + 9,
                    0xFF9C8A58, bubbleSpeed * 1.2, 1, 170);
        }
    }

    private static void drawFoamTub(GuiGraphics graphics, int cx, int topY, int liquid, double t,
                                    double bubbleSpeed, boolean hot) {
        int wood = 0xFF8B6038;
        int woodDark = 0xFF5B3C21;
        int woodLight = 0xFFB98449;
        MachineFx.ellipse(graphics, cx, topY + 18, 18, 3, 0x22553C22);
        // wooden tub body
        graphics.fill(cx - 16, topY + 6, cx + 17, topY + 18, woodDark);
        graphics.fill(cx - 15, topY + 6, cx + 16, topY + 17, wood);
        for (int x = cx - 12; x <= cx + 12; x += 6) {
            graphics.fill(x, topY + 7, x + 1, topY + 17, woodDark);
            graphics.fill(x + 2, topY + 7, x + 3, topY + 16, woodLight);
        }
        // metal bands
        graphics.fill(cx - 16, topY + 8, cx + 17, topY + 10, 0xFF4A5560);
        graphics.fill(cx - 16, topY + 14, cx + 17, topY + 16, 0xFF4A5560);
        graphics.fill(cx - 15, topY + 8, cx + 16, topY + 9, 0xFF8C99A3);
        // foam mound with wobbling bubbles
        MachineFx.ellipse(graphics, cx, topY + 5, 14, 5, 0xFFF2E4C4);
        MachineFx.ellipse(graphics, cx - 2, topY + 3, 11, 4, 0xFFFFF7E2);
        MachineFx.ellipse(graphics, cx + 4, topY + 2, 6, 3, 0xFFFFFCF0);
        MachineFx.risingBubbles(graphics, cx - 11, topY - 5, 22, 12, t, hot ? 7 : 4,
                6, hot ? 0xFFC95C3C : MachineFx.mix(liquid, 0xFF7A5A2A, 0.4F), bubbleSpeed, 2, 200);
        // little spigot on the right side
        graphics.fill(cx + 17, topY + 11, cx + 22, topY + 14, woodDark);
        graphics.fill(cx + 18, topY + 12, cx + 21, topY + 13, woodLight);
        graphics.fill(cx + 20, topY + 14, cx + 21, topY + 17, MachineFx.mix(liquid, 0xFF5A3A1B, 0.25F));
    }

    private static void drawSmallCarboy(GuiGraphics graphics, int cx, int topY, int liquid, double t,
                                        double bubbleSpeed, boolean hot) {
        int outline = hot ? 0xB8553A : 0xFF3B5560;
        int bodyTop = topY + 8;
        // shadow
        MachineFx.ellipse(graphics, cx, topY + 20, 13, 2, 0x22553C22);
        // neck and cork
        graphics.fill(cx - 3, topY, cx + 4, bodyTop + 1, outline);
        graphics.fill(cx - 2, topY + 1, cx + 3, topY + 4, 0xFF8B6238);
        // round body outline and glass
        MachineFx.ellipse(graphics, cx, bodyTop + 6, 11, 8, outline);
        MachineFx.ellipse(graphics, cx, bodyTop + 6, 10, 7, 0xFFE5EFE6);
        // liquid fills the lower part of the bulb
        int surface = bodyTop + 4;
        int bottom = bodyTop + 12;
        int light = MachineFx.mix(liquid, 0xFFFFEAB0, 0.5F);
        int dark = MachineFx.mix(liquid, 0xFF3E2612, 0.35F);
        for (int x = cx - 8; x <= cx + 8; x++) {
            double nx = (x - cx) / 9.0;
            double ellipseDepth = Math.sqrt(Math.max(0.0, 1.0 - nx * nx));
            int colBottom = bodyTop + 6 + (int) Math.round(7 * ellipseDepth) - 1;
            int wave = (int) Math.round(Math.sin(t * (hot ? 4.5 : 2.0) + x * 0.7) * 0.9);
            int y0 = Math.max(surface + wave, bodyTop - 1);
            if (y0 < colBottom) {
                graphics.fill(x, y0, x + 1, colBottom, (x & 1) == 0 ? liquid : MachineFx.mix(liquid, light, 0.55F));
                graphics.fill(x, y0, x + 1, y0 + 2, light);
                graphics.fill(x, colBottom - 1, x + 1, colBottom, dark);
            }
        }
        // foam bubbles and rising bubbles inside the bulb
        graphics.fill(cx - 5, surface - 1, cx + 2, surface + 1, 0xFFFFF5DD);
        graphics.fill(cx - 2, surface - 2, cx + 5, surface, 0xFFFFF9E6);
        MachineFx.risingBubbles(graphics, cx - 7, surface, 15, Math.max(2, bottom - surface),
                t, hot ? 5 : 3, cx + 3, hot ? 0xFFC95C3C : 0xFF8C6B2E, bubbleSpeed, 2, 195);
        // glass shine
        graphics.fill(cx - 7, bodyTop + 2, cx - 6, bodyTop + 6, 0xAAFFFFFF);
        graphics.fill(cx - 4, bodyTop, cx - 1, bodyTop + 2, 0x88FFFFFF);
    }

    /** Animated glass fermentation tube showing batch progress with sloshing liquid and bubbles. */
    private void drawFermentTube(GuiGraphics graphics, int permille, boolean hasBatch, int liquidColor, boolean hot) {
        int bx = leftPos + 62;
        int by = topPos + 69;
        int width = 96;
        int height = 4;
        // glass tube with brass end caps
        graphics.fill(bx - 1, by - 1, bx + width + 1, by + height + 1, 0xFF4B3520);
        graphics.fill(bx, by, bx + width, by + height, 0xFFDDE9DF);
        graphics.fill(bx, by, bx + width, by + 1, 0x99FFFFFF);
        graphics.fill(bx, by + height - 1, bx + width, by + height, 0xFFA9BBB0);
        graphics.fill(bx - 3, by - 1, bx, by + height + 1, 0xFF7A542E);
        graphics.fill(bx + width, by - 1, bx + width + 3, by + height + 1, 0xFF7A542E);
        graphics.fill(bx - 3, by - 1, bx - 2, by + height, 0xFFC28B4E);
        graphics.fill(bx + width + 1, by - 1, bx + width + 2, by + height, 0xFFC28B4E);

        int p = Math.max(0, Math.min(1000, permille));
        int filled = hasBatch ? p * width / 1000 : 0;
        double t = MachineFx.time();
        if (filled > 0) {
            int liquid = hot ? MachineFx.mix(liquidColor, 0xFFD04A2E, 0.4F) : liquidColor;
            int light = MachineFx.mix(liquid, 0xFFFFEAB0, 0.55F);
            graphics.fill(bx, by, bx + filled, by + height, liquid);
            graphics.fill(bx, by, bx + filled, by + 1, light);
            int sweep = bx + (int) Math.round((t * 26.0) % (filled + 18)) - 9;
            int s1 = Math.max(bx, sweep);
            int s2 = Math.min(bx + filled, sweep + 7);
            if (s2 > s1) {
                graphics.fill(s1, by, s2, by + height, 0x44FFFFFF);
            }
            // moving surface wave near the right edge of the fill
            int waveX = bx + filled - 1;
            int waveY = by + 1 + (int) Math.round(Math.sin(t * 4.5) * 1.0);
            graphics.fill(waveX - 1, Math.max(by, waveY), waveX + 1, by + height, light);
            // bubbles inside the liquid
            for (int i = 0; i < Math.min(7, filled / 14 + 1); i++) {
                double phase = (t * (hasBatch ? 0.6 : 0.2) + i * 0.19) % 1.0;
                if (phase < 0.0) phase += 1.0;
                int px = bx + 2 + (int) Math.round((filled - 4) * ((i * 0.37 + 0.11) % 1.0));
                int py = by + height - 1 - (int) Math.round(phase * (height - 2));
                if (px > bx && px < bx + filled - 1) {
                    graphics.fill(px, py, px + 1, py + 1, 0xAAFFF4D6);
                }
            }
        } else {
            // empty glass glints gently
            int glint = bx + 4 + (int) Math.round((t * 12.0) % Math.max(1, width - 10));
            graphics.fill(glint, by + 1, glint + 4, by + 2, 0x55FFFFFF);
        }
    }
}
