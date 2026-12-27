package com.pivomod.book;

import com.pivomod.client.ClientTutorial;
import com.pivomod.registry.ModItems;
import com.pivomod.tutorial.TutorialSteps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.function.Supplier;

/**
 * Page extras of the tutorial chapters: rows of item icons (what to craft, what to put into
 * which machine and what comes out after the arrow) and the quest chapter lookup shared with
 * the book screen. The quest steps themselves (checklist, progress) live in {@code TutorialSteps}.
 */
public final class BookTutorial {
    public static final String LABEL_FIND = "gui.pivomod.book.row.find";
    public static final String LABEL_CRAFT = "gui.pivomod.book.row.craft";
    public static final String LABEL_PUT = "gui.pivomod.book.row.put";
    public static final String LABEL_POUR = "gui.pivomod.book.row.pour";
    public static final String LABEL_GROW = "gui.pivomod.book.row.grow";

    /**
     * One cell of a row: an item icon with an optional count/caption drawn right after it,
     * or an arrow ({@code stack == null}) separating what goes in from what comes out.
     */
    public record PageItem(Supplier<ItemStack> stack, String count) {
        public static PageItem arrow() {
            return new PageItem(null, "");
        }

        public boolean isArrow() {
            return stack == null;
        }
    }

    /** A labelled row of cells, wrapped inside the page width. */
    public record Row(String labelKey, List<PageItem> items) {
    }

    private BookTutorial() {
    }

    private static PageItem it(ItemLike item) {
        return new PageItem(() -> new ItemStack(item), "");
    }

    private static PageItem it(ItemLike item, String count) {
        return new PageItem(() -> new ItemStack(item), count);
    }

    public static List<Row> rows(String entryId) {
        return switch (entryId) {
            case "guide_ingredients" -> List.of(
                    new Row(LABEL_FIND, List.of(it(ModItems.BARLEY_SEEDS), it(ModItems.BARLEY),
                            it(ModItems.HOP_RHIZOME), it(ModItems.HOPS),
                            it(ModItems.ORANGE), it(ModItems.ORANGE_SAPLING))));
            case "guide_lamp" -> List.of(
                    new Row(LABEL_CRAFT, List.of(it(Items.GLASS, "×3"), it(Items.IRON_INGOT), it(Items.GLOWSTONE_DUST))),
                    new Row(LABEL_GROW, List.of(it(ModItems.HEAT_LAMP), it(ModItems.BARLEY_SEEDS), it(ModItems.HOP_RHIZOME),
                            PageItem.arrow(), it(ModItems.BARLEY), it(ModItems.HOPS))));
            case "guide_malting" -> List.of(
                    new Row(LABEL_CRAFT, List.of(it(Items.OAK_PLANKS, "×7"), it(Items.CAULDRON), it(Items.FURNACE))),
                    new Row(LABEL_PUT, List.of(it(ModItems.BARLEY, "1–8"), it(Items.WATER_BUCKET), it(Items.COAL),
                            PageItem.arrow(), it(ModItems.MALT), it(Items.BUCKET))));
            case "guide_milling" -> List.of(
                    new Row(LABEL_CRAFT, List.of(it(Items.COBBLESTONE, "×3"), it(Items.IRON_INGOT), it(Items.OAK_PLANKS, "×3"))),
                    new Row(LABEL_PUT, List.of(it(ModItems.MALT), PageItem.arrow(), it(ModItems.CRUSHED_MALT))));
            case "guide_mashing" -> List.of(
                    new Row(LABEL_CRAFT, List.of(it(Items.IRON_INGOT, "×3"), it(Items.OAK_PLANKS, "×5"), it(Items.BUCKET),
                            it(ModItems.MASH_PADDLE))),
                    new Row(LABEL_PUT, List.of(it(ModItems.CRUSHED_MALT), it(Items.WATER_BUCKET), it(Items.COAL),
                            PageItem.arrow(), it(ModItems.WORT_BUCKET), it(ModItems.SPENT_GRAIN))));
            case "guide_boiling" -> List.of(
                    new Row(LABEL_CRAFT, List.of(it(Items.IRON_INGOT, "×5"), it(Items.BUCKET), it(Items.COBBLESTONE, "×3"))),
                    new Row(LABEL_PUT, List.of(it(ModItems.WORT_BUCKET), it(ModItems.HOPS), it(Items.COAL),
                            PageItem.arrow(), it(ModItems.COOLED_WORT_BUCKET), it(Items.BUCKET))),
                    new Row(LABEL_PUT, List.of(it(ModItems.CORIANDER), it(ModItems.ORANGE_PEEL),
                            it(ModItems.JUNIPER_BERRIES))));
            case "guide_fermenting" -> List.of(
                    new Row(LABEL_CRAFT, List.of(it(Items.IRON_INGOT, "×4"), it(Items.GLASS), it(Items.BUCKET), it(Items.OAK_PLANKS, "×3"))),
                    new Row(LABEL_PUT, List.of(it(ModItems.COOLED_WORT_BUCKET), it(ModItems.ALE_YEAST),
                            it(ModItems.ORANGE_JUICE), PageItem.arrow(), it(ModItems.GREEN_BEER_BUCKET),
                            it(Items.BUCKET), it(ModItems.ALE_YEAST))));
            case "guide_bottling" -> List.of(
                    new Row(LABEL_CRAFT, List.of(it(Items.OAK_PLANKS, "×3"), it(Items.GLASS, "×2"), it(Items.BUCKET), it(Items.OAK_FENCE, "×3"))),
                    new Row(LABEL_PUT, List.of(it(ModItems.GREEN_BEER_BUCKET), it(Items.SUGAR), it(ModItems.EMPTY_BOTTLE, "2"),
                            PageItem.arrow(), it(ModItems.BEER_BOTTLE, "×2"), it(Items.BUCKET))));
            case "guide_serving" -> List.of(
                    new Row(LABEL_CRAFT, List.of(it(Items.GLASS, "×3"), PageItem.arrow(), it(ModItems.EMPTY_GLASS))),
                    new Row(LABEL_POUR, List.of(it(ModItems.BEER_BOTTLE), it(ModItems.EMPTY_GLASS),
                            PageItem.arrow(), it(ModItems.BEER_GLASS))));
            default -> List.of();
        };
    }

    /** Book chapter of the quest step the player is on, or {@code null} when the quest is complete. */
    public static String currentChapterId() {
        return TutorialSteps.chapterOfActive(ClientTutorial.mask());
    }
}
