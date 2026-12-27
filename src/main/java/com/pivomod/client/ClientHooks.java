package com.pivomod.client;

import com.pivomod.client.screen.BookScreen;
import net.minecraft.client.Minecraft;

/** Client-only actions called from common code behind level.isClientSide checks. */
public final class ClientHooks {
    private ClientHooks() {
    }

    public static void openBrewersBook() {
        Minecraft.getInstance().setScreen(new BookScreen());
    }
}
