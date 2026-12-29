package com.pivomod.client.widget;

import com.pivomod.client.MachineFx;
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

        // Live glass shine, rising bubbles in the mercury and a pulsing current-level tick.
        double t = MachineFx.time();
        graphics.fill(x + 13, y + 4, x + 14, y + 40, 0x44FFFFFF);
        int glintY = y + 4 + (int) Math.round((t * 11.0) % 36.0);
        graphics.fill(x + 10, glintY, x + 14, Math.min(y + 42, glintY + 2), 0x33FFFFFF);
        graphics.fill(x + 8, y + 46, x + 10, y + 49, 0x66FFFFFF);
        int liquidHeight = y + 43 - topY;
        if (liquidHeight > 4) {
            for (int i = 0; i < 3; i++) {
                double phase = (t * (0.5 + i * 0.08) + i * 0.31) % 1.0;
                if (phase < 0.0) {
                    phase += 1.0;
                }
                int by = y + 42 - (int) Math.round(phase * (liquidHeight - 1));
                int bx = x + 10 + (i % 3);
                if (by >= topY && by < y + 43) {
                    graphics.fill(bx, by, bx + 1, by + 1, 0xAAFFFFFF);
                }
            }
        }
        int pulse = 90 + (int) Math.round(80 * (0.5 + 0.5 * Math.sin(t * 3.6)));
        graphics.fill(x + 2, topY - 1, x + 8, topY + 2, MachineFx.argb(pulse / 2, 0xFFFFFF));

        // Numeric reading
        String label = Math.round(temp) + "\u00B0C";
        graphics.drawString(font, label, x + 12 - font.width(label) / 2, y + 57, color, false);
    }
}
