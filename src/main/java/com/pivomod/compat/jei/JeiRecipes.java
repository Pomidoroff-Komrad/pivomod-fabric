package com.pivomod.compat.jei;

/** JEI recipe view objects. They carry only what is needed to draw the recipe page. */
public final class JeiRecipes {
    private JeiRecipes() {
    }

    public record MaltingRecipe(int barleyCount, String malt) {
        public int maltCount() {
            return barleyCount;
        }
    }

    /** Mashing recipe variant: which crushed malt goes into the tun. */
    public record MashingRecipe(String malt) {
    }

    /**
     * Boiling recipe variant: hop cones (0..3), grain kind (pale/roasted) and optional spice id.
     */
    public record BoilingRecipe(int hops, String grain, String spice) {
    }

    /** Fermenting recipe variant: fermentation mode, optional orange juice and hop cone count (2 or 3). */
    public record FermentingRecipe(boolean bottom, boolean juice, int hops) {
    }

    /**
     * Bottling and pouring recipe variant.
     * pouring == false: bottling table, green beer + sugar + 2 empty bottles;
     * pouring == true: crafting table / hand, one ready bottle + 2 empty glasses.
     * juice selects the Orange Beer sample; bottom selects lager instead of ale.
     */
    public record BottlingRecipe(boolean pouring, boolean bottom, boolean juice) {
    }
}
