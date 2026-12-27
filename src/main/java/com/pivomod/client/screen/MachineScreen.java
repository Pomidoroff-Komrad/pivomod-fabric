package com.pivomod.client.screen;

import com.pivomod.Pivomod;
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

    /** Draws the filled part of the 24x16 progress arrow (permille 0..1000). */
    protected void drawArrow(GuiGraphics graphics, int x, int y, int permille) {
        int width = Mth.clamp(permille, 0, 1000) * 24 / 1000;
        if (width > 0) {
            graphics.blit(ARROW, leftPos + x, topPos + y, 0, 0, width, 16, 24, 16);
        }
    }

    /** Draws a slim rounded progress bar with a copper frame (permille 0..1000). */
    protected void drawProgressBar(GuiGraphics graphics, int x, int y, int width, int height, int permille, int fillColor) {
        int p = Mth.clamp(permille, 0, 1000);
        graphics.fill(leftPos + x - 1, topPos + y - 1, leftPos + x + width + 1, topPos + y + height + 1, 0xFF5B3A1B);
        graphics.fill(leftPos + x, topPos + y, leftPos + x + width, topPos + y + height, 0xFFD8C5A3);
        int filled = p * width / 1000;
        if (filled > 0) {
            graphics.fill(leftPos + x, topPos + y, leftPos + x + filled, topPos + y + height, 0xFF000000 | fillColor);
            graphics.fill(leftPos + x, topPos + y, leftPos + x + filled, topPos + y + 1, 0x55FFFFFF);
        }
    }

    /** Draws the burning flame (14x14) scaled by remaining fuel. */
    protected void drawFlame(GuiGraphics graphics, int x, int y, int burnTime, int burnTimeTotal) {
        if (burnTime <= 0 || burnTimeTotal <= 0) {
            return;
        }
        int height = Mth.clamp(burnTime * 14 / burnTimeTotal, 1, 14);
        graphics.blit(FLAME, leftPos + x, topPos + y + 14 - height, 0, 14 - height, 14, height, 14, 14);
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
