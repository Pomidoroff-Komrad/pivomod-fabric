package com.pivomod.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/** Client key mappings of the mod. */
public final class ClientKeys {
    /** Hides or shows the quest tracker in the top-left corner. */
    public static final KeyMapping TOGGLE_TUTORIAL = new KeyMapping(
            "key.pivomod.tutorial", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.pivomod");

    private ClientKeys() {
    }

}
