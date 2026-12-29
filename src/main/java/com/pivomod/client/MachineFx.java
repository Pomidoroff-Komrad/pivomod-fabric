package com.pivomod.client;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Small code-drawn animation toolkit shared by the machine screens: pixel ellipses, lines,
 * bubbles, steam puffs, falling grains and sparkles. Everything is deterministic from the
 * current real time, so menus keep moving even while a singleplayer world is paused.
 */
public final class MachineFx {
    private MachineFx() {
    }

    /** Animation clock in seconds (wraps once an hour, plenty for screen loops). */
    public static double time() {
        return (System.currentTimeMillis() % 3_600_000L) / 1000.0;
    }

    public static int argb(int alpha, int rgb) {
        int a = Math.max(0, Math.min(255, alpha));
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    public static int mix(int first, int second, float t) {
        float f = Math.max(0.0F, Math.min(1.0F, t));
        int r1 = (first >> 16) & 0xFF, g1 = (first >> 8) & 0xFF, b1 = first & 0xFF;
        int r2 = (second >> 16) & 0xFF, g2 = (second >> 8) & 0xFF, b2 = second & 0xFF;
        int r = Math.round(r1 + (r2 - r1) * f);
        int g = Math.round(g1 + (g2 - g1) * f);
        int b = Math.round(b1 + (b2 - b1) * f);
        return (r << 16) | (g << 8) | b;
    }

    private static int span(int rx, int ry, int dy) {
        if (rx < 0 || ry < 0 || Math.abs(dy) > ry) {
            return -1;
        }
        if (ry == 0) {
            return rx;
        }
        double f = 1.0 - (double) (dy * dy) / (double) (ry * ry);
        return (int) Math.round(rx * Math.sqrt(Math.max(0.0, f)));
    }

    /** Filled pixelated ellipse centered at (cx, cy). */
    public static void ellipse(GuiGraphics graphics, int cx, int cy, int rx, int ry, int color) {
        if (rx < 0 || ry < 0) {
            return;
        }
        for (int dy = -ry; dy <= ry; dy++) {
            int s = span(rx, ry, dy);
            if (s >= 0) {
                graphics.fill(cx - s, cy + dy, cx + s + 1, cy + dy + 1, color);
            }
        }
    }

    /** Pixelated ellipse outline of the given thickness. */
    public static void ellipseOutline(GuiGraphics graphics, int cx, int cy, int rx, int ry, int thickness, int color) {
        if (rx < 0 || ry < 0 || thickness <= 0) {
            return;
        }
        int irx = rx - thickness;
        int iry = ry - thickness;
        for (int dy = -ry; dy <= ry; dy++) {
            int outer = span(rx, ry, dy);
            if (outer < 0) {
                continue;
            }
            int inner = span(irx, iry, dy);
            int y = cy + dy;
            if (inner < 0) {
                graphics.fill(cx - outer, y, cx + outer + 1, y + 1, color);
            } else {
                if (outer > inner) {
                    graphics.fill(cx - outer, y, cx - inner, y + 1, color);
                    graphics.fill(cx + inner + 1, y, cx + outer + 1, y + 1, color);
                }
            }
        }
    }

    public static void rect(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color) {
        if (x2 > x1 && y2 > y1) {
            graphics.fill(x1, y1, x2, y2, color);
        }
    }

    /** One-pixel Bresenham line. */
    public static void line(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color) {
        int dx = Math.abs(x2 - x1);
        int sx = x1 < x2 ? 1 : -1;
        int dy = -Math.abs(y2 - y1);
        int sy = y1 < y2 ? 1 : -1;
        int err = dx + dy;
        while (true) {
            graphics.fill(x1, y1, x1 + 1, y1 + 1, color);
            if (x1 == x2 && y1 == y2) {
                return;
            }
            int e2 = 2 * err;
            if (e2 >= dy) {
                err += dy;
                x1 += sx;
            }
            if (e2 <= dx) {
                err += dx;
                y1 += sy;
            }
        }
    }

    /** Two-pixel thick line (used for spokes and stems). */
    public static void thickLine(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color) {
        line(graphics, x1, y1, x2, y2, color);
        line(graphics, x1 + 1, y1, x2 + 1, y2, color);
    }

    private static double rand(int index, int seed, int salt) {
        long v = (long) (index + 1) * 0x9E3779B1L + (long) seed * 0x85EBCA6BL + (long) salt * 0xC2B2AE35L;
        v ^= v >>> 15;
        v *= 0x2C1B3C6DL;
        v ^= v >>> 12;
        return (v & 0xFFFF) / 65536.0;
    }

    /** Small hollow-ish bubble with an outline, translucent pale center and a glint. */
    public static void bubble(GuiGraphics graphics, int x, int y, int radius, int fill, int outline) {
        if (radius <= 0) {
            graphics.fill(x, y, x + 1, y + 1, outline);
            return;
        }
        ellipse(graphics, x, y, radius, radius, outline);
        if (radius >= 2) {
            ellipse(graphics, x, y, radius - 1, radius - 1, fill);
            graphics.fill(x - radius / 2, y - radius / 2, x - radius / 2 + 1, y - radius / 2 + 1, 0xCCFFFFFF);
        }
    }

    /**
     * Bubbles rising through a rectangular region. {@code rgb} colours the outline; the inside
     * is pale and translucent. {@code speed} is cycles per second (0.12..0.6 looks natural).
     */
    public static void risingBubbles(GuiGraphics graphics, int x, int y, int width, int height,
                                     double t, int count, int seed, int rgb, double speed,
                                     int maxRadius, int maxAlpha) {
        if (width <= 0 || height <= 0 || count <= 0) {
            return;
        }
        for (int i = 0; i < count; i++) {
            double ownSpeed = speed * (0.7 + 0.6 * rand(i, seed, 2));
            double phase = (t * ownSpeed + i * 0.173 + seed * 0.097) % 1.0;
            if (phase < 0.0) {
                phase += 1.0;
            }
            int cx = x + (int) Math.round(width * (0.15 + 0.7 * rand(i, seed, 1))
                    + Math.sin(t * 2.1 + i * 1.7 + seed) * 2.5);
            int cy = y + height - 1 - (int) Math.round(phase * (height - 2));
            double envelope = Math.sin(phase * Math.PI);
            int alpha = (int) Math.round(maxAlpha * envelope);
            if (alpha < 6) {
                continue;
            }
            int r = 0 + (int) Math.round(rand(i, seed, 3) * maxRadius);
            if (r > 4) {
                r = 4;
            }
            int outline = argb(alpha, rgb);
            int fill = argb(alpha / 2, 0xF2F7FF);
            bubble(graphics, cx, cy, r, fill, outline);
        }
    }

    /** Soft steam or smoke puffs rising from a base line and fading out. */
    public static void steam(GuiGraphics graphics, int x, int y, int width, double t, int count, int seed,
                             int rgb, int rise, int maxSize, int maxAlpha, double speed) {
        if (width <= 0 || count <= 0) {
            return;
        }
        for (int i = 0; i < count; i++) {
            double ownSpeed = speed * (0.75 + 0.5 * rand(i, seed, 4));
            double phase = (t * ownSpeed + i * 0.137 + seed * 0.071) % 1.0;
            if (phase < 0.0) {
                phase += 1.0;
            }
            double envelope = Math.sin(phase * Math.PI) * (1.0 - 0.25 * phase);
            int alpha = (int) Math.round(maxAlpha * envelope);
            if (alpha < 4) {
                continue;
            }
            int cx = x + (int) Math.round(width * (0.12 + 0.76 * rand(i, seed, 1))
                    + Math.sin(t * 1.1 + i * 1.9 + seed) * (3.0 + phase * 5.0));
            int cy = y - (int) Math.round(phase * rise);
            int size = Math.max(2, (int) Math.round(2 + rand(i, seed, 2) * maxSize + phase * 2.0));
            int ry = Math.max(1, size * 3 / 4);
            ellipse(graphics, cx, cy, size, ry, argb(alpha, rgb));
            ellipse(graphics, cx - size / 2, cy - ry / 2, Math.max(1, size / 2), Math.max(1, ry / 2),
                    argb(Math.min(255, alpha + 20), 0xFFFFFF));
        }
    }

    /** Short droplets or grains falling straight down with a small horizontal wobble. */
    public static void fallingDots(GuiGraphics graphics, int x, int y, int width, int height, double t,
                                   int count, int seed, int rgb, int alpha, double speed, int maxSize) {
        if (width <= 0 || height <= 0 || count <= 0) {
            return;
        }
        for (int i = 0; i < count; i++) {
            double phase = (t * speed * (0.75 + 0.5 * rand(i, seed, 2)) + i * 0.193 + seed * 0.077) % 1.0;
            if (phase < 0.0) {
                phase += 1.0;
            }
            int cx = x + (int) Math.round(width * (0.1 + 0.8 * rand(i, seed, 1))
                    + Math.sin(t * 2.4 + i * 1.3 + seed) * 1.5);
            int cy = y + (int) Math.round(phase * height);
            int size = 1 + (int) Math.round(rand(i, seed, 3) * Math.max(0, maxSize - 1));
            double fade = Math.sin(Math.min(1.0, phase * 1.15) * Math.PI);
            int a = (int) Math.round(alpha * Math.max(0.25, fade));
            if (a < 5) {
                continue;
            }
            graphics.fill(cx, cy, cx + size, cy + size + 1, argb(a, rgb));
        }
    }

    /** Twinkling plus-shaped sparkles in a region. */
    public static void sparkles(GuiGraphics graphics, int x, int y, int width, int height, double t,
                                int count, int seed, int rgb, int maxAlpha) {
        if (width <= 0 || height <= 0 || count <= 0) {
            return;
        }
        for (int i = 0; i < count; i++) {
            double phase = (t * (0.45 + 0.35 * rand(i, seed, 2)) + i * 0.293 + seed * 0.113) % 1.0;
            if (phase < 0.0) {
                phase += 1.0;
            }
            double pulse = Math.sin(phase * Math.PI);
            int alpha = (int) Math.round(maxAlpha * pulse * pulse);
            if (alpha < 8) {
                continue;
            }
            int cx = x + 1 + (int) Math.round((width - 3) * rand(i, seed, 1));
            int cy = y + 1 + (int) Math.round((height - 3) * rand(i, seed, 3));
            int color = argb(alpha, rgb);
            graphics.fill(cx - 1, cy, cx + 2, cy + 1, color);
            graphics.fill(cx, cy - 1, cx + 1, cy + 2, color);
            if (alpha > 120) {
                graphics.fill(cx, cy, cx + 1, cy + 1, argb(Math.min(255, alpha + 30), 0xFFFFFF));
            }
        }
    }
}
