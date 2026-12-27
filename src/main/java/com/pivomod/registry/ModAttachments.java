package com.pivomod.registry;

import com.pivomod.Pivomod;
import com.pivomod.drink.AlcoholState;
import com.pivomod.tutorial.TutorialState;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

public final class ModAttachments {
    /** Triggers class initialization and registers the static entries below. */
    public static void register() {}
    public static final AttachmentType<AlcoholState> ALCOHOL = AttachmentRegistry.create(
            Pivomod.id("alcohol"), b -> b.initializer(AlcoholState::new).persistent(AlcoholState.CODEC));
    public static final AttachmentType<TutorialState> TUTORIAL = AttachmentRegistry.create(
            Pivomod.id("tutorial"), b -> b.initializer(TutorialState::new).persistent(TutorialState.CODEC).copyOnDeath());
}
