package com.pivomod.client.screen;

import com.pivomod.Pivomod;
import com.pivomod.client.MachineFx;
import com.pivomod.machine.MachineMenu;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Base screen of all machines: warm parchment background, progress arrow, fuel flame and the
 * status line. Subclasses add machine-specific widgets (thermometer, mode buttons, previews).
 *
 * <p>Every machine slot has a short caption right under it; hovering a machine slot shows its
 * full name and explanation, and hovering items in the player inventory shows the usual item
 * tooltip. To the right of the machine window a paper note lists what to do, step by step.
 */
public abstract class MachineScreen<M extends MachineMenu> extends AbstractContainerScreen<M> {
    protected static final ResourceLocation ARROW = Pivomod.id("textures/gui/progress_arrow.png");
    protected static final ResourceLocation FLAME = Pivomod.id("textures/gui/flame.png");
    private static final ResourceLocation NOTE = Pivomod.id("textures/gui/note.png");
    /** Machine panel (slots + captions) and the paper note pinned to its right. */
    public static final int PANEL_W = 220;
    public static final int PANEL_H = 224;
    private static final int NOTE_X = 224;
    private static final int NOTE_Y = 0;
    private static final int NOTE_W = 128;
    private static final int NOTE_H = 224;
    private static final int NOTE_TEXT_X = 11;
    private static final int NOTE_TITLE_Y = 10;
    private static final int NOTE_BODY_Y = 22;
    private static final int NOTE_LINE = 9;
    private static final int NOTE_TEXT_WIDTH = 106;
    /** The note paper has 21 ruled lines of 9 px; the last one sits at y = 202. */
    private static final int NOTE_MAX_LINES = 21;
    /** Width of a slot caption column: 2 lines fit between the slot columns. */
    private static final int SLOT_LABEL_WIDTH = 64;
    protected static final int TITLE_COLOR = 0x4A2F17;
    protected static final int LABEL_COLOR = 0x4A3520;
    private final ResourceLocation background;
    private final String noteKey;

    protected MachineScreen(M menu, Inventory inventory, Component title, String guiName) {
        super(menu, inventory, title);
        this.background = Pivomod.id("textures/gui/" + guiName + ".png");
        this.noteKey = guiName;
        this.imageWidth = NOTE_X + NOTE_W;
        this.imageHeight = PANEL_H;
    }

    /**
     * In 1.21.1 {@link AbstractContainerScreen#render} does not call {@code renderTooltip} on its
     * own (concrete vanilla container screens do it in their {@code render}); without this
     * override hovering a machine slot or an inventory item would show no tooltip at all.
     */
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        // Explicit texture size: the 6-argument blit assumes a 256x256 sheet and would stretch the 220x224 panel.
        graphics.blit(background, leftPos, topPos, 0.0F, 0.0F, PANEL_W, PANEL_H, PANEL_W, PANEL_H);
        renderMachine(graphics, partialTick, mouseX, mouseY);
        renderSlotLabels(graphics);
        renderNote(graphics);
    }

    /** Short captions under every machine slot, wrapped to at most two centred lines. */
    protected void renderSlotLabels(GuiGraphics graphics) {
        int count = Math.min(menu.machineSlotCount(), menu.slots.size());
        for (int i = 0; i < count; i++) {
            Slot slot = menu.getSlot(i);
            MachineMenu.SlotHint hint = menu.slotHint(i);
            if (hint == null) {
                continue;
            }
            List<FormattedCharSequence> lines = font.split(hint.label(), SLOT_LABEL_WIDTH);
            if (lines.size() > 2) {
                lines = lines.subList(0, 2);
            }
            int centerX = leftPos + slot.x + 8;
            int y = topPos + slot.y + 20;
            for (FormattedCharSequence line : lines) {
                graphics.drawString(font, line, centerX - font.width(line) / 2, y, LABEL_COLOR, false);
                y += 9;
            }
        }
    }

    /** Draws the paper note with its title and the wrapped step-by-step instruction text. */
    private void renderNote(GuiGraphics graphics) {
        int nx = leftPos + NOTE_X;
        int ny = topPos + NOTE_Y;
        graphics.fill(nx + 2, ny + 3, nx + NOTE_W + 2, ny + NOTE_H + 3, 0x50000000);
        graphics.fill(nx + 1, ny + 1, nx + NOTE_W + 1, ny + NOTE_H + 1, 0x30000000);
        graphics.blit(NOTE, nx, ny, 0.0F, 0.0F, NOTE_W, NOTE_H, NOTE_W, NOTE_H);
        graphics.drawString(font, Component.translatable("gui.pivomod.note.title"),
                nx + NOTE_TEXT_X, ny + NOTE_TITLE_Y, 0x8A2F1F, false);
        Component body = Component.translatable("gui.pivomod.note." + noteKey + ".text");
        int line = 0;
        for (String paragraph : body.getString().split("\n", -1)) {
            for (FormattedCharSequence seq : font.split(Component.literal(paragraph), NOTE_TEXT_WIDTH)) {
                if (line >= NOTE_MAX_LINES) {
                    return;
                }
                graphics.drawString(font, seq, nx + NOTE_TEXT_X, ny + NOTE_BODY_Y + line * NOTE_LINE,
                        0x2E3A55, false);
                line++;
            }
        }
    }

    /** Hovering a machine slot shows the item tooltip followed by the slot hint. */
    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (this.menu.getCarried().isEmpty() && this.hoveredSlot != null
                && this.hoveredSlot.index < this.menu.machineSlotCount()) {
            MachineMenu.SlotHint hint = this.menu.slotHint(this.hoveredSlot.index);
            if (hint != null) {
                if (this.hoveredSlot.hasItem()) {
                    ItemStack stack = this.hoveredSlot.getItem();
                    List<Component> lines = new ArrayList<>(this.getTooltipFromContainerItem(stack));
                    lines.add(Component.empty());
                    lines.addAll(hint.lines());
                    graphics.renderTooltip(this.font, lines, stack.getTooltipImage(), mouseX, mouseY);
                } else {
                    graphics.renderComponentTooltip(this.font, hint.lines(), mouseX, mouseY);
                }
                return;
            }
        }
        super.renderTooltip(graphics, mouseX, mouseY);
    }

    /** Draws machine-specific widgets; coordinates inside are relative to (leftPos, topPos). */
    protected abstract void renderMachine(GuiGraphics graphics, float partialTick, int mouseX, int mouseY);

    /** Draws the filled part of the 24x16 progress arrow (permille 0..1000) with flowing grains. */
    protected void drawArrow(GuiGraphics graphics, int x, int y, int permille) {
        int width = Mth.clamp(permille, 0, 1000) * 24 / 1000;
        if (width > 0) {
            int ax = leftPos + x;
            int ay = topPos + y;
            graphics.blit(ARROW, ax, ay, 0, 0, width, 16, 24, 16);
            if (width > 5) {
                double t = MachineFx.time();
                for (int i = 0; i < 3; i++) {
                    double phase = (t * 0.75 + i / 3.0) % 1.0;
                    if (phase < 0.0) {
                        phase += 1.0;
                    }
                    int dx = 1 + (int) Math.round(phase * Math.max(1, width - 5));
                    int dy = 7 + (int) Math.round(Math.sin(t * 5.8 + i * 2.1) * 1.6);
                    double fade = Math.sin(phase * Math.PI);
                    int alpha = (int) Math.round(70 + 170 * fade);
                    int color = MachineFx.argb(alpha, 0xF6C85E);
                    graphics.fill(ax + dx, ay + dy, ax + dx + 2, ay + dy + 2, color);
                    graphics.fill(ax + dx, ay + dy, ax + dx + 1, ay + dy + 1, MachineFx.argb(alpha, 0xFFF2C4));
                }
            }
        }
    }

    /** Draws a slim rounded progress bar with a copper frame (permille 0..1000) and a live sheen. */
    protected void drawProgressBar(GuiGraphics graphics, int x, int y, int width, int height, int permille, int fillColor) {
        int p = Mth.clamp(permille, 0, 1000);
        int bx = leftPos + x;
        int by = topPos + y;
        graphics.fill(bx - 1, by - 1, bx + width + 1, by + height + 1, 0xFF5B3A1B);
        graphics.fill(bx, by, bx + width, by + height, 0xFFD8C5A3);
        int filled = p * width / 1000;
        if (filled > 0) {
            graphics.fill(bx, by, bx + filled, by + height, 0xFF000000 | fillColor);
            graphics.fill(bx, by, bx + filled, by + 1, 0x55FFFFFF);
            double t = MachineFx.time();
            int sweep = bx + (int) Math.round((t * 24.0) % (filled + 18)) - 9;
            int s1 = Math.max(bx, sweep);
            int s2 = Math.min(bx + filled, sweep + 7);
            if (s2 > s1) {
                graphics.fill(s1, by, s2, by + height, 0x38FFFFFF);
            }
            if (height >= 5 && filled > 5) {
                for (int i = 0; i < Math.min(7, filled / 14 + 1); i++) {
                    double phase = (t * 0.55 + i * 0.19) % 1.0;
                    if (phase < 0.0) {
                        phase += 1.0;
                    }
                    int px = bx + 2 + (int) Math.round((filled - 4) * ((i * 0.37 + 0.11) % 1.0));
                    int py = by + height - 1 - (int) Math.round(phase * (height - 2));
                    graphics.fill(px, py, px + 1, py + 1, 0x88FFF4D6);
                }
            }
        }
    }

    /** Draws the burning flame (14x14) scaled by remaining fuel, with a pulsing glow and embers. */
    protected void drawFlame(GuiGraphics graphics, int x, int y, int burnTime, int burnTimeTotal) {
        if (burnTime <= 0 || burnTimeTotal <= 0) {
            return;
        }
        double t = MachineFx.time();
        int fx = leftPos + x;
        int fy = topPos + y;
        int flicker = (int) Math.round(Math.sin(t * 12.0 + x * 0.7) * 1.4);
        int height = Mth.clamp(burnTime * 14 / burnTimeTotal + flicker, 1, 14);
        int pulse = 46 + (int) Math.round(22 * (0.5 + 0.5 * Math.sin(t * 8.5 + x * 0.3)));
        MachineFx.ellipse(graphics, fx + 7, fy + 9, 10, 8, MachineFx.argb(pulse, 0xFF7A22));
        MachineFx.ellipse(graphics, fx + 7, fy + 10, 7, 5, MachineFx.argb(pulse / 2, 0xFFC844));
        graphics.blit(FLAME, fx, fy + 14 - height, 0, 14 - height, 14, height, 14, 14);
        for (int i = 0; i < 5; i++) {
            double phase = (t * (0.85 + i * 0.07) + i * 0.213) % 1.0;
            if (phase < 0.0) {
                phase += 1.0;
            }
            int px = fx + 4 + (i * 3) % 7 + (int) Math.round(Math.sin(t * 4.0 + i * 1.7) * 2.0);
            int py = fy + 12 - (int) Math.round(phase * 17.0);
            int alpha = (int) Math.round(220 * Math.sin(phase * Math.PI));
            if (alpha > 12) {
                graphics.fill(px, py, px + 1, py + 2, MachineFx.argb(alpha, 0xFFB23E));
                graphics.fill(px, py, px + 1, py + 1, MachineFx.argb(alpha, 0xFFF2B0));
            }
        }
    }

    protected void drawStatus(GuiGraphics graphics, Component label, int permille) {
        drawStatus(graphics, label, permille, 0x3F3528);
    }

    protected void drawStatus(GuiGraphics graphics, Component label, int permille, int color) {
        Component text = label;
        if (permille > 0 && permille < 1000) {
            text = Component.empty().append(label).append(Component.literal(" " + (permille / 10) + "%"));
        }
        Font font = this.font;
        graphics.drawString(font, text, leftPos + PANEL_W / 2 - font.width(text) / 2, topPos + 128, color, false);
    }

    /** Draws a compact colour swatch; returns the x coordinate right after it. */
    protected int drawSwatch(GuiGraphics graphics, int x, int y, int rgb) {
        graphics.fill(x, y, x + 8, y + 8, 0xFF3F2A12);
        graphics.fill(x + 1, y + 1, x + 7, y + 7, 0xFF000000 | (rgb & 0xFFFFFF));
        return x + 11;
    }

    /** Machine title centred in the parchment header. */
    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title,
                (PANEL_W - this.font.width(this.title)) / 2, 5, TITLE_COLOR, false);
    }

    /** Background colour of the HUD temperature pill for a given temperature. */
    public static int hudColor(float temp) {
        if (temp < 0.0F) return 0xFF7FC8FF;
        if (temp < 14.0F) return 0xFF7FD1C8;
        if (temp <= 26.0F) return 0xFF9BE07B;
        if (temp <= 35.0F) return 0xFFF2C14E;
        return 0xFFF2704A;
    }
}
