package com.pivomod.machine.fermenter;

/**
 * Fermentation mode and duration in game ticks. Fermentation runs on its own once started:
 * the player only chooses top (ale) or bottom (lager) fermentation by yeast slot placement.
 */
public enum Fermentation {
    /** 5 minutes (6000 ticks). */
    TOP(6000),
    /** 8 minutes (9600 ticks). */
    BOTTOM(9600);

    public final int duration;

    Fermentation(int duration) {
        this.duration = duration;
    }
}
