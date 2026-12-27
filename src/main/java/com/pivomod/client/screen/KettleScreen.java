package com.pivomod.client.screen;

import com.pivomod.beer.BeerSpices;
import com.pivomod.beer.BeerStyles;
import com.pivomod.client.widget.ThermometerWidget;
import com.pivomod.component.WortData;
import com.pivomod.machine.kettle.KettleBlockEntity;
import com.pivomod.machine.kettle.KettleMenu;
import com.pivomod.machine.malthouse.MaltType;
import com.pivomod.registry.ModComponents;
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

        drawArrow(graphics, 115, 21, progress);
        boolean burning = stage == KettleBlockEntity.STAGE_HEATING || stage == KettleBlockEntity.STAGE_BOILING;
        drawFlame(graphics, 58, 22, burning ? menu.getData(KettleBlockEntity.DATA_BURN) : 0,
                burning ? menu.getData(KettleBlockEntity.DATA_BURN_TOTAL) : 0);

        boolean cooling = stage == KettleBlockEntity.STAGE_COOLING;
        ThermometerWidget.render(graphics, font, leftPos + 190, topPos + 6, temp,
                cooling ? 0.0F : KettleBlockEntity.BOIL_KEEP_TEMP,
                cooling ? KettleBlockEntity.PITCH_TEMP : KettleBlockEntity.MAX_TEMP);

        renderPreview(graphics, stage);

        int color = 0x3F3528;
        if (stage == KettleBlockEntity.STAGE_HEATING && temp >= KettleBlockEntity.BOIL_START_TEMP) {
            color = 0xB03030;
        }
        drawStatus(graphics, Component.translatable("gui.pivomod.kettle.stage." + stage), progress, color);
    }

    /** Shows the predicted beer style, colour and additions under the slots. */
    private void renderPreview(GuiGraphics graphics, int stage) {
        int hops;
        ResourceLocation spiceId;
        MaltType grain = null;
        if (stage == KettleBlockEntity.STAGE_IDLE) {
            ItemStack wortStack = menu.getSlot(KettleBlockEntity.SLOT_WORT_IN).getItem();
            if (!wortStack.is(ModItems.WORT_BUCKET)) {
                return;
            }
            WortData wort = wortStack.get(ModComponents.WORT_DATA);
            if (wort != null) {
                for (ResourceLocation id : wort.grains().keySet()) {
                    grain = MaltType.byGrainId(id);
                    if (grain != null) break;
                }
            }
            ItemStack hopsStack = menu.getSlot(KettleBlockEntity.SLOT_HOPS).getItem();
            hops = hopsStack.is(ModItems.HOPS) ? Math.min(KettleBlockEntity.MAX_HOPS, hopsStack.getCount()) : 0;
            BeerSpices.Spice spice = BeerSpices.byStack(menu.getSlot(KettleBlockEntity.SLOT_SPICES).getItem());
            spiceId = spice == null ? null : spice.id();
        } else {
            hops = menu.getData(KettleBlockEntity.DATA_HOPS);
            boolean stillFilling = stage == KettleBlockEntity.STAGE_HEATING || stage == KettleBlockEntity.STAGE_BOILING;
            if (stillFilling) {
                ItemStack pendingHops = menu.getSlot(KettleBlockEntity.SLOT_HOPS).getItem();
                if (pendingHops.is(ModItems.HOPS)) {
                    hops = Math.min(KettleBlockEntity.MAX_HOPS, hops + pendingHops.getCount());
                }
            }
            grain = KettleBlockEntity.grainFromIndex(menu.getData(KettleBlockEntity.DATA_GRAIN));
            BeerSpices.Spice spice = BeerSpices.byIndex(menu.getData(KettleBlockEntity.DATA_SPICE));
            if (spice == null && stillFilling) {
                spice = BeerSpices.byStack(menu.getSlot(KettleBlockEntity.SLOT_SPICES).getItem());
            }
            spiceId = spice == null ? null : spice.id();
        }

        ResourceLocation styleId;
        if (grain == MaltType.ROASTED && hops >= 2) {
            styleId = BeerStyles.STOUT_ID;
        } else if (grain == MaltType.PALE && hops >= 3) {
            styleId = BeerStyles.IPA_ID;
        } else if (grain == MaltType.PALE && hops >= 2) {
            styleId = BeerStyles.PALE_ALE_ID;
        } else {
            styleId = BeerStyles.HOMEBREW_ID;
        }
        int beerColor = BeerStyles.color(styleId, spiceId);
        Component styleName = BeerStyles.displayName(styleId, spiceId);
        if (font.width(styleName) > PANEL_W - 14) {
            styleName = BeerStyles.displayName(styleId, null);
        }
        int styleW = font.width(styleName);
        int styleX = leftPos + Math.max(0, (PANEL_W - (styleW + 11)) / 2);
        int afterSwatch = drawSwatch(graphics, styleX, topPos + 107, beerColor);
        graphics.drawString(font, styleName, afterSwatch, topPos + 107, 0x3A2A1A, false);

        BeerSpices.Spice spice = BeerSpices.get(spiceId);
        Component spiceName = spice == null ? Component.translatable("gui.pivomod.kettle.no_spice") : spice.shortName();
        Component additions = Component.translatable("gui.pivomod.kettle.additions",
                hops, KettleBlockEntity.MAX_HOPS, spiceName);
        graphics.drawString(font, additions, leftPos + (PANEL_W - font.width(additions)) / 2,
                topPos + 117, 0x4A3A2A, false);
    }
}
