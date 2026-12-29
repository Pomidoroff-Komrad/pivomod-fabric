package com.pivomod.client.screen;

import com.pivomod.beer.BeerStyles;
import com.pivomod.client.ClientKeys;
import com.pivomod.component.BeerData;
import com.pivomod.item.AbstractBeerContainerItem;
import com.pivomod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Separate recipe-tree screen: a compact flowchart of the whole brewing chain with the
 * crafting hints and side recipes. Open with the Recipe Tree key (R by default) or from the
 * Brewer's Book. Hovering a card shows its crafting recipe and details.
 */
public class RecipeTreeScreen extends Screen {
    private static final int PANEL_W = 420;
    private static final int PANEL_H = 230;
    private static final int[] COL_X = {7, 147, 287};
    private static final int CARD_W = 126;
    private static final int CARD_H = 44;
    private static final int[] MAIN_Y = {30, 84, 138};
    private static final int BRANCH_Y = 192;
    private static final int BRANCH_H = 30;
    private static final int ARROW_COLOR = 0xFF8A6A3A;
    private static final int TEXT_DARK = 0x2E1D0E;
    private static final int TEXT_MUTED = 0x5A4630;

    private record TreeNode(String id, ItemStack icon, int col, int row, boolean branch) {
        int x() {
            return COL_X[col];
        }

        int y() {
            return branch ? BRANCH_Y : MAIN_Y[row];
        }

        int width() {
            return CARD_W;
        }

        int height() {
            return branch ? BRANCH_H : CARD_H;
        }
    }

    private final Screen parent;
    private final List<TreeNode> nodes = new ArrayList<>();
    /** Scale applied when the game window is too narrow for the whole panel. */
    private float scale = 1.0F;
    private int originX;
    private int originY;

    public RecipeTreeScreen() {
        this(null);
    }

    public RecipeTreeScreen(Screen parent) {
        super(Component.translatable("gui.pivomod.tree.title"));
        this.parent = parent;
    }

    private void addNode(String id, ItemStack icon, int col, int row) {
        nodes.add(new TreeNode(id, icon, col, row, false));
    }

    private void addBranch(String id, ItemStack icon, int col) {
        nodes.add(new TreeNode(id, icon, col, 0, true));
    }

    private void buildNodes() {
        if (!nodes.isEmpty()) {
            return;
        }
        // Row 1: raw material -> malthouse -> mill (left to right).
        addNode("barley", new ItemStack(ModItems.BARLEY_SEEDS), 0, 0);
        addNode("malthouse", new ItemStack(ModItems.MALTHOUSE), 1, 0);
        addNode("mill", new ItemStack(ModItems.MILL), 2, 0);
        // Row 2 flows back right to left: mash tun -> kettle -> fermenter.
        addNode("mash_tun", new ItemStack(ModItems.MASH_TUN), 2, 1);
        addNode("kettle", new ItemStack(ModItems.KETTLE), 1, 1);
        addNode("fermenter", new ItemStack(ModItems.FERMENTER), 0, 1);
        // Row 3 flows left to right: bottling -> conditioning -> ready beer.
        addNode("bottling_table", new ItemStack(ModItems.BOTTLING_TABLE), 0, 2);
        addNode("conditioning", new ItemStack(ModItems.BEER_BOTTLE), 1, 2);
        addNode("beer", new ItemStack(ModItems.BEER_GLASS), 2, 2);
        // Extra side recipes / tips shown below the main chain.
        addBranch("yeast", new ItemStack(ModItems.ALE_YEAST), 0);
        addBranch("orange", new ItemStack(ModItems.ORANGE), 1);
        ItemStack spoiled = AbstractBeerContainerItem.withBeer(new ItemStack(ModItems.BEER_BOTTLE),
                BeerData.fresh(BeerStyles.SPOILED_ID), null);
        addBranch("overheat", spoiled, 2);
    }

    @Override
    protected void init() {
        buildNodes();
        float fit = Math.min((width - 8.0F) / PANEL_W, (height - 8.0F) / PANEL_H);
        scale = Math.max(0.4F, Math.min(1.0F, fit));
        int panelW = Math.round(PANEL_W * scale);
        int panelH = Math.round(PANEL_H * scale);
        originX = (width - panelW) / 2;
        originY = (height - panelH) / 2;
        addRenderableWidget(new CloseButton(originX + panelW - 18,
                originY + Math.max(2, Math.round(5.0F * scale))));
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        int localMouseX = (int) Math.floor((mouseX - originX) / scale);
        int localMouseY = (int) Math.floor((mouseY - originY) / scale);

        graphics.pose().pushPose();
        graphics.pose().translate((float) originX, (float) originY, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);

        drawPanel(graphics);
        // Arrows first, cards on top so arrow ends tuck neatly under the cards.
        drawArrows(graphics);

        TreeNode hovered = null;
        for (TreeNode node : nodes) {
            int x = node.x();
            int y = node.y();
            boolean isHovered = localMouseX >= x && localMouseX < x + node.width()
                    && localMouseY >= y && localMouseY < y + node.height();
            if (isHovered) {
                hovered = node;
            }
            drawCard(graphics, node, x, y, isHovered);
        }
        graphics.pose().popPose();

        super.render(graphics, mouseX, mouseY, partialTick);
        if (hovered != null) {
            graphics.renderComponentTooltip(font, tooltipFor(hovered), mouseX, mouseY);
        }
    }

    private void drawPanel(GuiGraphics graphics) {
        // drop shadow
        graphics.fill(2, 3, PANEL_W + 2, PANEL_H + 3, 0x55000000);
        // dark outer frame with one-pixel rounded corners
        int frame = 0xFF3A2410;
        graphics.fill(1, 0, PANEL_W - 1, PANEL_H, frame);
        graphics.fill(0, 1, 1, PANEL_H - 1, frame);
        graphics.fill(PANEL_W - 1, 1, PANEL_W, PANEL_H - 1, frame);
        // parchment body
        graphics.fill(1, 1, PANEL_W - 1, PANEL_H - 1, 0xFFE6D3A8);
        // warm header band and rule
        graphics.fill(1, 1, PANEL_W - 1, 23, 0xFFD6BE8C);
        graphics.fill(8, 23, PANEL_W - 8, 24, 0xFF9A7647);
        // subtle paper edge highlight
        graphics.fill(2, 1, PANEL_W - 2, 2, 0x80FFFFFF);
        Component title = Component.translatable("gui.pivomod.tree.title");
        graphics.drawString(font, title, 10, 8, TEXT_DARK, false);
        Component keyHint = Component.literal("[")
                .append(ClientKeys.RECIPE_TREE.getTranslatedKeyMessage())
                .append("]");
        int keyX = PANEL_W - 22 - font.width(keyHint);
        graphics.drawString(font, keyHint, keyX, 8, 0x7A5A32, false);
        Component hint = Component.translatable("gui.pivomod.tree.hint");
        int hintX = 10 + font.width(title) + 12;
        if (hintX + font.width(hint) <= keyX - 8) {
            graphics.drawString(font, hint, hintX, 8, 0x7A5A32, false);
        }
    }

    private void drawArrows(GuiGraphics graphics) {
        int mid = 22;
        // Row 1: left -> centre -> right.
        drawArrowRight(graphics, COL_X[0] + CARD_W + 2, MAIN_Y[0] + mid - 4, ARROW_COLOR);
        drawArrowRight(graphics, COL_X[1] + CARD_W + 2, MAIN_Y[0] + mid - 4, ARROW_COLOR);
        // Down from row 1 right to row 2 right.
        int rightCenter = COL_X[2] + CARD_W / 2;
        drawArrowDown(graphics, rightCenter - 4, MAIN_Y[0] + CARD_H, ARROW_COLOR);
        // Row 2 flows right -> centre -> left.
        drawArrowLeft(graphics, COL_X[2] - 12, MAIN_Y[1] + mid - 4, ARROW_COLOR);
        drawArrowLeft(graphics, COL_X[1] - 12, MAIN_Y[1] + mid - 4, ARROW_COLOR);
        // Down from row 2 left to row 3 left.
        int leftCenter = COL_X[0] + CARD_W / 2;
        drawArrowDown(graphics, leftCenter - 4, MAIN_Y[1] + CARD_H, ARROW_COLOR);
        // Row 3: left -> centre -> right.
        drawArrowRight(graphics, COL_X[0] + CARD_W + 2, MAIN_Y[2] + mid - 4, ARROW_COLOR);
        drawArrowRight(graphics, COL_X[1] + CARD_W + 2, MAIN_Y[2] + mid - 4, ARROW_COLOR);
        // Thin divider above the optional side recipes.
        graphics.fill(9, BRANCH_Y - 6, PANEL_W - 9, BRANCH_Y - 5, 0x409A7647);
    }

    private void drawCard(GuiGraphics graphics, TreeNode node, int x, int y, boolean hovered) {
        int w = node.width();
        int h = node.height();
        int fill = hovered ? 0xFFFFF4D8 : (node.branch ? 0xFFEADBB6 : 0xFFF2E4C4);
        int border = hovered ? 0xFFD9A441 : 0xFF8A6A3A;
        // soft drop shadow
        graphics.fill(x + 1, y + 2, x + w + 1, y + h + 2, 0x24000000);
        // rounded border
        graphics.fill(x + 1, y, x + w - 1, y + h, border);
        graphics.fill(x, y + 1, x + 1, y + h - 1, border);
        graphics.fill(x + w - 1, y + 1, x + w, y + h - 1, border);
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
        graphics.fill(x + 2, y + 1, x + w - 2, y + 2, hovered ? 0x80FFFFFF : 0x40FFFFFF);
        // icon
        graphics.renderItem(node.icon, x + 5, y + (h - 16) / 2);
        int textX = x + 24;
        Component title = Component.translatable("gui.pivomod.tree." + node.id + ".title");
        if (node.branch) {
            graphics.drawString(font, title, textX, y + (h - 8) / 2, TEXT_DARK, false);
        } else {
            graphics.drawString(font, title, textX, y + 6, TEXT_DARK, false);
            Component sub = Component.translatable("gui.pivomod.tree." + node.id + ".sub");
            List<FormattedCharSequence> lines = font.split(sub, w - 24 - 5);
            int lineY = y + 18;
            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                graphics.drawString(font, lines.get(i), textX, lineY, TEXT_MUTED, false);
                lineY += 9;
            }
        }
    }

    private List<Component> tooltipFor(TreeNode node) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("gui.pivomod.tree." + node.id + ".title").withStyle(ChatFormatting.GOLD));
        String body = Component.translatable("gui.pivomod.tree." + node.id + ".desc").getString();
        for (String line : body.split("\n")) {
            lines.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }

    private static void drawArrowRight(GuiGraphics graphics, int x, int y, int color) {
        int argb = color | 0xFF000000;
        int[][] rows = {{3, 4}, {3, 5}, {3, 6}, {0, 8}, {0, 10}, {0, 8}, {3, 6}, {3, 5}, {3, 4}};
        for (int dy = 0; dy < rows.length; dy++) {
            graphics.fill(x + rows[dy][0], y + dy, x + rows[dy][1], y + dy + 1, argb);
        }
    }

    private static void drawArrowLeft(GuiGraphics graphics, int x, int y, int color) {
        int argb = color | 0xFF000000;
        int[][] rows = {{6, 7}, {5, 7}, {4, 7}, {2, 10}, {0, 10}, {2, 10}, {4, 7}, {5, 7}, {6, 7}};
        for (int dy = 0; dy < rows.length; dy++) {
            graphics.fill(x + rows[dy][0], y + dy, x + rows[dy][1], y + dy + 1, argb);
        }
    }

    private static void drawArrowDown(GuiGraphics graphics, int x, int y, int color) {
        int argb = color | 0xFF000000;
        int[][] rows = {{3, 5}, {3, 5}, {3, 5}, {3, 5}, {0, 8}, {1, 7}, {2, 6}, {3, 5}, {4, 5}};
        for (int dy = 0; dy < rows.length; dy++) {
            graphics.fill(x + rows[dy][0], y + dy, x + rows[dy][1], y + dy + 1, argb);
        }
    }

    /** Small square close button in the top-right corner of the panel. */
    private final class CloseButton extends AbstractButton {
        CloseButton(int x, int y) {
            super(x, y, 13, 13, Component.literal("x"));
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            boolean hovered = isHoveredOrFocused();
            int fill = hovered ? 0xFFB8523E : 0xFF8A3D2E;
            int border = 0xFF4B2F16;
            graphics.fill(getX(), getY(), getX() + width, getY() + height, border);
            graphics.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, fill);
            graphics.drawString(font, getMessage(), getX() + (width - font.width(getMessage())) / 2,
                    getY() + 3, 0xFFFFF2D5, false);
        }

        @Override
        public void onPress() {
            onClose();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
