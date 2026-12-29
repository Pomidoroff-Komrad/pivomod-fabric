package com.pivomod.client.screen;

import com.pivomod.client.MachineFx;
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
        drawMalthouseScene(graphics, stage, kiln, mode);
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

    /**
     * Living malthouse vignette: swaying barley stalks along the left margin, a grain tray
     * that soaks, sprouts and dries in the lower-left pocket, a glowing kiln with smoke in the
     * lower-right pocket, and a warm rising heat column along the right margin.
     */
    private void drawMalthouseScene(GuiGraphics graphics, int stage, boolean kiln, MaltType mode) {
        int ox = leftPos;
        int oy = topPos;
        double t = MachineFx.time();
        int modeColor = mode.swatchColor & 0xFFFFFF;
        boolean steeping = stage == MalthouseBlockEntity.STAGE_STEEPING;
        boolean germinating = stage == MalthouseBlockEntity.STAGE_GERMINATING;
        boolean drying = kiln || stage == MalthouseBlockEntity.STAGE_OUTPUT;
        boolean working = stage != MalthouseBlockEntity.STAGE_IDLE;

        // rising heat/smoke column along the right margin
        MachineFx.steam(graphics, ox + 169, oy + 123, 16, t, kiln ? 8 : 4, 3,
                kiln ? 0xFFF0DFC4 : 0xFFE3D2B4, 56, 5, kiln ? 85 : 48, 0.55);

        // swaying barley stalks in the left margin
        float dry = drying ? 1.0F : germinating ? 0.35F : 0.15F;
        int stemDark = MachineFx.mix(0x4F7C38, 0xA77A3A, dry);
        int stemLight = MachineFx.mix(0x7CA652, 0xD1A254, dry);
        int earDark = MachineFx.mix(0x6F9848, 0xBB8A42, dry);
        int earLight = MachineFx.mix(0x9BC065, 0xE7BD6B, dry);
        for (int i = 0; i < 3; i++) {
            int baseX = ox + 6 + i * 5;
            int baseY = oy + 123;
            int topY = oy + 59 + i * 5;
            double sway = Math.sin(t * 1.35 + i * 1.4) * (1.6 + i * 0.25);
            int prevX = baseX;
            int prevY = baseY;
            for (int step = 1; step <= 8; step++) {
                double f = step / 8.0;
                int px = baseX + (int) Math.round(sway * f * f);
                int py = baseY - (int) Math.round((baseY - topY) * f);
                MachineFx.line(graphics, prevX, prevY, px, py, stemDark);
                MachineFx.line(graphics, prevX + 1, prevY, px + 1, py, stemLight);
                prevX = px;
                prevY = py;
                if (step == 3 || step == 5 || step == 7) {
                    int side = ((step + i) % 2 == 0) ? 1 : -1;
                    int lx = px + side * 4;
                    int ly = py - 1;
                    MachineFx.ellipse(graphics, lx, ly, 4, 1, stemDark);
                    MachineFx.ellipse(graphics, lx, ly - 1, 3, 1, stemLight);
                }
            }
            // ear of barley at the top, bobbing with the stalk
            int earX = prevX;
            int earY = prevY;
            MachineFx.ellipse(graphics, earX, earY - 4, 2, 5, earDark);
            MachineFx.ellipse(graphics, earX, earY - 4, 1, 4, earLight);
            for (int k = 0; k < 4; k++) {
                int ay = earY - 8 + k * 2;
                MachineFx.line(graphics, earX - 1, ay, earX - 3 - (int) Math.round(sway * 0.4), ay - 2, earLight);
                MachineFx.line(graphics, earX + 1, ay, earX + 3 + (int) Math.round(sway * 0.4), ay - 2, earLight);
            }
        }

        // lower-left pocket: germination tray
        int tx = ox + 65;
        int trayTop = oy + 84;
        MachineFx.ellipse(graphics, tx, oy + 93, 22, 2, 0x22553C22);
        graphics.fill(ox + 46, trayTop, ox + 85, oy + 93, 0xFF5B3C21);
        graphics.fill(ox + 47, trayTop + 1, ox + 84, trayTop + 7, 0xFF7A532E);
        graphics.fill(ox + 48, trayTop + 2, ox + 83, trayTop + 6, 0xFFDDBA7A);
        // grain bed texture
        for (int x = 50; x <= 81; x += 3) {
            int col = ((x / 3) % 2 == 0) ? 0xFFEACB8C : 0xFFC99A52;
            graphics.fill(ox + x, trayTop + 2 + (x % 2), ox + x + 2, trayTop + 4 + (x % 2), col);
        }
        if (steeping) {
            // water film and falling drops over the soaking grain
            MachineFx.ellipse(graphics, tx, trayTop + 3, 16, 3, 0x776FB6D9);
            graphics.fill(ox + 50, trayTop + 3, ox + 80, trayTop + 4, 0x9967A9CC);
            MachineFx.fallingDots(graphics, ox + 48, oy + 68, 34, 16, t, 6, 2, 0xFFCFEFFF, 215, 0.85, 2);
            MachineFx.risingBubbles(graphics, ox + 52, trayTop, 26, 7, t, 3, 3, 0xFF7BA8BD, 0.45, 1, 170);
        } else {
            // little barley shoots growing and swaying in the tray
            for (int i = 0; i < 5; i++) {
                int sx = ox + 52 + i * 6;
                double sway = Math.sin(t * 1.9 + i * 1.1) * 1.8;
                double growth = germinating ? 0.85 + 0.15 * Math.sin(t * 1.1 + i * 0.7)
                        : drying ? 1.0 : 0.55;
                int height = (int) Math.round(8 * growth);
                MachineFx.line(graphics, sx, trayTop + 1, sx + (int) Math.round(sway), trayTop + 1 - height,
                        stemDark);
                MachineFx.line(graphics, sx + 1, trayTop + 1, sx + 1 + (int) Math.round(sway),
                        trayTop + 1 - height, stemLight);
                int lx = sx + (int) Math.round(sway);
                int ly = trayTop + 1 - height;
                MachineFx.ellipse(graphics, lx, ly, 2, 1, earLight);
            }
            if (germinating) {
                MachineFx.sparkles(graphics, ox + 48, oy + 73, 34, 11, t, 4, 5, 0xFFF2F8B0, 150);
            }
            if (drying) {
                MachineFx.steam(graphics, ox + 53, trayTop - 1, 24, t, 3, 4,
                        0xFFF5E8C8, 10, 3, kiln ? 95 : 45, 0.65);
            }
        }

        // lower-right pocket: brick kiln with a flickering fire and smoke
        int kx = ox + 127;
        int kTop = oy + 78;
        MachineFx.ellipse(graphics, kx, oy + 93, 21, 2, 0x22553C22);
        // chimney
        graphics.fill(ox + 128, oy + 74, ox + 136, oy + 81, 0xFF5A4A3A);
        graphics.fill(ox + 130, oy + 74, ox + 134, oy + 79, 0xFF3B2E24);
        // brick body with rounded arch
        graphics.fill(ox + 110, kTop + 2, ox + 145, oy + 93, 0xFF5A4A3A);
        MachineFx.ellipse(graphics, kx, kTop + 2, 17, 5, 0xFF5A4A3A);
        graphics.fill(ox + 112, kTop + 2, ox + 143, oy + 91, 0xFF9A6446);
        MachineFx.ellipse(graphics, kx, kTop + 2, 15, 4, 0xFF9A6446);
        // brick seams
        for (int y = kTop + 5; y < oy + 91; y += 4) {
            graphics.fill(ox + 112, y, ox + 143, y + 1, 0xFF6B4532);
        }
        for (int x = 116; x < 143; x += 7) {
            graphics.fill(ox + x, kTop + 2, ox + x + 1, kTop + 5, 0xFF6B4532);
            graphics.fill(ox + x + 3, kTop + 6, ox + x + 4, oy + 90, 0xFF6B4532);
        }
        // arched opening
        graphics.fill(ox + 118, kTop + 6, ox + 137, oy + 92, 0xFF2B1A10);
        MachineFx.ellipse(graphics, kx, kTop + 6, 9, 4, 0xFF2B1A10);
        // glowing embers and flickering flames inside the arch
        int fireBase = MachineFx.mix(0xFFB43A, modeColor, 0.35F);
        int fireLight = MachineFx.mix(fireBase, 0xFFFFE6A0, 0.55F);
        int emberAlpha = kiln ? 255 : working ? 170 : 100;
        int glow = (int) Math.round((kiln ? 110 : 60) * (0.65 + 0.35 * Math.sin(t * 8.0)));
        MachineFx.ellipse(graphics, kx, oy + 88, 13, 6, MachineFx.argb(Math.min(160, glow), fireBase));
        for (int i = 0; i < 3; i++) {
            double flicker = 0.6 + 0.4 * Math.sin(t * (6.5 + i * 0.9) + i * 1.8);
            int fh = (int) Math.round((kiln ? 9 : 5) * flicker);
            int fx = kx - 6 + i * 5;
            MachineFx.ellipse(graphics, fx, oy + 88, 3, Math.max(2, fh / 2), MachineFx.argb(emberAlpha, fireBase));
            MachineFx.ellipse(graphics, fx, oy + 87, 2, Math.max(1, fh / 3), MachineFx.argb(emberAlpha, fireLight));
            graphics.fill(fx, oy + 88 - fh / 2, fx + 1, oy + 89, MachineFx.argb(emberAlpha, 0xFFFFF2C0));
        }
        // sparks jumping out and smoke curling up from the chimney
        MachineFx.sparkles(graphics, ox + 114, oy + 78, 26, 12, t, kiln ? 6 : 3, 4, 0xFFFFD08A, kiln ? 200 : 110);
        MachineFx.steam(graphics, ox + 125, oy + 75, 12, t, kiln ? 6 : 3, 5,
                kiln ? 0xFFEEDFC8 : 0xFFD8C8B0, kiln ? 18 : 10, 4, kiln ? 105 : 48, 0.62);
    }
}
