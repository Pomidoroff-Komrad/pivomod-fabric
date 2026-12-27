package com.pivomod.compat.jei;

/** JEI recipe view objects. They carry only what is needed to draw the recipe page. */
public final class JeiRecipes {
    private JeiRecipes() {
    }

    public record MaltingRecipe(int barleyCount) {
        public int maltCount() {
            return barleyCount;
        }
    }

    public record MashingRecipe() {
    }

    /** Boiling recipe variant: hops are optional and a spice may be added. */
    public record BoilingRecipe(boolean hops, String spice) {
    }

    public record FermentingRecipe(boolean bottom) {
    }

    /** pouring == false: bottling table; pouring == true: bottle -> two glasses. */
    public record BottlingRecipe(boolean pouring, boolean bottom) {
    }
}
