package com.pivomod.client.widget;

import com.pivomod.client.MachineFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/** Warm parchment-and-copper button used by machine screens; mouse and keyboard (Enter/Space). */
public class ParchmentButton extends AbstractButton {
    private final Runnable action;

    public ParchmentButton(int x, int y, int width, int height, Component label, Runnable action) {
        super(x, y, width, height, label);
        this.action = action;
    }

    public void setLabel(Component label) {
        setMessage(label);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean hovered = isHoveredOrFocused();
        boolean enabled = active;
        int fill = !enabled ? 0xFFB5A58A : hovered ? 0xFFE0AC63 : 0xFFC8924C;
        int border = 0xFF4B2F16;
        int highlight = enabled ? 0xFFFFE6B8 : 0xFFE2D5BE;
        int shadow = enabled ? 0xFF7A5128 : 0xFF857460;
        int x = getX(), y = getY(), w = width, h = height;
        // rounded corners: one-pixel cut
        graphics.fill(x + 1, y, x + w - 1, y + h, fill);
        graphics.fill(x, y + 1, x + 1, y + h - 1, fill);
        graphics.fill(x + w - 1, y + 1, x + w, y + h - 1, fill);
        // dark outer border
        graphics.fill(x + 1, y, x + w - 1, y + 1, border);
        graphics.fill(x + 1, y + h - 1, x + w - 1, y + h, border);
        graphics.fill(x, y + 1, x + 1, y + h - 1, border);
        graphics.fill(x + w - 1, y + 1, x + w, y + h - 1, border);
        // inner bevel
        if (enabled) {
            graphics.fill(x + 1, y + 1, x + w - 1, y + 2, highlight);
        }
        graphics.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, shadow);
        if (enabled) {
            // A soft highlight sweeps across the button while it is active.
            double t = MachineFx.time();
            int sweep = (int) Math.round((t * 24.0) % (w + 28.0)) - 14;
            int sx1 = Math.max(x + 1, x + sweep);
            int sx2 = Math.min(x + w - 1, x + sweep + 10);
            if (sx2 > sx1) {
                graphics.fill(sx1, y + 2, sx2, y + h - 2, hovered ? 0x40FFFFFF : 0x24FFFFFF);
            }
        }
        int textColor = enabled ? (hovered ? 0xFF2A1808 : 0xFF3A2410) : 0xFF71624E;
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, getMessage(), x + (w - font.width(getMessage())) / 2, y + (h - 8) / 2, textColor, false);
    }

    @Override
    public void onPress() {
        action.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
