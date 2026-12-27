package com.pivomod.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.pivomod.client.hud.TutorialHudLayer;
import com.pivomod.tutorial.TutorialSteps;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Client-side tutorial helpers: the tracker toggle key (see {@link ClientKeys}), the periodic
 * scan for the block the active step points at ({@link TutorialTargets}) and its glowing
 * outline in the world, and the cursor release (hold Left Alt) that lets the player click the
 * collapse button on the tracker panel.
 */
public final class ClientTutorialEvents {
    private static boolean cursorMode;
    private static boolean suppressAlt;

    private ClientTutorialEvents() {
    }

    public static void onClientTick() {
        Minecraft minecraft = Minecraft.getInstance();
        while (ClientKeys.TOGGLE_TUTORIAL.consumeClick()) {
            boolean hidden = ClientTutorial.toggleHidden();
            if (minecraft.player != null) {
                minecraft.player.displayClientMessage(Component.translatable(
                        hidden ? "message.pivomod.tutorial.hidden" : "message.pivomod.tutorial.shown"), true);
            }
        }
        updateCursorMode(minecraft);
        TutorialTargets.tick(minecraft);
    }

    /** While Left/Right Alt is held in normal gameplay the cursor is released for the HUD button. */
    private static void updateCursorMode(Minecraft minecraft) {
        long window = minecraft.getWindow().getWindow();
        boolean altHeld = minecraft.screen == null && minecraft.player != null && !minecraft.options.hideGui
                && !ClientTutorial.hidden() && ClientTutorial.mask() != TutorialSteps.ALL
                && (InputConstants.isKeyDown(window, InputConstants.KEY_LALT)
                    || InputConstants.isKeyDown(window, InputConstants.KEY_RALT));
        if (!altHeld) {
            suppressAlt = false;
        }
        boolean wantCursor = altHeld && !suppressAlt;
        if (wantCursor && !cursorMode) {
            cursorMode = true;
            if (minecraft.mouseHandler.isMouseGrabbed()) {
                minecraft.mouseHandler.releaseMouse();
            }
        } else if (!wantCursor && cursorMode) {
            cursorMode = false;
            if (minecraft.screen == null && minecraft.player != null && !minecraft.mouseHandler.isMouseGrabbed()) {
                minecraft.mouseHandler.grabMouse();
            }
        }
    }

    public static boolean onMouseButton(int action, int button) {
        if (!cursorMode) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null || minecraft.player == null) {
            return false;
        }
        // While the cursor is released for the HUD button, mouse clicks must not attack or use items.

        if (action == GLFW.GLFW_PRESS && button == GLFW.GLFW_MOUSE_BUTTON_LEFT
                && TutorialHudLayer.isOverCollapseButton(minecraft)) {
            boolean collapsed = ClientTutorial.toggleCollapsed();
            minecraft.player.displayClientMessage(Component.translatable(
                    collapsed ? "message.pivomod.tutorial.collapsed" : "message.pivomod.tutorial.expanded"), true);
            cursorMode = false;
            suppressAlt = true;
            if (!minecraft.mouseHandler.isMouseGrabbed()) {
                minecraft.mouseHandler.grabMouse();
            }
        }
        return true;
    }
}
