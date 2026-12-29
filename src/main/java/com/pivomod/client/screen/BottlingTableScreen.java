package com.pivomod.client.screen;

import com.pivomod.client.MachineFx;
import com.pivomod.machine.bottling.BottlingTableBlockEntity;
import com.pivomod.machine.bottling.BottlingTableMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BottlingTableScreen extends MachineScreen<BottlingTableMenu> {
    private static final int BOTTLE_OUTLINE = 0xFF314652;
    private static final int GLASS_TINT = 0xFFDCE8E4;
    private static final int BEER_DARK = 0xFFC86E18;
    private static final int BEER = 0xFFE8962B;
    private static final int BEER_LIGHT = 0xFFFFC35A;
    private static final int FOAM = 0xFFFFF6DD;

    public BottlingTableScreen(BottlingTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "bottling_table");
    }

    @Override
    protected void renderMachine(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int stage = menu.getData(BottlingTableBlockEntity.DATA_STAGE);
        int progress = menu.getData(BottlingTableBlockEntity.DATA_PROGRESS);
        boolean running = stage == BottlingTableBlockEntity.STAGE_RUNNING;
        drawBottlingScene(graphics, running, progress);
        drawArrow(graphics, 53, 21, progress);
        drawStatus(graphics, Component.translatable("gui.pivomod.bottling_table.stage." + stage), progress);
    }

    private void drawBottlingScene(GuiGraphics graphics, boolean running, int permille) {
        int ox = leftPos;
        int oy = topPos;
        double t = MachineFx.time();

        // conveyor belt along the bottom band with moving rollers and little bottles
        graphics.fill(ox + 4, oy + 116, ox + 216, oy + 123, 0xFF4A3524);
        graphics.fill(ox + 6, oy + 117, ox + 214, oy + 121, 0xFF70553A);
        graphics.fill(ox + 6, oy + 117, ox + 214, oy + 118, 0xFF9A7C57);
        int beltShift = (int) Math.round((t * (running ? 28.0 : 9.0)) % 16.0);
        for (int x = 10 - beltShift; x < 212; x += 16) {
            int x1 = Math.max(8, ox + x);
            int x2 = Math.min(ox + 212, ox + x + 6);
            if (x2 > x1) {
                graphics.fill(x1, oy + 119, x2, oy + 121, 0x88C2A57C);
            }
        }
        for (int x = 16; x < 210; x += 24) {
            MachineFx.ellipse(graphics, ox + x, oy + 121, 3, 2, 0xFF3A2819);
            graphics.fill(ox + x - 1, oy + 120, ox + x + 1, oy + 121, 0xFFB28A58);
        }
        // mini bottles riding the belt from left to right on the open right section
        for (int i = 0; i < 4; i++) {
            double phase = ((running ? t * 0.23 : t * 0.055) + i / 4.0) % 1.0;
            int bx = ox + 136 + (int) Math.round(phase * 70.0);
            int bob = (int) Math.round(Math.sin(t * 3.0 + i * 1.4) * 0.8);
            drawMiniBottle(graphics, bx, oy + 116 + bob);
        }

        // filling pipe and brass nozzle above the big bottle
        graphics.fill(ox + 30, oy + 62, ox + 37, oy + 78, 0xFF5B3C21);
        graphics.fill(ox + 32, oy + 62, ox + 35, oy + 78, 0xFFC28B4E);
        graphics.fill(ox + 26, oy + 72, ox + 41, oy + 77, 0xFF4B2F18);
        graphics.fill(ox + 28, oy + 73, ox + 39, oy + 75, 0xFF8C6038);
        graphics.fill(ox + 29, oy + 77, ox + 38, oy + 80, 0xFF6B4426);
        graphics.fill(ox + 31, oy + 80, ox + 36, oy + 82, 0xFFB98449);

        // small rotating tap wheel beside the pipe
        double valveAngle = t * (running ? 1.4 : 0.25);
        int vx = ox + 47;
        int vy = oy + 69;
        MachineFx.ellipseOutline(graphics, vx, vy, 6, 6, 1, 0xFF5B3C21);
        MachineFx.ellipse(graphics, vx, vy, 2, 2, 0xFFC28B4E);
        for (int i = 0; i < 3; i++) {
            double a = valveAngle + i * Math.PI / 3.0;
            MachineFx.line(graphics, vx, vy,
                    vx + (int) Math.round(Math.cos(a) * 5.0),
                    vy + (int) Math.round(Math.sin(a) * 5.0), 0xFF7A532E);
        }

        // beer stream when running, plus droplets when idle
        if (running) {
            int wiggle = (int) Math.round(Math.sin(t * 12.0) * 1.0);
            graphics.fill(ox + 32 + wiggle, oy + 82, ox + 34 + wiggle, oy + 87, MachineFx.argb(235, 0xF1A63A));
            graphics.fill(ox + 32 + wiggle, oy + 82, ox + 33 + wiggle, oy + 87, MachineFx.argb(245, 0xFFE4A0));
            MachineFx.fallingDots(graphics, ox + 30, oy + 82, 6, 7, t, 4, 11, 0xFFF5B24A, 235, 2.4, 1);
        } else {
            MachineFx.fallingDots(graphics, ox + 31, oy + 83, 5, 8, t * 0.6, 2, 11, 0xFFD98A2B, 170, 0.9, 1);
        }

        // big glass bottle being filled
        drawBigBottle(graphics, ox + 32, oy + 86, running, permille, t);
    }

    /** Big bottle: neck top at (cx-3, topY), body ends at topY+27. */
    private static void drawBigBottle(GuiGraphics graphics, int cx, int topY, boolean running, int permille, double t) {
        // neck
        graphics.fill(cx - 3, topY, cx + 4, topY + 8, BOTTLE_OUTLINE);
        graphics.fill(cx - 2, topY + 1, cx + 3, topY + 8, GLASS_TINT);
        // shoulders and body outline
        graphics.fill(cx - 5, topY + 7, cx + 6, topY + 12, BOTTLE_OUTLINE);
        graphics.fill(cx - 7, topY + 11, cx + 8, topY + 27, BOTTLE_OUTLINE);
        graphics.fill(cx - 6, topY + 26, cx + 7, topY + 28, BOTTLE_OUTLINE);
        // inner glass
        graphics.fill(cx - 4, topY + 10, cx + 5, topY + 12, GLASS_TINT);
        graphics.fill(cx - 6, topY + 12, cx + 7, topY + 26, GLASS_TINT);
        graphics.fill(cx - 5, topY + 25, cx + 6, topY + 27, GLASS_TINT);

        // animated liquid level inside the bottle
        float fraction = running ? 0.18F + 0.70F * Math.max(0, Math.min(1000, permille)) / 1000.0F : 0.24F;
        int innerTop = topY + 13;
        int innerBottom = topY + 26;
        int liquidHeight = Math.round((innerBottom - innerTop) * fraction);
        int surfaceY = innerBottom - liquidHeight;
        for (int x = cx - 6; x <= cx + 6; x++) {
            int wave = (int) Math.round(Math.sin(t * (running ? 6.0 : 2.2) + x * 0.75) * 1.1);
            int top = Math.max(innerTop, Math.min(innerBottom - 1, surfaceY + wave));
            graphics.fill(x, top, x + 1, innerBottom, (x + (int) Math.round(t * 2.0)) % 5 == 0 ? BEER_LIGHT : BEER);
            graphics.fill(x, innerBottom - 1, x + 1, innerBottom, BEER_DARK);
            graphics.fill(x, top, x + 1, Math.min(innerBottom, top + 2), BEER_LIGHT);
        }
        // foam cap and rising bubbles
        for (int i = 0; i < 4; i++) {
            int fx = cx - 5 + i * 3 + (int) Math.round(Math.sin(t * 1.7 + i) * 0.8);
            int fy = surfaceY - 1 + (int) Math.round(Math.cos(t * 2.2 + i * 1.3) * 0.7);
            graphics.fill(fx, fy, fx + 3, fy + 2, FOAM);
        }
        if (liquidHeight > 3) {
            MachineFx.risingBubbles(graphics, cx - 5, surfaceY, 11, innerBottom - surfaceY,
                    t, running ? 5 : 2, 5, 0x9A5A14, running ? 0.7 : 0.25, 1, 190);
        }
        // glass shine
        graphics.fill(cx - 4, topY + 14, cx - 3, topY + 24, 0x88FFFFFF);
        graphics.fill(cx - 3, topY + 12, cx - 2, topY + 14, 0x88FFFFFF);
        graphics.fill(cx + 5, topY + 14, cx + 6, topY + 21, 0x44FFFFFF);
        // splash sparkle at the mouth while pouring
        if (running) {
            MachineFx.sparkles(graphics, cx - 2, topY + 8, 6, 5, t, 3, 2, 0xFFFFF0C4, 190);
        }
    }

    /** Small 5x12 bottle on the conveyor belt, anchored at the bottom centre (x, bottomY). */
    private static void drawMiniBottle(GuiGraphics graphics, int x, int bottomY) {
        graphics.fill(x - 1, bottomY - 7, x + 2, bottomY + 1, 0xD0314652);
        graphics.fill(x, bottomY - 3, x + 1, bottomY, 0xFFE8962B);
        graphics.fill(x, bottomY - 6, x + 1, bottomY - 4, 0xFFDCE8E4);
        graphics.fill(x - 1, bottomY - 8, x + 2, bottomY - 7, 0xFF314652);
        graphics.fill(x, bottomY - 8, x + 1, bottomY - 6, 0xFFDCE8E4);
        graphics.fill(x, bottomY - 2, x + 1, bottomY - 1, 0xFFFFC966);
    }
}
