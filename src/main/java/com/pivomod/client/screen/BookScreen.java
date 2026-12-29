package com.pivomod.client.screen;

import com.pivomod.Pivomod;
import com.pivomod.beer.BeerStyle;
import com.pivomod.beer.BeerStyles;
import com.pivomod.book.BookEntries;
import com.pivomod.book.BookTutorial;
import com.pivomod.client.ClientTutorial;
import com.pivomod.component.BookNotes;
import com.pivomod.item.AbstractBeerContainerItem;
import com.pivomod.network.EditBookEntryPayload;
import com.pivomod.network.RestartTutorialPayload;
import com.pivomod.registry.ModComponents;
import com.pivomod.tutorial.TutorialSteps;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * The brewer's book: a two-page spread. Left page — table of contents (the tutorial chapters
 * of the "First Brew" quest and the recipes), right page — the selected entry. A tutorial
 * chapter shows its quest steps (✓ done, ▶ current, ○ ahead), rows of item icons (what to
 * gather, craft, put where, what comes out) and an explanation of the stage. Steps belong to
 * {@code TutorialSteps}; the text and icons are described by {@code BookTutorial}.
 *
 * <p>Contents rows and the action buttons are real widgets, so they work with mouse,
 * keyboard and accessibility narration alike.
 */
public class BookScreen extends Screen {
    private static final ResourceLocation TEXTURE = Pivomod.id("textures/gui/book.png");
    private static final int BOOK_W = 360;
    private static final int BOOK_H = 236;
    private static final int LEFT_X = 24;
    private static final int LEFT_W = 136;
    private static final int RIGHT_X = 200;
    private static final int RIGHT_W = 136;
    private static final int TOP = 18;
    private static final int LINE = 11;
    private static final int ROW_H = 17;
    private static final int CONTENT_BOTTOM = 206;
    private static final int BUTTON_Y = 209;
    private static final int BUTTON_H = 14;
    /** Width of the hand-drawn "→" arrow cell in icon rows. */
    private static final int ARROW_W = 12;

    private String selectedId = BookEntries.GUIDES.get(0);
    /** Zero-based page of the selected entry: 0 = summary page, 1+ = extra "in detail" pages. */
    private int page;
    private boolean initialised;
    private boolean recipesTab;
    private boolean editing;
    private BookNotes frameNotes = BookNotes.EMPTY;
    private EditBox titleBox;
    private MultiLineEditBox notesBox;
    private int leftPos;
    private int topPos;

    public BookScreen() {
        super(Component.translatable("item.pivomod.brewers_book"));
    }

    @Override
    protected void init() {
        leftPos = (width - BOOK_W) / 2;
        topPos = (height - BOOK_H) / 2;
        titleBox = null;
        notesBox = null;

        if (editing) {
            BookNotes notes = currentNotes();
            titleBox = new EditBox(this.font, leftPos + RIGHT_X + 2, topPos + 48, RIGHT_W - 4, 10,
                    Component.translatable("gui.pivomod.book.title_hint"));
            titleBox.setMaxLength(BookEntries.MAX_TITLE);
            titleBox.setValue(notes.title(selectedId));
            titleBox.setBordered(false);
            titleBox.setTextColor(0x3A2E22);
            titleBox.setHint(Component.translatable("gui.pivomod.book.title_hint").withStyle(ChatFormatting.DARK_GRAY));
            addRenderableWidget(titleBox);

            notesBox = new MultiLineEditBox(this.font, leftPos + RIGHT_X, topPos + 72, RIGHT_W, 92,
                    Component.translatable("gui.pivomod.book.notes_hint"), Component.translatable("gui.pivomod.book.notes"));
            notesBox.setCharacterLimit(BookEntries.MAX_NOTES);
            notesBox.setValue(notes.notes(selectedId));
            addRenderableWidget(notesBox);

            // 60 px wide: fits the Russian "Сохранить" (54 px) and "Очистить" (48 px) labels.
            addRenderableWidget(new BookButton(leftPos + RIGHT_X, topPos + 172, 60, BUTTON_H,
                    Component.translatable("gui.pivomod.book.save"), this::saveNotes));
            addRenderableWidget(new BookButton(leftPos + RIGHT_X + 64, topPos + 172, 60, BUTTON_H,
                    Component.translatable("gui.pivomod.book.clear"), this::clearEditors));
            addRenderableWidget(new BookButton(leftPos + RIGHT_X, topPos + 188, 60, BUTTON_H,
                    Component.translatable("gui.pivomod.book.cancel"), this::cancelEditing));
            setFocused(titleBox);
            return;
        }

        // On first open the book shows the short "How to start" cheat sheet while the player is
        // still on the first steps; after that it jumps to the current quest chapter.
        if (!initialised) {
            initialised = true;
            TutorialSteps.Step active = TutorialSteps.active(ClientTutorial.mask());
            if (active == null || active.number() <= 3) {
                selectedId = "guide_start";
            } else {
                selectedId = active.chapter();
            }
        }

        // Left page: two tabs (guides / recipes), each with a full-width list of entries.
        recipesTab = BookEntries.isRecipe(selectedId);
        int tabY = topPos + TOP + 13;
        int tabW = LEFT_W / 2 - 2;
        addRenderableWidget(new TabWidget(leftPos + LEFT_X - 2, tabY, tabW, 12,
                Component.translatable("gui.pivomod.book.section_guide"), false));
        addRenderableWidget(new TabWidget(leftPos + LEFT_X + LEFT_W / 2, tabY, tabW, 12,
                Component.translatable("gui.pivomod.book.section_recipes"), true));
        java.util.List<String> entries = recipesTab ? BookEntries.recipeIds() : BookEntries.GUIDES;
        int entryY = topPos + TOP + 31;
        for (String id : entries) {
            addRenderableWidget(new EntryWidget(id, leftPos + LEFT_X - 2, entryY - 2, LEFT_W + 2, 11));
            entryY += LINE;
        }
        int pages = BookEntries.pageCount(selectedId);
        if (page >= pages) {
            page = 0;
        }
        // Page turners on the bottom row: "Back" at the left, "Next" at the left on page 1
        // (next to the Edit button that sits at the right edge) and at the right on the rest.
        if (page > 0) {
            addRenderableWidget(new BookButton(leftPos + RIGHT_X, topPos + BUTTON_Y, 38, BUTTON_H,
                    Component.translatable("gui.pivomod.book.prev"), () -> turnPage(-1)));
        }
        if (page < pages - 1) {
            int nextX = page == 0 ? RIGHT_X : RIGHT_X + RIGHT_W - 38;
            addRenderableWidget(new BookButton(leftPos + nextX, topPos + BUTTON_Y, 38, BUTTON_H,
                    Component.translatable("gui.pivomod.book.next"), () -> turnPage(1)));
        }
        if (page == 0) {
            addRenderableWidget(new BookButton(leftPos + RIGHT_X + RIGHT_W - 58, topPos + BUTTON_Y, 58, BUTTON_H,
                    Component.translatable("gui.pivomod.book.edit"), () -> {
                editing = true;
                page = 0;
                rebuildWidgets();
            }));
        }
        // Bottom-left: the separate recipe-tree screen, and another quest run once finished.
        if (ClientTutorial.mask() == TutorialSteps.ALL) {
            addRenderableWidget(new BookButton(leftPos + LEFT_X, topPos + BUTTON_Y, 86, BUTTON_H,
                    Component.translatable("gui.pivomod.book.restart"), () -> {
                net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(RestartTutorialPayload.INSTANCE);
                this.onClose();
            }));
            addRenderableWidget(new BookButton(leftPos + LEFT_X + 88, topPos + BUTTON_Y, 48, BUTTON_H,
                    Component.translatable("gui.pivomod.book.tree"), () -> minecraft.setScreen(new RecipeTreeScreen(this))));
        } else {
            addRenderableWidget(new BookButton(leftPos + LEFT_X, topPos + BUTTON_Y, 64, BUTTON_H,
                    Component.translatable("gui.pivomod.book.tree"), () -> minecraft.setScreen(new RecipeTreeScreen(this))));
        }
    }

    private void turnPage(int delta) {
        int pages = BookEntries.pageCount(selectedId);
        int next = Math.max(0, Math.min(pages - 1, page + delta));
        if (next != page) {
            page = next;
            rebuildWidgets();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private BookNotes currentNotes() {
        if (minecraft == null || minecraft.player == null) {
            return BookNotes.EMPTY;
        }
        ItemStack book = EditBookEntryPayload.findBook(minecraft.player);
        return book.getOrDefault(ModComponents.BOOK_NOTES, BookNotes.EMPTY);
    }

    private void saveNotes() {
        String title = titleBox == null ? "" : titleBox.getValue();
        String notes = notesBox == null ? "" : notesBox.getValue();
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new EditBookEntryPayload(selectedId, title, notes));
        editing = false;
        rebuildWidgets();
    }

    private void clearEditors() {
        if (titleBox != null) titleBox.setValue("");
        if (notesBox != null) notesBox.setValue("");
    }

    private void cancelEditing() {
        editing = false;
        rebuildWidgets();
    }

    // ------------------------------------------------------------------ rendering

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        // Explicit texture size: the 6-argument blit assumes a 256x256 sheet and would stretch the book.
        graphics.blit(TEXTURE, leftPos, topPos, 0.0F, 0.0F, BOOK_W, BOOK_H, BOOK_W, BOOK_H);
        BookNotes notes = currentNotes();
        frameNotes = notes;
        if (!editing) {
            renderContents(graphics, notes);
        }
        if (page > 0 && !editing) {
            renderExtraPage(graphics);
        } else {
            renderEntry(graphics, notes);
        }
        int pages = BookEntries.pageCount(selectedId);
        if (pages > 1 && !editing) {
            String label = (page + 1) + "/" + pages;
            graphics.drawString(font, label, leftPos + RIGHT_X + 44, topPos + BUTTON_Y + 3, 0x7A3B2E, false);
        }
        // Widgets (contents rows, buttons, editors) go above the pages. Screen.render would draw the
        // blurred background a second time here and blur the book itself, so only the widgets are drawn.
        for (var child : children()) {
            if (!(child instanceof Renderable renderable)) continue;
            renderable.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    private void renderContents(GuiGraphics graphics, BookNotes notes) {
        int x = leftPos + LEFT_X;
        int y = topPos + TOP;
        // Headings are plain text with a thin rule underneath: ChatFormatting.BOLD turns wide
        // Cyrillic letters (ш, щ) into solid blobs in the default font, so it is never used here.
        Component header = Component.translatable("gui.pivomod.book.contents");
        graphics.drawString(font, header, x, y, 0x2E1D0E, false);
        graphics.fill(x, y + 10, x + font.width(header), y + 11, 0x557A5A2E);
        // subtle separator under the tab strip
        int lineY = topPos + TOP + 26;
        graphics.fill(x, lineY, x + LEFT_W, lineY + 1, 0x337A5A2E);
    }

    private void switchTab(boolean recipes) {
        if (recipesTab == recipes || editing) {
            return;
        }
        recipesTab = recipes;
        java.util.List<String> entries = recipes ? BookEntries.recipeIds() : BookEntries.GUIDES;
        if (!entries.contains(selectedId) && !entries.isEmpty()) {
            selectedId = entries.get(0);
        }
        page = 0;
        rebuildWidgets();
    }

    private void renderEntry(GuiGraphics graphics, BookNotes notes) {
        int x = leftPos + RIGHT_X;
        int y = topPos + TOP;
        if (editing) {
            graphics.drawString(font, Component.translatable("gui.pivomod.book.editing"), x, y, 0x2E1D0E, false);
            graphics.fill(x, y + 10, x + RIGHT_W, y + 11, 0x557A5A2E);
            graphics.drawString(font, Component.translatable("gui.pivomod.book.title_label"), x, topPos + 36, 0x7A3B2E, false);
            // parchment-toned field for the borderless title editor
            graphics.fill(x - 3, topPos + 45, x + RIGHT_W + 2, topPos + 61, 0xFFE2CFA4);
            graphics.fill(x - 3, topPos + 60, x + RIGHT_W + 2, topPos + 61, 0xFFB59A6C);
            graphics.drawString(font, Component.translatable("gui.pivomod.book.notes_label"), x, topPos + 63, 0x7A3B2E, false);
            return;
        }
        int limit = topPos + CONTENT_BOTTOM;

        // Entry title (the player's own title if set) in plain dark text with the tutorial
        // progress mark right after it; a thin rule separates the heading from the page body.
        Component title = BookEntries.displayTitle(selectedId, notes);
        int lastW = 0;
        int lastY = y;
        for (FormattedCharSequence line : font.split(title, RIGHT_W)) {
            if (y + 10 > limit) {
                break;
            }
            graphics.drawString(font, line, x, y, 0x2A1A0A, false);
            lastW = font.width(line);
            lastY = y;
            y += 11;
        }
        int mask = ClientTutorial.mask();
        if (!TutorialSteps.stepsOf(selectedId).isEmpty()) {
            if (lastW + 9 > RIGHT_W) {
                // no room after the title text: put the mark on its own small line
                y += 1;
                lastY = y;
                lastW = -3;
                y += 9;
            }
            if (TutorialSteps.chapterDone(selectedId, mask)) {
                drawCheck(graphics, x + lastW + 4, lastY + 1, 0x2E7D32);
            } else if (TutorialSteps.chapterActive(selectedId, mask)) {
                drawArrow(graphics, x + lastW + 4, lastY + 2, 0x9A5B00);
            }
        }
        y += 2;
        graphics.fill(x, y, x + RIGHT_W, y + 1, 0x557A5A2E);
        y += 4;

        // Quest checklist of the chapter: done (✓), current (▶) and upcoming (○) steps
        y = renderTasks(graphics, x, y, limit, selectedId, mask);
        if (y > limit) {
            return;
        }

        // Icon rows: what to craft, what to put into the machine, what comes out
        for (BookTutorial.Row row : BookTutorial.rows(selectedId)) {
            y = drawRow(graphics, x, y, limit, row);
            if (y > limit) {
                return;
            }
        }

        // Recipe stats: beer colour swatch drawn in code + wrapped plain-text numbers
        if (BookEntries.isRecipe(selectedId)) {
            BeerStyle style = BeerStyles.get(Pivomod.id(selectedId));
            if (y + 10 <= limit) {
                graphics.fill(x, y + 1, x + 7, y + 8, 0xFF3F2A12);
                graphics.fill(x + 1, y + 2, x + 6, y + 7, 0xFF000000 | style.color());
            }
            for (FormattedCharSequence line : font.split(AbstractBeerContainerItem.statsLine(style), RIGHT_W - 10)) {
                if (y + 10 > limit) {
                    break;
                }
                graphics.drawString(font, line, x + 10, y, 0x3F3F3F, false);
                y += 10;
            }
            y += 2;
        }

        // Body text
        Component body = Component.translatable(BookEntries.defaultTextKey(selectedId));
        List<FormattedCharSequence> lines = font.split(body, RIGHT_W);
        int maxLines = Math.max(0, (limit - y) / 10);
        drawClipped(graphics, lines, x, y, maxLines, 0x3A2E22);
        y += Math.min(lines.size(), maxLines) * 10;

        // Notes block (shown only once the player has written something)
        String noteText = notes.notes(selectedId);
        if (noteText.isEmpty()) {
            return;
        }
        int notesTop = y + 4;
        if (notesTop + 26 > limit) {
            return;
        }
        graphics.fill(x, notesTop, x + RIGHT_W, notesTop + 1, 0x557A5A2E);
        graphics.drawString(font, Component.translatable("gui.pivomod.book.notes"), x, notesTop + 4, 0x7A3B2E, false);
        int ny = notesTop + 15;
        int noteLines = (limit - ny) / 10;
        if (noteLines > 0) {
            drawClipped(graphics, font.split(Component.literal(noteText), RIGHT_W), x, ny, noteLines, 0x3A2E22);
        }
    }

    /**
     * Extra "in detail" page of a guide entry: a heading with a thin rule and the step-by-step
     * explanation text ({@code book.pivomod.<id>.p2.title/.text}, {@code .p3.*}).
     */
    private void renderExtraPage(GuiGraphics graphics) {
        int x = leftPos + RIGHT_X;
        int y = topPos + TOP;
        int limit = topPos + CONTENT_BOTTOM;
        Component title = Component.translatable(BookEntries.extraTitleKey(selectedId, page));
        for (FormattedCharSequence line : font.split(title, RIGHT_W)) {
            if (y + 10 > limit) {
                break;
            }
            graphics.drawString(font, line, x, y, 0x2E1D0E, false);
            y += 11;
        }
        y += 2;
        graphics.fill(x, y, x + RIGHT_W, y + 1, 0x557A5A2E);
        y += 5;
        Component body = Component.translatable(BookEntries.extraTextKey(selectedId, page));
        List<FormattedCharSequence> lines = font.split(body, RIGHT_W);
        int maxLines = Math.max(0, (limit - y) / 10);
        drawClipped(graphics, lines, x, y, maxLines, 0x3A2E22);
    }

    /**
     * Draws the quest checklist of a chapter: one entry per step with a tick (done), an arrow
     * (the step the player is on now) or a hollow square (still ahead). Long titles wrap to a
     * second line (at most two lines). Returns the next free y.
     */
    private int renderTasks(GuiGraphics graphics, int x, int y, int limit, String chapter, int mask) {
        List<TutorialSteps.Step> steps = TutorialSteps.stepsOf(chapter);
        if (steps.isEmpty()) {
            return y;
        }
        TutorialSteps.Step active = TutorialSteps.active(mask);
        for (TutorialSteps.Step step : steps) {
            boolean done = TutorialSteps.isDone(step, mask);
            boolean isActive = active != null && active.bit() == step.bit();
            List<FormattedCharSequence> lines = font.split(Component.translatable(step.titleKey()), RIGHT_W - 11);
            if (lines.size() > 2) {
                lines = lines.subList(0, 2);
            }
            if (y + lines.size() * 10 > limit) {
                return limit + 1;
            }
            int color;
            if (done) {
                drawCheck(graphics, x + 1, y + 2, 0x2E7D32);
                color = 0x6B5B48;
            } else if (isActive) {
                drawArrow(graphics, x + 2, y + 2, 0x9A5B00);
                color = 0x2A1A0A;
            } else {
                drawHollow(graphics, x + 1, y + 3, 0x9A8468);
                color = 0x8A7358;
            }
            int lineY = y + 1;
            for (FormattedCharSequence line : lines) {
                graphics.drawString(font, line, x + 10, lineY, color, false);
                lineY += 10;
            }
            y += lines.size() * 10;
        }
        return y + 2;
    }

    /**
     * Draws one labelled row of cells: 16x16 item icons (with an optional count after the icon)
     * and arrows "→" between what goes in and what comes out. Cells wrap inside the page width.
     * Returns the next free y, or a value above {@code limit} when the row does not fit anymore.
     */
    private int drawRow(GuiGraphics graphics, int x, int y, int limit, BookTutorial.Row row) {
        if (y + ROW_H > limit) {
            return limit + 1;
        }
        Component label = Component.translatable(row.labelKey());
        graphics.drawString(font, label, x, y + 4, 0x7A3B2E, false);
        int cx = x + font.width(label) + 3;
        boolean firstOnLine = true;
        for (BookTutorial.PageItem item : row.items()) {
            int cellW;
            if (item.isArrow()) {
                cellW = ARROW_W;
                if (!firstOnLine && cx + cellW > x + RIGHT_W) {
                    y += ROW_H;
                    if (y + ROW_H > limit) {
                        return limit + 1;
                    }
                    cx = x;
                }
                drawArrowRight(graphics, cx + 1, y + 4, 0x7A3B2E);
                cx += cellW + 1;
                firstOnLine = false;
                continue;
            }
            ItemStack stack = item.stack().get();
            String count = item.count();
            cellW = 16 + (count.isEmpty() ? 0 : font.width(count) + 1);
            if (!firstOnLine && cx + cellW > x + RIGHT_W) {
                y += ROW_H;
                if (y + ROW_H > limit) {
                    return limit + 1;
                }
                cx = x;
            }
            graphics.renderItem(stack, cx, y);
            if (!count.isEmpty()) {
                graphics.drawString(font, count, cx + 17, y + 4, 0x3A2E22, false);
            }
            cx += cellW + 1;
            firstOnLine = false;
        }
        return y + ROW_H;
    }

    /** Small 8x6 pixel tick mark (completed tutorial step). */
    private static void drawCheck(GuiGraphics graphics, int x, int y, int color) {
        int argb = color | 0xFF000000;
        int[][] pixels = {{0, 3}, {1, 4}, {2, 5}, {3, 4}, {4, 3}, {5, 2}, {6, 1}, {7, 0}};
        for (int[] p : pixels) {
            graphics.fill(x + p[0], y + p[1], x + p[0] + 1, y + p[1] + 1, argb);
        }
    }

    /** Small right-pointing triangle (the step to do next). */
    private static void drawArrow(GuiGraphics graphics, int x, int y, int color) {
        int argb = color | 0xFF000000;
        graphics.fill(x, y, x + 1, y + 6, argb);
        graphics.fill(x + 1, y + 1, x + 2, y + 5, argb);
        graphics.fill(x + 2, y + 2, x + 3, y + 4, argb);
        graphics.fill(x + 3, y + 3, x + 4, y + 4, argb);
    }

    /** Small 5x5 hollow square (a quest step that is still ahead). */
    private static void drawHollow(GuiGraphics graphics, int x, int y, int color) {
        int argb = color | 0xFF000000;
        graphics.fill(x, y, x + 5, y + 1, argb);
        graphics.fill(x, y + 4, x + 5, y + 5, argb);
        graphics.fill(x, y + 1, x + 1, y + 4, argb);
        graphics.fill(x + 4, y + 1, x + 5, y + 4, argb);
    }

    /**
     * 10x9 pixel right arrow for the "what goes in → what comes out" rows. Drawn in code because
     * the default font's Unicode arrow falls back to a thin fallback font that is hard to read.
     */
    private static void drawArrowRight(GuiGraphics graphics, int x, int y, int color) {
        int argb = color | 0xFF000000;
        int[][] rows = {{3, 4}, {3, 5}, {3, 6}, {0, 8}, {0, 10}, {0, 8}, {3, 6}, {3, 5}, {3, 4}};
        for (int dy = 0; dy < rows.length; dy++) {
            graphics.fill(x + rows[dy][0], y + dy, x + rows[dy][1], y + dy + 1, argb);
        }
    }

    /** Draws wrapped lines, clipping to maxLines and marking clipped text with an ellipsis inside the width. */
    private void drawClipped(GuiGraphics graphics, List<FormattedCharSequence> lines, int x, int y, int maxLines, int color) {
        if (maxLines <= 0 || lines.isEmpty()) {
            return;
        }
        boolean clipped = lines.size() > maxLines;
        if (!clipped) {
            for (FormattedCharSequence line : lines) {
                graphics.drawString(font, line, x, y, color, false);
                y += 10;
            }
            return;
        }
        int fullLines = Math.max(0, maxLines - 1);
        for (int i = 0; i < fullLines; i++) {
            graphics.drawString(font, lines.get(i), x, y, color, false);
            y += 10;
        }
        StringBuilder text = new StringBuilder();
        lines.get(maxLines - 1).accept((index, style, codePoint) -> {
            text.appendCodePoint(codePoint);
            return true;
        });
        String ellipsis = "...";
        String tail = font.plainSubstrByWidth(text.toString(), RIGHT_W - font.width(ellipsis) - 1) + ellipsis;
        graphics.drawString(font, tail, x, y, color, false);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (editing && keyCode == 256) {
            cancelEditing();
            return true;
        }
        if (!editing && getFocused() == null && BookEntries.pageCount(selectedId) > 1) {
            if (keyCode == 263) {  // left arrow: previous page
                turnPage(-1);
                return true;
            }
            if (keyCode == 262) {  // right arrow: next page
                turnPage(1);
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    // ------------------------------------------------------------------ widgets

    /** Tab of the left page: switches between the tutorial chapters and the recipe list. */
    private final class TabWidget extends AbstractButton {
        private final boolean recipes;

        TabWidget(int x, int y, int width, int height, Component label, boolean recipes) {
            super(x, y, width, height, label);
            this.recipes = recipes;
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            boolean selected = recipesTab == recipes;
            if (selected) {
                graphics.fill(getX(), getY(), getX() + width, getY() + height, 0x557A5A2E);
                graphics.fill(getX(), getY() + height - 2, getX() + width, getY() + height, 0xAA7A3B2E);
            } else if (isHoveredOrFocused()) {
                graphics.fill(getX(), getY(), getX() + width, getY() + height, 0x2A7A5A2E);
            }
            int color = selected ? 0x2E1D0E : 0x6B5B48;
            graphics.drawString(font, getMessage(), getX() + (width - font.width(getMessage())) / 2,
                    getY() + 2, color, false);
        }

        @Override
        public void onPress() {
            switchTab(recipes);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** A clickable row of the table of contents: highlight + title (custom title when set) + progress mark. */
    private final class EntryWidget extends AbstractButton {
        private final String entryId;

        EntryWidget(String entryId, int x, int y, int width, int height) {
            super(x, y, width, height, Component.translatable(BookEntries.defaultTitleKey(entryId)));
            this.entryId = entryId;
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            boolean selected = entryId.equals(selectedId);
            if (selected) {
                graphics.fill(getX(), getY(), getX() + width, getY() + height, 0x557A5A2E);
            } else if (isHoveredOrFocused()) {
                graphics.fill(getX(), getY(), getX() + width, getY() + height, 0x2A7A5A2E);
            }
            // Notes are fetched once per frame in render(), not once per entry.
            String custom = frameNotes.title(entryId);
            String text = custom.isEmpty() ? Component.translatable(BookEntries.defaultTitleKey(entryId)).getString() : custom;
            boolean hasTasks = !TutorialSteps.stepsOf(entryId).isEmpty();
            int maxText = hasTasks ? LEFT_W - 15 : LEFT_W - 6;
            if (font.width(text) > maxText) {
                text = font.plainSubstrByWidth(text, maxText - font.width("...")) + "...";
            }
            int color = selected ? 0x1A1208 : (custom.isEmpty() ? 0x4A3A28 : 0x1E4D8C);
            graphics.drawString(font, text, getX() + 4, getY() + 2, color, false);
            if (hasTasks) {
                int mask = ClientTutorial.mask();
                int markX = getX() + width - 10;
                if (TutorialSteps.chapterDone(entryId, mask)) {
                    drawCheck(graphics, markX - 2, getY() + 2, 0x2E7D32);
                } else if (TutorialSteps.chapterActive(entryId, mask)) {
                    drawArrow(graphics, markX - 1, getY() + 3, 0x9A5B00);
                }
            }
        }

        @Override
        public void onPress() {
            if (!entryId.equals(selectedId)) {
                selectedId = entryId;
                page = 0;
                rebuildWidgets();
            }
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** A brown page-styled button: the only action widgets of the book. */
    private final class BookButton extends AbstractButton {
        private final Runnable action;

        BookButton(int x, int y, int width, int height, Component label, Runnable action) {
            super(x, y, width, height, label);
            this.action = action;
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            boolean hovered = isHoveredOrFocused();
            int fill = hovered ? 0xFFB08A55 : 0xFF9A7647;
            graphics.fill(getX(), getY(), getX() + width, getY() + height, fill);
            graphics.fill(getX(), getY(), getX() + width, getY() + 1, 0xFF6B4E2B);
            graphics.fill(getX(), getY() + height - 1, getX() + width, getY() + height, 0xFF6B4E2B);
            graphics.fill(getX(), getY(), getX() + 1, getY() + height, 0xFF6B4E2B);
            graphics.fill(getX() + width - 1, getY(), getX() + width, getY() + height, 0xFF6B4E2B);
            graphics.drawString(font, getMessage(), getX() + (width - font.width(getMessage())) / 2,
                    getY() + (height - 8) / 2, 0xFFFFF2D5, false);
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
}
