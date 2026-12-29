package com.pivomod.client.screen;

import com.pivomod.client.MachineFx;
import com.pivomod.machine.mill.MillBlockEntity;
import com.pivomod.machine.mill.MillMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class MillScreen extends MachineScreen<MillMenu> {
    public MillScreen(MillMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "mill");
    }

    @Override
    protected void renderMachine(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int stage = menu.getData(MillBlockEntity.DATA_STAGE);
        int progress = menu.getData(MillBlockEntity.DATA_PROGRESS);
        drawMillScene(graphics, stage == MillBlockEntity.STAGE_WORKING, progress);
        drawArrow(graphics, 84, 21, progress);
        drawStatus(graphics, Component.translatable("gui.pivomod.mill.stage." + stage), progress);
    }

    /** Animated watermill-style grindstone scene in the free space below the slots. */
    private void drawMillScene(GuiGraphics graphics, boolean working, int permille) {
        int ox = leftPos;
        int oy = topPos;
        double t = MachineFx.time();
        double angle = t * (working ? 2.7 : 0.35);

        // floor shadow
        MachineFx.ellipse(graphics, ox + 110, oy + 113, 44, 6, 0x28553C22);

        // wooden hopper above the stone
        graphics.fill(ox + 94, oy + 53, ox + 126, oy + 56, 0xFF5B3C21);
        graphics.fill(ox + 97, oy + 56, ox + 123, oy + 60, 0xFF7A532E);
        graphics.fill(ox + 100, oy + 60, ox + 120, oy + 64, 0xFF5B3C21);
        graphics.fill(ox + 95, oy + 53, ox + 125, oy + 54, 0xFF9A6C3E);
        graphics.fill(ox + 99, oy + 56, ox + 102, oy + 64, 0xFF8B6036);
        graphics.fill(ox + 118, oy + 56, ox + 121, oy + 64, 0xFF4D3119);
        // grain heap in the hopper
        MachineFx.ellipse(graphics, ox + 110, oy + 54, 11, 3, 0xFFD5A64C);
        MachineFx.ellipse(graphics, ox + 108, oy + 53, 6, 2, 0xFFF2D48A);
        MachineFx.sparkles(graphics, ox + 100, oy + 51, 20, 6, t, 4, 9, 0xFFFFE9A8, 150);

        // grain stream falling into the eye of the stone while working
        if (working) {
            MachineFx.fallingDots(graphics, ox + 104, oy + 64, 12, 17, t, 8, 3, 0xFFE5B85A, 235, 1.6, 2);
            MachineFx.fallingDots(graphics, ox + 107, oy + 66, 6, 14, t, 4, 7, 0xFFFFE3A0, 210, 1.9, 1);
        }

        // stone base and upper grinding face
        MachineFx.ellipse(graphics, ox + 110, oy + 98, 34, 13, 0xFF4E463B);
        MachineFx.ellipse(graphics, ox + 110, oy + 95, 33, 12, 0xFF7E7565);
        MachineFx.ellipse(graphics, ox + 110, oy + 91, 34, 13, 0xFF978E7C);
        MachineFx.ellipse(graphics, ox + 110, oy + 90, 29, 10, 0xFFB5AC98);
        MachineFx.ellipseOutline(graphics, ox + 110, oy + 90, 29, 10, 1, 0xFF6D6556);
        // rotating grooves on the runner stone
        for (int i = 0; i < 8; i++) {
            double a = angle + i * Math.PI / 4.0;
            int x1 = ox + 110 + (int) Math.round(Math.cos(a) * 7.0);
            int y1 = oy + 90 + (int) Math.round(Math.sin(a) * 2.4);
            int x2 = ox + 110 + (int) Math.round(Math.cos(a) * 25.0);
            int y2 = oy + 90 + (int) Math.round(Math.sin(a) * 8.6);
            MachineFx.line(graphics, x1, y1, x2, y2, 0xFF6B6252);
            MachineFx.line(graphics, x1 + 1, y1 + 1, x2 + 1, y2 + 1, 0x55FFF4D6);
        }
        // small wooden pegs turning with the stone
        for (int i = 0; i < 4; i++) {
            double a = angle + i * Math.PI / 2.0 + 0.35;
            int x = ox + 110 + (int) Math.round(Math.cos(a) * 17.0);
            int y = oy + 90 + (int) Math.round(Math.sin(a) * 6.0);
            graphics.fill(x - 1, y - 2, x + 2, y + 2, 0xFF5B3C21);
            graphics.fill(x - 1, y - 2, x + 1, y, 0xFFD0A066);
        }
        // central hub and rotating handle
        MachineFx.ellipse(graphics, ox + 110, oy + 90, 5, 2, 0xFF5B3C21);
        MachineFx.ellipse(graphics, ox + 110, oy + 89, 3, 1, 0xFF9A6C3E);
        int hx = ox + 110 + (int) Math.round(Math.cos(angle) * 23.0);
        int hy = oy + 90 + (int) Math.round(Math.sin(angle) * 7.8);
        graphics.fill(hx - 1, hy - 3, hx + 2, hy + 2, 0xFF5B3C21);
        graphics.fill(hx - 1, hy - 3, hx + 1, hy - 1, 0xFFB27E48);

        // flour dust curling off both sides of the stone
        int dustAlpha = working ? 120 : 55;
        MachineFx.steam(graphics, ox + 60, oy + 108, 32, t * 1.6, working ? 5 : 3, 2,
                0xFFF5EAD2, 22, 4, dustAlpha, 0.7);
        MachineFx.steam(graphics, ox + 128, oy + 108, 32, t * 1.6, working ? 5 : 3, 5,
                0xFFF5EAD2, 22, 4, dustAlpha, 0.7);
        if (working) {
            MachineFx.sparkles(graphics, ox + 78, oy + 66, 64, 38, t, 7, 4, 0xFFFFF6DE, 150);
        }

        // two sacks in the lower corners
        drawSack(graphics, ox + 30, oy + 88, 0xFFF0E2C0, 0xFFD8C59B, 0xFF9A7A4A);
        drawSack(graphics, ox + 190, oy + 88, 0xFFE6BF6C, 0xFFC7963F, 0xFF8B642D);
        // a little grain spilling from the right-hand sack
        MachineFx.sparkles(graphics, ox + 180, oy + 100, 20, 10, t, 4, 6, 0xFFFFDC8A, 130);
    }

    private static void drawSack(GuiGraphics graphics, int cx, int topY, int body, int shade, int tie) {
        MachineFx.ellipse(graphics, cx, topY + 24, 14, 3, 0x22553C22);
        MachineFx.ellipse(graphics, cx, topY + 17, 13, 11, body);
        MachineFx.ellipse(graphics, cx + 3, topY + 20, 9, 7, shade);
        MachineFx.ellipse(graphics, cx - 4, topY + 12, 5, 4, 0x55FFFFFF);
        graphics.fill(cx - 4, topY + 4, cx + 5, topY + 9, body);
        graphics.fill(cx - 5, topY + 7, cx + 6, topY + 9, tie);
        graphics.fill(cx - 6, topY + 2, cx + 7, topY + 5, shade);
        graphics.fill(cx - 4, topY + 2, cx + 4, topY + 3, body);
    }
}
