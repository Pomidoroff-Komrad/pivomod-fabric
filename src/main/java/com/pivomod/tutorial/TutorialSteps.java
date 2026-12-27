package com.pivomod.tutorial;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The tutorial quest "First Brew": seventeen sequential steps from wild plants to the first sip
 * of pale ale. Each step owns one bit of {@link TutorialState#done}, belongs to one chapter of
 * the brewer's book (the {@code guide_*} entries) and is described by the lang keys
 * {@code quest.pivomod.<id>.title} (short task name) and {@code quest.pivomod.<id>.goal}
 * (what exactly to do, with numbers).
 */
public final class TutorialSteps {
    public static final int FIND_BARLEY = 1 << 0;
    public static final int FIND_HOPS = 1 << 1;
    public static final int GROW_BARLEY = 1 << 2;
    public static final int BUILD_MALTHOUSE = 1 << 3;
    public static final int MAKE_MALT = 1 << 4;
    public static final int BUILD_MILL = 1 << 5;
    public static final int CRUSH_MALT = 1 << 6;
    public static final int BUILD_MASH_TUN = 1 << 7;
    public static final int MAKE_WORT = 1 << 8;
    public static final int BUILD_KETTLE = 1 << 9;
    public static final int BOIL_WORT = 1 << 10;
    public static final int BUILD_FERMENTER = 1 << 11;
    public static final int MAKE_YEAST = 1 << 12;
    public static final int FERMENT_BEER = 1 << 13;
    public static final int BUILD_BOTTLING = 1 << 14;
    public static final int BOTTLE_BEER = 1 << 15;
    public static final int DRINK_BEER = 1 << 16;
    /** All steps done: 17 low bits set. */
    public static final int ALL = (1 << 17) - 1;

    /** One quest step: its 1-based number, bit in the done mask, lang id and book chapter. */
    public record Step(int number, int bit, String id, String chapter) {
        public String titleKey() {
            return "quest.pivomod." + id + ".title";
        }

        public String goalKey() {
            return "quest.pivomod." + id + ".goal";
        }

        /** Short highlighted line of the HUD tracker: which block or place to go to. */
        public String whereKey() {
            return "quest.pivomod." + id + ".where";
        }
    }

    /** The quest in order. The list index plus one is the step number shown to the player. */
    public static final List<Step> STEPS = List.of(
            new Step(1, FIND_BARLEY, "find_barley", "guide_ingredients"),
            new Step(2, FIND_HOPS, "find_hops", "guide_ingredients"),
            new Step(3, GROW_BARLEY, "grow_barley", "guide_ingredients"),
            new Step(4, BUILD_MALTHOUSE, "build_malthouse", "guide_malting"),
            new Step(5, MAKE_MALT, "make_malt", "guide_malting"),
            new Step(6, BUILD_MILL, "build_mill", "guide_milling"),
            new Step(7, CRUSH_MALT, "crush_malt", "guide_milling"),
            new Step(8, BUILD_MASH_TUN, "build_mash_tun", "guide_mashing"),
            new Step(9, MAKE_WORT, "make_wort", "guide_mashing"),
            new Step(10, BUILD_KETTLE, "build_kettle", "guide_boiling"),
            new Step(11, BOIL_WORT, "boil_wort", "guide_boiling"),
            new Step(12, BUILD_FERMENTER, "build_fermenter", "guide_fermenting"),
            new Step(13, MAKE_YEAST, "make_yeast", "guide_fermenting"),
            new Step(14, FERMENT_BEER, "ferment_beer", "guide_fermenting"),
            new Step(15, BUILD_BOTTLING, "build_bottling", "guide_bottling"),
            new Step(16, BOTTLE_BEER, "bottle_beer", "guide_bottling"),
            new Step(17, DRINK_BEER, "drink_beer", "guide_serving"));

    private static final Map<String, List<Step>> BY_CHAPTER = buildByChapter();

    private TutorialSteps() {
    }

    private static Map<String, List<Step>> buildByChapter() {
        Map<String, List<Step>> map = new LinkedHashMap<>();
        for (Step step : STEPS) {
            map.computeIfAbsent(step.chapter(), key -> new ArrayList<>()).add(step);
        }
        map.replaceAll((key, list) -> Collections.unmodifiableList(list));
        return Collections.unmodifiableMap(map);
    }

    /** Quest steps of a book chapter, in order (empty for the intro and the recipes). */
    public static List<Step> stepsOf(String chapter) {
        return BY_CHAPTER.getOrDefault(chapter, List.of());
    }

    /** Step owning the given single-bit mask, or {@code null}. */
    public static Step byBit(int bit) {
        for (Step step : STEPS) {
            if (step.bit() == bit) {
                return step;
            }
        }
        return null;
    }

    /** The first step that is not done yet, or {@code null} when the whole quest is complete. */
    public static Step active(int done) {
        for (Step step : STEPS) {
            if ((done & step.bit()) == 0) {
                return step;
            }
        }
        return null;
    }

    public static boolean isDone(Step step, int done) {
        return (done & step.bit()) != 0;
    }

    /** Number of completed steps. */
    public static int doneCount(int done) {
        int count = 0;
        for (Step step : STEPS) {
            if ((done & step.bit()) != 0) {
                count++;
            }
        }
        return count;
    }

    /** True when the chapter has quest steps and all of them are done. */
    public static boolean chapterDone(String chapter, int done) {
        List<Step> steps = stepsOf(chapter);
        if (steps.isEmpty()) {
            return false;
        }
        for (Step step : steps) {
            if (!isDone(step, done)) {
                return false;
            }
        }
        return true;
    }

    /** True when the current (first undone) step belongs to the chapter. */
    public static boolean chapterActive(String chapter, int done) {
        Step active = active(done);
        return active != null && active.chapter().equals(chapter);
    }

    /** Book chapter of the current step, or {@code null} when everything is done. */
    public static String chapterOfActive(int done) {
        Step active = active(done);
        return active == null ? null : active.chapter();
    }

    /** True for the steps that ask the player to place a machine block. */
    public static boolean isBuild(int bit) {
        return bit == BUILD_MALTHOUSE || bit == BUILD_MILL || bit == BUILD_MASH_TUN
                || bit == BUILD_KETTLE || bit == BUILD_FERMENTER || bit == BUILD_BOTTLING;
    }
}
