package com.pivomod.client;

import com.pivomod.tutorial.TutorialSteps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/**
 * Client-side copy of the "First Brew" quest mask plus the client-only feedback around it:
 * completion toasts, the chime, the HUD tracker toggle and the short "quest complete" panel.
 */
public final class ClientTutorial {
    /** How long the "first beer is brewed" panel stays on the HUD after the last step. */
    private static final long FINISHED_PANEL_MS = 15_000L;

    private static volatile int mask;
    private static boolean synced;
    private static boolean hidden;
    private static boolean collapsed;
    private static long finishedAtMs;

    private ClientTutorial() {
    }

    /** Bitmask of the completed quest steps ({@code TutorialSteps}). */
    public static int mask() {
        return mask;
    }

    /** True when the player hid the HUD tracker with the mod key. */
    public static boolean hidden() {
        return hidden;
    }

    /** Flips the HUD tracker visibility and returns the new state. */
    public static boolean toggleHidden() {
        hidden = !hidden;
        return hidden;
    }

    /** True when the tracker is minimized to the compact header strip. */
    public static boolean collapsed() {
        return collapsed;
    }

    /** Flips between the full tracker and the compact strip; returns the new collapsed state. */
    public static boolean toggleCollapsed() {
        collapsed = !collapsed;
        return collapsed;
    }

    /** True while the "first beer is brewed" panel should be shown after finishing the quest. */
    public static boolean showFinishedPanel() {
        return finishedAtMs > 0L && System.currentTimeMillis() - finishedAtMs < FINISHED_PANEL_MS;
    }

    /**
     * Applies the server's quest mask. The first packet of a session ({@code initial}) is
     * adopted silently; later changes announce completed steps with toasts and a chime.
     */
    public static void update(int newMask, boolean initial) {
        int old = mask;
        boolean wasSynced = synced;
        mask = newMask;
        synced = true;
        if (initial || !wasSynced || newMask == old) {
            return;
        }
        if (newMask == 0) {
            // The finished quest was restarted from the book: clear the "well done" panel so
            // the tracker shows step 1 again, even if the player had hidden it before.
            finishedAtMs = 0L;
            hidden = false;
            collapsed = false;
            return;
        }
        int newly = newMask & ~old;
        if (newly == 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getToasts() == null) {
            return;
        }
        if (newMask == TutorialSteps.ALL) {
            finishedAtMs = System.currentTimeMillis();
            minecraft.getToasts().addToast(TutorialToast.finished());
        } else if (Integer.bitCount(newly) == 1) {
            TutorialSteps.Step step = TutorialSteps.byBit(newly);
            if (step != null) {
                minecraft.getToasts().addToast(TutorialToast.stepDone(step));
            }
        } else {
            minecraft.getToasts().addToast(TutorialToast.manyDone(Integer.bitCount(newly), TutorialSteps.active(newMask)));
        }
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1.2F, 0.45F));
    }
}
