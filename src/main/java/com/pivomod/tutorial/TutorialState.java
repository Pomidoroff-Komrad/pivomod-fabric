package com.pivomod.tutorial;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Player's progress in the "First Brew" quest, stored as the {@code pivomod:tutorial} data
 * attachment. Both fields are bitmasks over {@link TutorialSteps}:
 * <ul>
 *   <li>{@code done} - completed quest steps (always a prefix of the chain);</li>
 *   <li>{@code flags} - events that happened: placed machines (bits of the build steps), the
 *       first drink of beer ({@code DRINK_BEER}) and, during a replay, freshly acquired items
 *       or harvested barley (the step bit is set once the player gets that product anew).
 *       They may arrive before their step is active.</li>
 *   <li>{@code replaying} - true after the completed quest was restarted from the book: only
 *       fresh events of this run count, old stock and already placed machines are ignored.</li>
 *   <li>{@code bookGiven} - true once the starter brewer's book was handed out on the player's
 *       first appearance in a world, so it is never duplicated on later logins.</li>
 * </ul>
 */
public class TutorialState {
    public static final Codec<TutorialState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("done", 0).forGetter(state -> state.done),
            Codec.INT.optionalFieldOf("flags", 0).forGetter(state -> state.flags),
            Codec.BOOL.optionalFieldOf("replaying", false).forGetter(state -> state.replaying),
            Codec.BOOL.optionalFieldOf("book_given", false).forGetter(state -> state.bookGiven)
    ).apply(instance, TutorialState::new));

    public int done;
    public int flags;
    public boolean replaying;
    public boolean bookGiven;
    /** Previous-tick counts of the tracked products while replaying; not persisted. */
    public transient int[] prevCounts;

    public TutorialState() {
    }

    public TutorialState(int done, int flags) {
        this(done, flags, false, false);
    }

    public TutorialState(int done, int flags, boolean replaying) {
        this(done, flags, replaying, false);
    }

    public TutorialState(int done, int flags, boolean replaying, boolean bookGiven) {
        this.done = done;
        this.flags = flags;
        this.replaying = replaying;
        this.bookGiven = bookGiven;
    }
}
