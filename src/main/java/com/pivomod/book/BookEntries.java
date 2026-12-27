package com.pivomod.book;

import com.pivomod.Pivomod;
import com.pivomod.beer.BeerStyles;
import com.pivomod.component.BookNotes;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Identifiers and titles of the entries of the brewer's book. */
public final class BookEntries {
    /** The tutorial: an intro page followed by the eight steps of the brewing chain (see TutorialSteps). */
    public static final List<String> GUIDES = List.of(
            "guide_start",
            "guide_ingredients",
            "guide_lamp",
            "guide_malting",
            "guide_milling",
            "guide_mashing",
            "guide_boiling",
            "guide_fermenting",
            "guide_bottling",
            "guide_serving"
    );

    public static final int MAX_TITLE = 32;
    public static final int MAX_NOTES = 256;

    private BookEntries() {
    }

    public static List<String> recipeIds() {
        List<String> ids = new ArrayList<>();
        BeerStyles.all().keySet().forEach(id -> ids.add(id.getPath()));
        return ids;
    }

    public static boolean isGuide(String id) {
        return GUIDES.contains(id);
    }

    /**
     * Number of pages of an entry. Page 1 is the summary page (tasks, icon rows, short
     * explanation); guides have a second "in detail" page (p2) and the intro chapter has a
     * third page (p3) with the brewing chain and troubleshooting. Recipes have a single page.
     */
    public static int pageCount(String id) {
        if ("guide_start".equals(id)) {
            return 3;
        }
        return isGuide(id) ? 2 : 1;
    }

    /** Lang key of the title of an extra page ({@code page} is 1-based beyond the first page). */
    public static String extraTitleKey(String id, int page) {
        return "book.pivomod." + id + ".p" + (page + 1) + ".title";
    }

    /** Lang key of the body text of an extra page ({@code page} is 1-based beyond the first page). */
    public static String extraTextKey(String id, int page) {
        return "book.pivomod." + id + ".p" + (page + 1) + ".text";
    }

    public static boolean isRecipe(String id) {
        return BeerStyles.all().containsKey(Pivomod.id(id));
    }

    public static boolean isValid(String id) {
        return isGuide(id) || isRecipe(id);
    }

    public static String defaultTitleKey(String id) {
        return isRecipe(id) ? "book.pivomod.recipe." + id + ".title" : "book.pivomod." + id + ".title";
    }

    public static String defaultTextKey(String id) {
        return isRecipe(id) ? "book.pivomod.recipe." + id + ".text" : "book.pivomod." + id + ".text";
    }

    public static Component displayTitle(String id, BookNotes notes) {
        String custom = notes.title(id);
        return custom.isEmpty() ? Component.translatable(defaultTitleKey(id)) : Component.literal(custom);
    }
}
