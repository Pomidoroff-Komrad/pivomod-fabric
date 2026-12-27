package com.pivomod.client.hud;

import com.pivomod.client.ClientTutorial;
import com.pivomod.client.TutorialIcons;
import com.pivomod.tutorial.TutorialSteps;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * Quest tracker right under the thermometer in the top-left corner: the icon of the current
 * step, "First Brew - done/total" with a thin progress bar, the task title, a highlighted
 * "where" line (which block or place to go to, drawn with a small arrow) and numbered hints
 * of what to do. Hidden once the whole quest is complete (after a short "well done" panel)
 * and toggled by the player with the mod key (K by default).
 *
 * <p>A small -/+ button in the top-right corner collapses the tracker to a compact strip
 * (icon, done/total, progress bar and the + button). Since Minecraft grabs the mouse during
 * gameplay, hold Left Alt to release the cursor, then click the button; or use the mod key.
 */
public class TutorialHudLayer implements LayeredDraw.Layer {
    private static final int X = 6;
    private static final int Y = 32;
    private static final int WIDTH = 164;
    private static final int COMPACT_WIDTH = 78;
    private static final int COMPACT_HEIGHT = 24;
    private static final int BUTTON_SIZE = 11;
    private static final int PAD = 5;
    private static final int TEXT_X = X + PAD + 1;
    private static final int TEXT_WIDTH = WIDTH - PAD * 2 - 2;
    private static final int MAX_TITLE_LINES = 2;
    private static final int MAX_WHERE_LINES = 2;
    private static final int MAX_GOAL_LINES = 9;

    private static final int BG = 0xC4100E0C;
    private static final int ACCENT = 0xFFE0B24A;
    private static final int HEADER = 0xFFC8B89E;
    private static final int TITLE = 0xFFFFD66B;
    private static final int WHERE = 0xFF8FD8EE;
    private static final int GOAL = 0xFFD2CABE;
    private static final int BAR_BG = 0x40FFFFFF;
    private static final int DONE = 0xFF9BE07B;

    /** True when the given screen-space mouse position is over the -/+ button. */
    public static boolean isOverCollapseButton(Minecraft minecraft) {
        int mask = ClientTutorial.mask();
        if (minecraft.screen != null || minecraft.player == null || mask == TutorialSteps.ALL
                || ClientTutorial.hidden()) {
            return false;
        }
        boolean collapsed = ClientTutorial.collapsed();
        int bx = buttonX(collapsed);
        int by = buttonY();
        double mx = minecraft.mouseHandler.xpos() * (double) minecraft.getWindow().getGuiScaledWidth()
                / minecraft.getWindow().getScreenWidth();
        double my = minecraft.mouseHandler.ypos() * (double) minecraft.getWindow().getGuiScaledHeight()
                / minecraft.getWindow().getScreenHeight();
        return mx >= bx && mx < bx + BUTTON_SIZE && my >= by && my < by + BUTTON_SIZE;
    }

    private static int buttonX(boolean collapsed) {
        return X + (collapsed ? COMPACT_WIDTH : WIDTH) - BUTTON_SIZE - 4;
    }

    private static int buttonY() {
        return Y + 4;
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.options.hideGui || ClientTutorial.hidden()) {
            return;
        }
        Font font = minecraft.font;
        int mask = ClientTutorial.mask();
        if (mask == TutorialSteps.ALL) {
            if (ClientTutorial.showFinishedPanel()) {
                renderFinished(graphics, font);
            }
            return;
        }
        TutorialSteps.Step step = TutorialSteps.active(mask);
        if (step == null) {
            return;
        }
        if (ClientTutorial.collapsed()) {
            renderCollapsed(graphics, font, step, mask);
            return;
        }
        int done = TutorialSteps.doneCount(mask);
        int total = TutorialSteps.STEPS.size();

        List<FormattedCharSequence> titleLines = font.split(Component.translatable(step.titleKey()), TEXT_WIDTH);
        if (titleLines.size() > MAX_TITLE_LINES) {
            titleLines = titleLines.subList(0, MAX_TITLE_LINES);
        }
        List<FormattedCharSequence> whereLines = font.split(Component.translatable(step.whereKey()), TEXT_WIDTH - 9);
        if (whereLines.size() > MAX_WHERE_LINES) {
            whereLines = whereLines.subList(0, MAX_WHERE_LINES);
        }
        List<FormattedCharSequence> goalLines = font.split(Component.translatable(step.goalKey()), TEXT_WIDTH);
        if (goalLines.size() > MAX_GOAL_LINES) {
            goalLines = goalLines.subList(0, MAX_GOAL_LINES);
        }

        int titleY = Y + 28;
        int whereY = titleY + titleLines.size() * 10 + 2;
        int goalY = whereY + whereLines.size() * 9 + 2;
        int height = goalY + goalLines.size() * 9 - Y + 4;

        drawPanel(graphics, WIDTH, height);
        graphics.renderFakeItem(TutorialIcons.forStep(step), X + 4, Y + 3);
        graphics.drawString(font, Component.translatable("gui.pivomod.tutorial.header", done, total), X + 23, Y + 8, HEADER, true);
        drawCollapseButton(graphics, false, isOverCollapseButton(minecraft));

        // Thin progress bar: how much of the quest is behind the player.
        int barX0 = X + 4;
        int barX1 = X + WIDTH - 4;
        int barY = Y + 23;
        graphics.fill(barX0, barY, barX1, barY + 2, BAR_BG);
        int fill = (barX1 - barX0) * done / total;
        if (fill > 0) {
            graphics.fill(barX0, barY, barX0 + fill, barY + 2, ACCENT);
        }

        int y = titleY;
        for (FormattedCharSequence line : titleLines) {
            graphics.drawString(font, line, TEXT_X, y, TITLE, true);
            y += 10;
        }
        // "Where to go" line: a small hand-drawn arrow plus the target, in a contrasting colour.
        y = whereY;
        for (int i = 0; i < whereLines.size(); i++) {
            if (i == 0) {
                drawArrow(graphics, TEXT_X, y + 1, WHERE);
                graphics.drawString(font, whereLines.get(i), TEXT_X + 9, y, WHERE, true);
            } else {
                graphics.drawString(font, whereLines.get(i), TEXT_X + 9, y, WHERE, true);
            }
            y += 9;
        }
        y = goalY;
        for (FormattedCharSequence line : goalLines) {
            graphics.drawString(font, line, TEXT_X, y, GOAL, true);
            y += 9;
        }
    }

    /** Compact tracker strip: icon, done/total, thin progress bar and the + expand button. */
    private void renderCollapsed(GuiGraphics graphics, Font font, TutorialSteps.Step step, int mask) {
        int done = TutorialSteps.doneCount(mask);
        int total = TutorialSteps.STEPS.size();
        drawPanel(graphics, COMPACT_WIDTH, COMPACT_HEIGHT);
        graphics.renderFakeItem(TutorialIcons.forStep(step), X + 4, Y + 3);
        graphics.drawString(font, done + "/" + total, X + 23, Y + 8, HEADER, true);
        int barX0 = X + 4;
        int barX1 = X + COMPACT_WIDTH - 4;
        int barY = Y + COMPACT_HEIGHT - 5;
        graphics.fill(barX0, barY, barX1, barY + 2, BAR_BG);
        int fill = (barX1 - barX0) * done / total;
        if (fill > 0) {
            graphics.fill(barX0, barY, barX0 + fill, barY + 2, ACCENT);
        }
        drawCollapseButton(graphics, true, isOverCollapseButton(Minecraft.getInstance()));
    }

    /**
     * Small square button in the top-right corner of the tracker: a minus bar to collapse the
     * panel or a plus sign to expand the compact strip. Drawn in code (no glyphs).
     */
    private static void drawCollapseButton(GuiGraphics graphics, boolean collapsed, boolean hovered) {
        int bx = buttonX(collapsed);
        int by = buttonY();
        int border = hovered ? 0xFFFFE6A8 : 0xFFC9A85A;
        int icon = hovered ? 0xFFFFFFFF : 0xFFFFE6A8;
        graphics.fill(bx, by, bx + BUTTON_SIZE, by + BUTTON_SIZE, 0xDD100E0C);
        graphics.fill(bx, by, bx + BUTTON_SIZE, by + 1, border);
        graphics.fill(bx, by + BUTTON_SIZE - 1, bx + BUTTON_SIZE, by + BUTTON_SIZE, border);
        graphics.fill(bx, by, bx + 1, by + BUTTON_SIZE, border);
        graphics.fill(bx + BUTTON_SIZE - 1, by, bx + BUTTON_SIZE, by + BUTTON_SIZE, border);
        graphics.fill(bx + 3, by + 5, bx + BUTTON_SIZE - 3, by + 6, icon);
        if (collapsed) {
            graphics.fill(bx + 5, by + 3, bx + 6, by + BUTTON_SIZE - 3, icon);
        }
    }

    /** Short "first beer is brewed" panel shown for a while after the final step. */
    private void renderFinished(GuiGraphics graphics, Font font) {
        Component title = Component.translatable("gui.pivomod.tutorial.done.title");
        List<FormattedCharSequence> subLines = font.split(Component.translatable("gui.pivomod.tutorial.done.subtitle"), TEXT_WIDTH);
        int titleY = Y + 28;
        int subY = titleY + 11;
        int height = subY + subLines.size() * 9 - Y + 5;

        drawPanel(graphics, WIDTH, height);
        graphics.renderFakeItem(TutorialIcons.finished(), X + 4, Y + 3);
        graphics.drawString(font, Component.translatable("gui.pivomod.tutorial.done.header"), X + 23, Y + 8, DONE, true);
        graphics.drawString(font, title, TEXT_X, titleY, TITLE, true);
        int y = subY;
        for (FormattedCharSequence line : subLines) {
            graphics.drawString(font, line, TEXT_X, y, GOAL, true);
            y += 9;
        }
    }

    private static void drawPanel(GuiGraphics graphics, int width, int height) {
        graphics.fill(X, Y, X + width, Y + height, BG);
        graphics.fill(X, Y, X + 1, Y + height, ACCENT);
        graphics.fill(X, Y, X + width, Y + 1, 0x40FFFFFF);
        graphics.fill(X, Y + height - 1, X + width, Y + height, 0x40000000);
    }

    /** Small 7x8 pixel right-pointing arrow in front of the "where" line (drawn in code). */
    private static void drawArrow(GuiGraphics graphics, int x, int y, int color) {
        int argb = color | 0xFF000000;
        int[][] rows = {{0, 2}, {1, 3}, {2, 4}, {3, 7}, {3, 7}, {2, 4}, {1, 3}, {0, 2}};
        for (int dy = 0; dy < rows.length; dy++) {
            graphics.fill(x + rows[dy][0], y + dy, x + rows[dy][1], y + dy + 1, argb);
        }
    }
}
