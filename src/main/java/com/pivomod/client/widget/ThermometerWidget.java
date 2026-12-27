package com.pivomod.client.widget;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/**
 * Code-drawn thermometer: bulb, tube, mercury column coloured by temperature, optional
 * green optimal zone and the numeric reading below. Used in machine screens.
 */
public final class ThermometerWidget {
    public static final int WIDTH = 28;
    public static final int HEIGHT = 68;
    public static final float MIN_TEMP = -10.0F;
    public static final float MAX_TEMP = 110.0F;
    /** Zone values that switch the green band off. */
    public static final float NO_ZONE = 1000.0F;

    private ThermometerWidget() {
    }

    public static int colorFor(float temp) {
        if (temp < 10.0F) return 0xFF5AA9E6;
        if (temp < 55.0F) return 0xFFE8A33D;
        if (temp < 90.0F) return 0xFFE2644A;
        return 0xFFE23D3D;
    }

    private static int tempToY(float temp, int y) {
        float fraction = (MAX_TEMP - temp) / (MAX_TEMP - MIN_TEMP);
        int rel = Math.round(fraction * 38.0F);
        return y + 3 + Mth.clamp(rel, 0, 38);
    }

    public static void render(GuiGraphics graphics, Font font, int x, int y, float temp, float optMin, float optMax) {
        // Outer tube and its pale interior
        graphics.fill(x + 9, y + 2, x + 15, y + 44, 0xFF2B2B2B);
        graphics.fill(x + 10, y + 3, x + 14, y + 43, 0xFFEDEAE0);

        // Optimal zone band on the left side of the tube
        if (optMax > optMin) {
            int zoneTop = tempToY(Mth.clamp(optMax, MIN_TEMP, MAX_TEMP), y);
            int zoneBottom = tempToY(Mth.clamp(optMin, MIN_TEMP, MAX_TEMP), y);
            if (zoneBottom > zoneTop) {
                graphics.fill(x + 4, zoneTop, x + 8, zoneBottom, 0xFF4CA65B);
            }
        }

        // Mercury column
        int color = colorFor(temp);
        int topY = tempToY(Mth.clamp(temp, MIN_TEMP, MAX_TEMP), y);
        graphics.fill(x + 10, topY, x + 14, y + 43, color);

        // Current temperature tick mark
        graphics.fill(x + 2, topY, x + 8, topY + 1, 0xFFFFFFFF);

        // Bulb (rounded cross shape)
        graphics.fill(x + 8, y + 42, x + 16, y + 55, 0xFF2B2B2B);
        graphics.fill(x + 6, y + 44, x + 18, y + 53, 0xFF2B2B2B);
        graphics.fill(x + 9, y + 44, x + 15, y + 53, color);
        graphics.fill(x + 8, y + 45, x + 16, y + 52, color);
        graphics.fill(x + 10, y + 43, x + 14, y + 53, color);

        // Numeric reading
        String label = Math.round(temp) + "\u00B0C";
        graphics.drawString(font, label, x + 12 - font.width(label) / 2, y + 57, color, false);
    }
}
