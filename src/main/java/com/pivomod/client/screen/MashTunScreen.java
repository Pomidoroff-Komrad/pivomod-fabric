package com.pivomod.client.screen;

import com.pivomod.client.MachineFx;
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
        boolean burning = stage == MashTunBlockEntity.STAGE_HEATING
                || stage == MashTunBlockEntity.STAGE_MASHING;
        boolean working = stage == MashTunBlockEntity.STAGE_HEATING
                || stage == MashTunBlockEntity.STAGE_MASHING
                || stage == MashTunBlockEntity.STAGE_LAUTERING;

        drawMashScene(graphics, stage, working, burning, progress);

        drawArrow(graphics, 115, 21, progress);
        drawFlame(graphics, 58, 22, burning ? menu.getData(MashTunBlockEntity.DATA_BURN) : 0,
                burning ? menu.getData(MashTunBlockEntity.DATA_BURN_TOTAL) : 0);
        ThermometerWidget.render(graphics, font, leftPos + 190, topPos + 6, temp,
                MashTunBlockEntity.OPTIMAL_MIN, MashTunBlockEntity.OPTIMAL_MAX);

        int color = stage == MashTunBlockEntity.STAGE_MASHING && MashTunBlockEntity.conversionRate(temp) == 0.0F
                ? 0xB03030 : 0x3F3528;
        drawStatus(graphics, Component.translatable("gui.pivomod.mash_tun.stage." + stage), progress, color);
    }

    /**
     * Animated brewhouse cutaway: a copper sparge pipe with a turning valve and falling
     * droplets in the middle band, and a wide mash tun with a stirring rake, bubbling mash
     * and rising steam in the lower band.
     */
    private void drawMashScene(GuiGraphics graphics, int stage, boolean working, boolean burning, int permille) {
        int ox = leftPos;
        int oy = topPos;
        double t = MachineFx.time();

        int base = switch (stage) {
            case MashTunBlockEntity.STAGE_LAUTERING -> 0xE0AC52;
            case MashTunBlockEntity.STAGE_HEATING -> 0xC9A45B;
            case MashTunBlockEntity.STAGE_MASHING -> 0xD89C41;
            default -> 0xBF8B43;
        };
        int light = MachineFx.mix(base, 0xFFF5D48A, 0.55F);

        // soft steam rising behind the labels toward the top of the machine panel
        MachineFx.steam(graphics, ox + 36, oy + 106, 148, t, working ? 8 : 4, 7,
                0xFFF2E6CE, 40, 5, working ? 82 : 42, 0.55);

        // copper sparge pipe across the free middle band with a rotating valve wheel
        graphics.fill(ox + 28, oy + 59, ox + 174, oy + 63, 0xFF5B3C21);
        graphics.fill(ox + 29, oy + 59, ox + 173, oy + 61, 0xFFB98449);
        graphics.fill(ox + 29, oy + 62, ox + 173, oy + 63, 0xFF7A532E);
        for (int x : new int[]{48, 96, 144}) {
            graphics.fill(ox + x, oy + 58, ox + x + 5, oy + 64, 0xFF4B2F18);
            graphics.fill(ox + x + 1, oy + 59, ox + x + 4, oy + 60, 0xFFD0A066);
        }
        for (int x = 38; x <= 164; x += 12) {
            graphics.fill(ox + x, oy + 63, ox + x + 2, oy + 65, 0xFF7A532E);
        }
        // turning valve wheel on the right end of the pipe
        int vx = ox + 181;
        int vy = oy + 63;
        double va = t * (working ? 1.2 : 0.25);
        MachineFx.ellipseOutline(graphics, vx, vy, 6, 6, 1, 0xFF5B3C21);
        MachineFx.ellipse(graphics, vx, vy, 2, 2, 0xFFC28B4E);
        for (int i = 0; i < 3; i++) {
            double a = va + i * Math.PI / 3.0;
            MachineFx.line(graphics, vx, vy,
                    vx + (int) Math.round(Math.cos(a) * 5.0),
                    vy + (int) Math.round(Math.sin(a) * 5.0), 0xFF8A6038);
        }

        // water droplets from the sparge pipe down into the tun (kept in the gaps between slots)
        int drops = working ? 7 : 2;
        MachineFx.fallingDots(graphics, ox + 46, oy + 65, 38, 38, t, drops, 3,
                0xFFD5EFFA, working ? 200 : 120, 0.62, 2);
        MachineFx.fallingDots(graphics, ox + 108, oy + 65, 38, 38, t + 0.4, drops, 5,
                0xFFD5EFFA, working ? 200 : 120, 0.62, 2);

        // wide copper mash tun in the lower band
        MachineFx.ellipse(graphics, ox + 110, oy + 124, 90, 3, 0x2E4A2E18);
        graphics.fill(ox + 27, oy + 110, ox + 193, oy + 122, 0xFF5A3418);
        graphics.fill(ox + 29, oy + 111, ox + 191, oy + 120, 0xFFB57639);
        graphics.fill(ox + 31, oy + 112, ox + 189, oy + 114, 0xFFD19A55);
        graphics.fill(ox + 29, oy + 119, ox + 191, oy + 120, 0xFF7A4A24);
        for (int x = 38; x <= 182; x += 24) {
            graphics.fill(ox + x, oy + 116, ox + x + 2, oy + 118, 0xFF7A4A24);
        }
        // dark opening and colourful mash surface
        MachineFx.ellipse(graphics, ox + 110, oy + 110, 83, 6, 0xFF5A3418);
        MachineFx.ellipse(graphics, ox + 110, oy + 110, 79, 5, 0xFFD19A55);
        MachineFx.ellipse(graphics, ox + 110, oy + 110, 73, 4, 0xFF3A2212);
        int bob = (int) Math.round(Math.sin(t * 2.0) * 0.6);
        MachineFx.ellipse(graphics, ox + 110, oy + 110 + bob, 69, 3, 0xFF000000 | base);
        // moving lighter wave stripe on the mash surface
        for (int x = 46; x <= 174; x += 4) {
            double wave = Math.sin(x * 0.18 + t * 3.2) * 1.2;
            int y = oy + 110 + bob + (int) Math.round(wave);
            graphics.fill(ox + x, y, ox + x + 3, y + 1, MachineFx.argb(150, light));
        }
        // grain / mash bits swirling in the liquid
        if (working) {
            for (int i = 0; i < 10; i++) {
                double a = t * (i % 2 == 0 ? 0.9 : -0.65) + i * 0.73;
                int px = ox + 110 + (int) Math.round(Math.cos(a) * (25 + i * 3.5));
                int py = oy + 110 + bob + (int) Math.round(Math.sin(a) * 2.3);
                graphics.fill(px, py, px + 2, py + 1, MachineFx.argb(210, light));
            }
        }
        // rotating stirring rake: two wooden arms sweeping the tun
        double rakeAngle = t * (stage == MashTunBlockEntity.STAGE_MASHING ? 2.1
                : stage == MashTunBlockEntity.STAGE_LAUTERING ? 0.75 : 0.35);
        for (int i = 0; i < 2; i++) {
            double a = rakeAngle + i * Math.PI;
            int ex = ox + 110 + (int) Math.round(Math.cos(a) * 62.0);
            int ey = oy + 110 + bob + (int) Math.round(Math.sin(a) * 3.2);
            MachineFx.thickLine(graphics, ox + 110, oy + 110 + bob, ex, ey, 0xFF5B3C21);
            MachineFx.line(graphics, ox + 110, oy + 109 + bob, ex, ey - 1, 0xFFE0BD85);
            graphics.fill(ex - 2, ey - 2, ex + 3, ey + 2, 0xFF5B3C21);
            graphics.fill(ex - 1, ey - 2, ex + 2, ey + 1, 0xFFD9B27B);
        }
        // hub
        MachineFx.ellipse(graphics, ox + 110, oy + 110 + bob, 5, 2, 0xFF5B3C21);
        MachineFx.ellipse(graphics, ox + 110, oy + 109 + bob, 3, 1, 0xFFE0BD85);

        // bubbles popping on the surface
        MachineFx.risingBubbles(graphics, ox + 44, oy + 104, 132, 8, t,
                working ? 8 : 3, 4, 0xFFF6D990, working ? 0.85 : 0.3, 1, 200);
        if (burning) {
            MachineFx.sparkles(graphics, ox + 36, oy + 104, 148, 10, t, 3, 8, 0xFFFFE0A0, 120);
        }
    }
}
