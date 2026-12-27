package com.pivomod.client.screen;

import com.pivomod.beer.BeerSpices;
import com.pivomod.beer.BeerStyles;
import com.pivomod.client.widget.ThermometerWidget;
import com.pivomod.machine.kettle.KettleBlockEntity;
import com.pivomod.machine.kettle.KettleMenu;
import com.pivomod.registry.ModItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class KettleScreen extends MachineScreen<KettleMenu> {
    public KettleScreen(KettleMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "kettle");
    }

    @Override
    protected void renderMachine(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int stage = menu.getData(KettleBlockEntity.DATA_STAGE);
        int progress = menu.getData(KettleBlockEntity.DATA_PROGRESS);
        float temp = menu.getData(KettleBlockEntity.DATA_TEMP) / 10.0F;

        drawArrow(graphics, 115, 22, progress);
        boolean burning = stage == KettleBlockEntity.STAGE_HEATING || stage == KettleBlockEntity.STAGE_BOILING;
        drawFlame(graphics, 54, 24, burning ? menu.getData(KettleBlockEntity.DATA_BURN) : 0,
                burning ? menu.getData(KettleBlockEntity.DATA_BURN_TOTAL) : 0);

        boolean cooling = stage == KettleBlockEntity.STAGE_COOLING;
        ThermometerWidget.render(graphics, font, leftPos + 190, topPos + 6, temp,
                cooling ? 0.0F : KettleBlockEntity.BOIL_KEEP_TEMP,
                cooling ? KettleBlockEntity.PITCH_TEMP : KettleBlockEntity.MAX_TEMP);

        renderAdditionPreview(graphics, stage);

        int color = 0x3F3F3F;
        if (stage == KettleBlockEntity.STAGE_HEATING && temp >= KettleBlockEntity.BOIL_START_TEMP) {
            color = 0xB03030;
        }
        drawStatus(graphics, Component.translatable("gui.pivomod.kettle.stage." + stage), progress, color);
    }

    /**
     * Compact preview under the slots: how many hop cones the batch has (or the slot holds while
     * idle), which spice is used and the resulting beer colour swatch.
     */
    private void renderAdditionPreview(GuiGraphics graphics, int stage) {
        int hops;
        ResourceLocation spiceId;
        if (stage == KettleBlockEntity.STAGE_IDLE) {
            ItemStack hopsStack = menu.getSlot(KettleBlockEntity.SLOT_HOPS).getItem();
            hops = hopsStack.is(ModItems.HOPS) ? Math.min(KettleBlockEntity.MAX_HOPS, hopsStack.getCount()) : 0;
            BeerSpices.Spice spice = BeerSpices.byStack(menu.getSlot(KettleBlockEntity.SLOT_SPICES).getItem());
            spiceId = spice == null ? null : spice.id();
        } else {
            hops = menu.getData(KettleBlockEntity.DATA_HOPS);
            boolean stillFilling = stage == KettleBlockEntity.STAGE_HEATING || stage == KettleBlockEntity.STAGE_BOILING;
            if (stillFilling) {
                // Hops waiting in the slot will still be used by the current boil.
                ItemStack pendingHops = menu.getSlot(KettleBlockEntity.SLOT_HOPS).getItem();
                if (pendingHops.is(ModItems.HOPS)) {
                    hops = Math.min(KettleBlockEntity.MAX_HOPS, hops + pendingHops.getCount());
                }
            }
            BeerSpices.Spice spice = BeerSpices.byIndex(menu.getData(KettleBlockEntity.DATA_SPICE));
            if (spice == null && stillFilling) {
                spice = BeerSpices.byStack(menu.getSlot(KettleBlockEntity.SLOT_SPICES).getItem());
            }
            spiceId = spice == null ? null : spice.id();
        }
        ResourceLocation baseStyle = hops >= KettleBlockEntity.MAX_HOPS ? BeerStyles.PALE_ALE_ID : BeerStyles.HOMEBREW_ID;
        int beerColor = BeerStyles.color(baseStyle, spiceId);

        BeerSpices.Spice spice = BeerSpices.get(spiceId);
        Component spiceName = spice == null ? Component.translatable("gui.pivomod.kettle.no_spice") : spice.shortName();
        Component line = Component.translatable("gui.pivomod.kettle.additions", hops, KettleBlockEntity.MAX_HOPS, spiceName);
        int textWidth = font.width(line);
        int startX = leftPos + (PANEL_W - (textWidth + 11)) / 2;
        int y = topPos + 115;
        graphics.fill(startX, y, startX + 8, y + 8, 0xFF3F2A12);
        graphics.fill(startX + 1, y + 1, startX + 7, y + 7, 0xFF000000 | (beerColor & 0xFFFFFF));
        graphics.drawString(font, line, startX + 11, y, 0x3F3F3F, false);
    }
}
