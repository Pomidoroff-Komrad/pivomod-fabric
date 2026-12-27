package com.pivomod.client;

import com.pivomod.tutorial.TutorialSteps;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Vanilla-style toast (same frame as advancement toasts) announcing a completed quest step,
 * a jump over several steps or the finished "First Brew" quest.
 */
public final class TutorialToast implements Toast {
    private static final ResourceLocation BACKGROUND = ResourceLocation.withDefaultNamespace("toast/advancement");
    private static final int TITLE_COLOR = 0xFFFFD66B;
    private static final int BODY_COLOR = 0xFFFFFFFF;
    private static final int TEXT_X = 30;
    private static final int TEXT_WIDTH = 124;

    private final ItemStack icon;
    private final Component title;
    private final Component body;

    private TutorialToast(ItemStack icon, Component title, Component body) {
        this.icon = icon;
        this.title = title;
        this.body = body;
    }

    /** One step done: "Step 4 of 17 complete" + the task title. */
    public static TutorialToast stepDone(TutorialSteps.Step step) {
        return new TutorialToast(
                TutorialIcons.forStep(step),
                Component.translatable("toast.pivomod.tutorial.step", step.number(), TutorialSteps.STEPS.size()),
                Component.translatable(step.titleKey()));
    }

    /** Several steps done at once: how many, and what the player is on now. */
    public static TutorialToast manyDone(int count, TutorialSteps.Step next) {
        Component body = next == null
                ? Component.translatable("toast.pivomod.tutorial.finished.desc")
                : Component.translatable("toast.pivomod.tutorial.next", Component.translatable(next.titleKey()));
        return new TutorialToast(TutorialIcons.book(), Component.translatable("toast.pivomod.tutorial.many", count), body);
    }

    /** The whole quest is complete. */
    public static TutorialToast finished() {
        return new TutorialToast(TutorialIcons.finished(),
                Component.translatable("toast.pivomod.tutorial.finished"),
                Component.translatable("toast.pivomod.tutorial.finished.desc"));
    }

    @Override
    public Visibility render(GuiGraphics graphics, ToastComponent toasts, long timeSinceLastVisible) {
        graphics.blitSprite(BACKGROUND, 0, 0, width(), height());
        Font font = toasts.getMinecraft().font;
        List<FormattedCharSequence> lines = font.split(body, TEXT_WIDTH);
        if (lines.size() <= 1) {
            graphics.drawString(font, title, TEXT_X, 7, TITLE_COLOR, false);
            graphics.drawString(font, lines.isEmpty() ? body.getVisualOrderText() : lines.get(0), TEXT_X, 18, BODY_COLOR, false);
        } else {
            // Toast bodies are kept short enough for at most two lines at TEXT_WIDTH.
            graphics.drawString(font, title, TEXT_X, 2, TITLE_COLOR, false);
            graphics.drawString(font, lines.get(0), TEXT_X, 12, BODY_COLOR, false);
            graphics.drawString(font, lines.get(1), TEXT_X, 22, BODY_COLOR, false);
        }
        graphics.renderFakeItem(icon, 8, 8);
        return (double) timeSinceLastVisible >= 5000.0 * toasts.getNotificationDisplayTimeMultiplier()
                ? Visibility.HIDE : Visibility.SHOW;
    }
}
