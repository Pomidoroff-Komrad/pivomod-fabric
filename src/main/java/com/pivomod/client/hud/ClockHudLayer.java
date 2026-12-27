package com.pivomod.client.hud;

import com.mojang.math.Axis;
import com.pivomod.Pivomod;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

/**
 * Cozy clock widget in the top-right corner of the HUD: analog sun/moon arrow, 24-hour
 * in-game time, time-of-day icon, weather icon and player coordinates.
 *
 * <p>Adapted for Minecraft 1.21.1 from the MIT-licensed <a href="https://github.com/PALLIEP/stardewclock">Stardew Clock</a>
 * by pallep (Copyright (c) 2026 pallep). The texture {@code textures/gui/stardew_clock.png}
 * comes from the same project. See {@code THIRD_PARTY_NOTICES.md}.
 */
public class ClockHudLayer implements LayeredDraw.Layer {
    private static final ResourceLocation ATLAS = Pivomod.id("textures/gui/stardew_clock.png");
    private static final int ATLAS_WIDTH = 131;
    private static final int ATLAS_HEIGHT = 59;
    private static final int PANEL_WIDTH = 71;
    private static final int PANEL_HEIGHT = 40;
    private static final int ARROW_WIDTH = 7;
    private static final int ARROW_HEIGHT = 19;
    private static final int SMALL_ICON_WIDTH = 12;
    private static final int SMALL_ICON_HEIGHT = 8;
    private static final int TEXT_COLOR = 0xFF33223A;
    private static final int MARGIN_X = 6;
    private static final int MARGIN_Y = 6;

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.options.hideGui) {
            return;
        }
        ClientLevel level = minecraft.level;
        int x = graphics.guiWidth() - PANEL_WIDTH - MARGIN_X;
        int y = MARGIN_Y;

        drawAtlasRegion(graphics, x, y, 0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        drawClockArrow(graphics, level, x, y);
        drawPeriodSlot(graphics, level, x, y);
        drawWeatherSlot(graphics, level, x, y);

        Font font = minecraft.font;
        drawCompactText(graphics, font, formatTime(level), x + 34, y + 5.5F, 34);
        BlockPos pos = minecraft.player.blockPosition();
        drawCompactText(graphics, font, pos.getX() + " " + pos.getY() + " " + pos.getZ(),
                x + 28.5F, y + 29, 37);
    }

    private static void drawCompactText(GuiGraphics graphics, Font font, String text, float x, float y, int maxWidth) {
        int width = font.width(text);
        float scale = Math.max(0.45F, Math.min(1.0F, maxWidth / (float) width));
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawString(font, text, 0, 0, TEXT_COLOR, false);
        graphics.pose().popPose();
    }

    private static void drawClockArrow(GuiGraphics graphics, ClientLevel level, int x, int y) {
        graphics.pose().pushPose();
        graphics.pose().translate(x + 21.5F, y + 20.0F, 0.0F);
        graphics.pose().mulPose(Axis.ZP.rotationDegrees(arrowAngle(level)));
        graphics.pose().translate(-3.5F, -17.5F, 0.0F);
        drawAtlasRegion(graphics, 0, 0, 72, 0, ARROW_WIDTH, ARROW_HEIGHT);
        graphics.pose().popPose();
    }

    private static long dayTicks(ClientLevel level) {
        return Math.floorMod(level.getDayTime(), 24000L);
    }

    private static float arrowAngle(ClientLevel level) {
        long ticks = dayTicks(level);
        if (ticks >= 18000L && ticks < 23000L) {
            return 360.0F;
        }
        if (ticks >= 23000L || ticks < 4000L) {
            return 180.0F;
        }
        return 180.0F + ticks / 18000.0F * 180.0F;
    }

    private static void drawPeriodSlot(GuiGraphics graphics, ClientLevel level, int x, int y) {
        switch (period(level)) {
            case MORNING -> drawAtlasIcon(graphics, x + 29, y + 16, 106, 9);
            case DAY -> drawAtlasIcon(graphics, x + 29, y + 16, 80, 9);
            case EVENING -> drawAtlasIcon(graphics, x + 29, y + 16, 119, 9);
            case NIGHT -> drawAtlasIcon(graphics, x + 29, y + 16, 93, 9);
        }
    }

    private static void drawWeatherSlot(GuiGraphics graphics, ClientLevel level, int x, int y) {
        if (level.isThundering()) {
            drawAtlasIcon(graphics, x + 53, y + 16, 106, 0);
        } else if (level.isRaining()) {
            drawAtlasIcon(graphics, x + 53, y + 16, 80, 0);
        } else {
            drawAtlasIcon(graphics, x + 53, y + 16, 93, 0);
        }
    }

    private static void drawAtlasIcon(GuiGraphics graphics, int x, int y, int u, int v) {
        drawAtlasRegion(graphics, x, y, u, v, SMALL_ICON_WIDTH, SMALL_ICON_HEIGHT);
    }

    private static void drawAtlasRegion(GuiGraphics graphics, int x, int y, int u, int v, int width, int height) {
        graphics.blit(ATLAS, x, y, (float) u, (float) v, width, height, ATLAS_WIDTH, ATLAS_HEIGHT);
    }

    private static String formatTime(ClientLevel level) {
        long ticks = dayTicks(level);
        int hour = (int) ((ticks / 1000L + 6L) % 24L);
        int minute = (int) ((ticks % 1000L) * 60L / 1000L);
        return String.format(Locale.ROOT, "%02d:%02d", hour, minute);
    }

    private static Period period(ClientLevel level) {
        long ticks = dayTicks(level);
        int hour = (int) ((ticks / 1000L + 6L) % 24L);
        if (hour >= 5 && hour < 10) {
            return Period.MORNING;
        }
        if (hour >= 10 && hour < 17) {
            return Period.DAY;
        }
        if (hour >= 17 && hour < 20) {
            return Period.EVENING;
        }
        return Period.NIGHT;
    }

    private enum Period {
        MORNING,
        DAY,
        EVENING,
        NIGHT
    }
}
