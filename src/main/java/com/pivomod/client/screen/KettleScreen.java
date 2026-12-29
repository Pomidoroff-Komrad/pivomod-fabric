package com.pivomod.client.screen;

import com.pivomod.beer.BeerSpices;
import com.pivomod.beer.BeerStyles;
import com.pivomod.client.MachineFx;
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
    private record PreviewData(boolean visible, int color, Component styleName, int hops,
                               @Nullable ResourceLocation spiceId) {
    }

    public KettleScreen(KettleMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "kettle");
    }

    @Override
    protected void renderMachine(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int stage = menu.getData(KettleBlockEntity.DATA_STAGE);
        int progress = menu.getData(KettleBlockEntity.DATA_PROGRESS);
        float temp = menu.getData(KettleBlockEntity.DATA_TEMP) / 10.0F;
        PreviewData preview = previewData(stage);

        drawKettleScene(graphics, stage, progress, preview.visible ? preview.color() : 0xCF8A35);

        drawArrow(graphics, 115, 21, progress);
        boolean burning = stage == KettleBlockEntity.STAGE_HEATING || stage == KettleBlockEntity.STAGE_BOILING;
        drawFlame(graphics, 58, 22, burning ? menu.getData(KettleBlockEntity.DATA_BURN) : 0,
                burning ? menu.getData(KettleBlockEntity.DATA_BURN_TOTAL) : 0);

        boolean cooling = stage == KettleBlockEntity.STAGE_COOLING;
        ThermometerWidget.render(graphics, font, leftPos + 190, topPos + 6, temp,
                cooling ? 0.0F : KettleBlockEntity.BOIL_KEEP_TEMP,
                cooling ? KettleBlockEntity.PITCH_TEMP : KettleBlockEntity.MAX_TEMP);

        renderPreview(graphics, preview);

        int color = 0x3F3528;
        if (stage == KettleBlockEntity.STAGE_HEATING && temp >= KettleBlockEntity.BOIL_START_TEMP) {
            color = 0xB03030;
        }
        drawStatus(graphics, Component.translatable("gui.pivomod.kettle.stage." + stage), progress, color);
    }

    /** Animated copper kettle in the free middle band, with stage-specific bubbles, steam or cooling mist. */
    private void drawKettleScene(GuiGraphics graphics, int stage, int permille, int liquidRgb) {
        int ox = leftPos;
        int oy = topPos;
        double t = MachineFx.time();
        int cx = ox + 102;
        int liquid = liquidRgb & 0xFFFFFF;
        int liquidLight = MachineFx.mix(liquid, 0xFFFFE9B0, 0.55F);
        int liquidDark = MachineFx.mix(liquid, 0xFF4A2A12, 0.35F);

        boolean heating = stage == KettleBlockEntity.STAGE_HEATING;
        boolean boiling = stage == KettleBlockEntity.STAGE_BOILING;
        boolean cooling = stage == KettleBlockEntity.STAGE_COOLING;
        boolean active = heating || boiling;

        // background atmosphere: warm steam while boiling, cool blue mist while cooling
        if (active) {
            int alpha = boiling ? 105 : 62;
            MachineFx.steam(graphics, ox + 60, oy + 54, 84, t, boiling ? 9 : 5, 3,
                    0xFFF4E9D4, boiling ? 34 : 20, 5, alpha, boiling ? 0.72 : 0.4);
        } else if (cooling) {
            MachineFx.steam(graphics, ox + 58, oy + 54, 88, t * 0.8, 8, 5,
                    0xFFCDEBFF, 26, 5, 105, 0.45);
        }

        // soft shadow, two little feet and side handles behind the body
        MachineFx.ellipse(graphics, cx, oy + 72, 62, 2, 0x2E4A2E18);
        graphics.fill(ox + 58, oy + 69, ox + 68, oy + 73, 0xFF5A3418);
        graphics.fill(ox + 136, oy + 69, ox + 146, oy + 73, 0xFF5A3418);
        MachineFx.ellipseOutline(graphics, ox + 43, oy + 64, 8, 6, 2, 0xFF5B3C21);
        MachineFx.ellipseOutline(graphics, ox + 161, oy + 64, 8, 6, 2, 0xFF5B3C21);
        MachineFx.ellipseOutline(graphics, ox + 43, oy + 64, 6, 4, 1, 0xFFB98449);
        MachineFx.ellipseOutline(graphics, ox + 161, oy + 64, 6, 4, 1, 0xFFB98449);

        // copper body
        graphics.fill(ox + 44, oy + 58, ox + 160, oy + 69, 0xFF5A3418);
        MachineFx.ellipse(graphics, cx, oy + 68, 58, 4, 0xFF5A3418);
        graphics.fill(ox + 47, oy + 59, ox + 157, oy + 68, 0xFFB57639);
        MachineFx.ellipse(graphics, cx, oy + 67, 55, 3, 0xFFB57639);
        graphics.fill(ox + 50, oy + 60, ox + 154, oy + 63, 0xFFD19A55);
        graphics.fill(ox + 52, oy + 66, ox + 152, oy + 67, 0xFF8E5A2C);
        // rivets and copper shine
        for (int x = 52; x <= 150; x += 14) {
            graphics.fill(ox + x, oy + 64, ox + x + 1, oy + 65, 0xFF7A4A24);
        }
        int glint = (int) Math.round(Math.sin(t * 1.4) * 10.0);
        graphics.fill(ox + 96 + glint, oy + 61, ox + 106 + glint, oy + 62, 0x55FFF1CF);

        // open rim and boiling surface
        MachineFx.ellipse(graphics, cx, oy + 58, 61, 6, 0xFF5A3418);
        MachineFx.ellipse(graphics, cx, oy + 58, 58, 5, 0xFFD19A55);
        MachineFx.ellipse(graphics, cx, oy + 58, 54, 4, 0xFF3A2212);
        int bob = (int) Math.round(Math.sin(t * (boiling ? 4.2 : 1.8)) * 0.8);
        MachineFx.ellipse(graphics, cx, oy + 59 + bob, 50, 2, 0xFF000000 | liquid);
        MachineFx.ellipse(graphics, cx, oy + 59 + bob, 47, 2, MachineFx.argb(190, liquidLight));
        for (int x = 58; x <= 146; x += 4) {
            double wave = Math.sin(x * 0.25 + t * (boiling ? 5.0 : 2.0)) * 1.1;
            int y = oy + 58 + bob + (int) Math.round(wave);
            graphics.fill(ox + x, y, ox + x + 3, y + 1, MachineFx.argb(boiling ? 190 : 130, liquidDark));
        }

        // rolling bubbles and hop/spice bits in the boil
        if (boiling) {
            MachineFx.risingBubbles(graphics, ox + 54, oy + 50, 96, 13, t, 13, 2, 0xFFF7D88A, 1.15, 2, 235);
            for (int i = 0; i < 6; i++) {
                double a = t * 1.6 + i * 1.05;
                int px = cx + (int) Math.round(Math.cos(a) * (16 + i * 5));
                int py = oy + 58 + bob + (int) Math.round(Math.sin(a * 1.3) * 2.0);
                int color = i % 3 == 0 ? 0xFF8BBE58 : i % 3 == 1 ? 0xFFD7B06B : 0xFFB98243;
                graphics.fill(px, py, px + 2, py + 2, MachineFx.argb(220, color));
            }
        } else if (heating) {
            MachineFx.risingBubbles(graphics, ox + 62, oy + 53, 80, 9, t, 6, 4, 0xFFFFE2A0, 0.55, 1, 180);
        } else if (cooling) {
            // cooling coil resting across the open top + cold sparkles
            for (int i = 0; i < 3; i++) {
                int y = oy + 56 + i * 3;
                MachineFx.thickLine(graphics, ox + 68, y, ox + 136, y, 0xFF6C8794);
                MachineFx.line(graphics, ox + 68, y - 1, ox + 136, y - 1, 0xFFD3ECF7);
                if (i < 2) {
                    MachineFx.line(graphics, ox + 136, y, ox + 136, y + 3, 0xFF6C8794);
                }
            }
            MachineFx.sparkles(graphics, ox + 40, oy + 44, 130, 30, t, 12, 6, 0xFFDDF3FF, 220);
            graphics.fill(ox + 42, oy + 57, ox + 48, oy + 59, 0xFFE3F4FF);
            graphics.fill(ox + 156, oy + 57, ox + 162, oy + 59, 0xFFE3F4FF);
        } else if (stage == KettleBlockEntity.STAGE_IDLE) {
            MachineFx.risingBubbles(graphics, ox + 68, oy + 55, 68, 6, t, 2, 4, 0xFFF7D88A, 0.18, 1, 120);
        }

        // shimmer of heat around the bottom of a fired kettle
        if (active) {
            int glow = 26 + (int) Math.round(22 * (boiling ? 1.0 : 0.6) * (0.5 + 0.5 * Math.sin(t * 7.0)));
            MachineFx.ellipse(graphics, cx, oy + 71, 52, 4, MachineFx.argb(glow, 0xFF7A22));
        }

        // small steam valve / pressure wheel on the right (left of the thermometer)
        int vx = ox + 177;
        int vy = oy + 63;
        double va = t * (active ? 1.3 : 0.25);
        MachineFx.ellipseOutline(graphics, vx, vy, 6, 6, 1, 0xFF5B3C21);
        MachineFx.ellipse(graphics, vx, vy, 2, 2, 0xFFC28B4E);
        for (int i = 0; i < 3; i++) {
            double a = va + i * Math.PI / 3.0;
            MachineFx.line(graphics, vx, vy,
                    vx + (int) Math.round(Math.cos(a) * 5.0),
                    vy + (int) Math.round(Math.sin(a) * 5.0), 0xFF8A6038);
        }

        // decorative hop bine in the left lower pocket
        double sway = Math.sin(t * 1.5) * 1.4;
        MachineFx.line(graphics, ox + 56, oy + 93, ox + 74 + (int) Math.round(sway), oy + 76, 0xFF3E6B33);
        MachineFx.line(graphics, ox + 57, oy + 93, ox + 75 + (int) Math.round(sway), oy + 77, 0xFF6C9C52);
        drawHopLeaf(graphics, ox + 61, oy + 86, 0xFF4F8C42);
        drawHopLeaf(graphics, ox + 68 + (int) Math.round(sway), oy + 80, 0xFF5C9C4A);
        drawHopCone(graphics, ox + 54, oy + 83, 0xFF7FB34E, 0xFF4F7F31);
        drawHopCone(graphics, ox + 74 + (int) Math.round(sway), oy + 86, 0xFF8BBE58, 0xFF527F32);

        // spice still life in the right lower pocket: orange slice, juniper berries and coriander seeds
        int bob2 = (int) Math.round(Math.sin(t * 1.8) * 0.8);
        int sx = ox + 116;
        int sy = oy + 84 + bob2;
        MachineFx.ellipse(graphics, sx, sy, 7, 7, 0xFFB85C14);
        MachineFx.ellipse(graphics, sx, sy, 6, 6, 0xFFF09A28);
        MachineFx.ellipse(graphics, sx, sy, 4, 4, 0xFFFFC75A);
        MachineFx.ellipse(graphics, sx, sy, 1, 1, 0xFFFFF2C8);
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3.0 + 0.25;
            MachineFx.line(graphics, sx, sy, sx + (int) Math.round(Math.cos(a) * 4.5),
                    sy + (int) Math.round(Math.sin(a) * 4.5), 0xFFD97A1E);
        }
        // juniper twig with blue berries
        MachineFx.line(graphics, ox + 127, oy + 90, ox + 139, oy + 78, 0xFF3D5F35);
        MachineFx.line(graphics, ox + 129, oy + 86, ox + 136, oy + 88, 0xFF4E7540);
        drawBerry(graphics, ox + 133, oy + 83 + bob2, 0xFF2E3D6E, 0xFF5F76B4);
        drawBerry(graphics, ox + 137, oy + 86 - bob2, 0xFF2E3D6E, 0xFF5269A6);
        drawBerry(graphics, ox + 130, oy + 88, 0xFF2E3D6E, 0xFF637AB8);
        // coriander seeds
        for (int i = 0; i < 4; i++) {
            int px = ox + 140 + (i % 2) * 3;
            int py = oy + 83 + (i / 2) * 3 + (i % 3) - bob2;
            graphics.fill(px, py, px + 2, py + 2, 0xFFC9A96B);
            graphics.fill(px, py, px + 1, py + 1, 0xFFF0DCA8);
        }
        MachineFx.sparkles(graphics, ox + 108, oy + 76, 34, 16, t, 4, 3, 0xFFFFF1CC, 130);
    }

    private static void drawHopLeaf(GuiGraphics graphics, int cx, int cy, int color) {
        MachineFx.ellipse(graphics, cx, cy, 4, 2, color);
        MachineFx.ellipse(graphics, cx + 2, cy + 2, 3, 2, MachineFx.mix(color, 0xFF1F3F1D, 0.25F));
        graphics.fill(cx - 2, cy - 1, cx, cy, 0x44FFFFFF);
    }

    private static void drawHopCone(GuiGraphics graphics, int cx, int cy, int light, int dark) {
        MachineFx.ellipse(graphics, cx, cy + 2, 3, 4, dark);
        MachineFx.ellipse(graphics, cx, cy + 2, 2, 3, light);
        graphics.fill(cx - 1, cy - 1, cx + 1, cy, 0xFFD8E6A8);
        for (int dy = 0; dy <= 4; dy += 2) {
            graphics.fill(cx - 2, cy + dy, cx + 3, cy + dy + 1, MachineFx.argb(110, dark));
        }
    }

    private static void drawBerry(GuiGraphics graphics, int cx, int cy, int dark, int light) {
        MachineFx.ellipse(graphics, cx, cy, 3, 3, dark);
        MachineFx.ellipse(graphics, cx, cy, 2, 2, light);
        graphics.fill(cx - 1, cy - 1, cx, cy, 0xAAC9D7F0);
        graphics.fill(cx, cy - 3, cx + 1, cy - 2, 0xFF39552F);
    }

    private PreviewData previewData(int stage) {
        int hops;
        ResourceLocation spiceId;
        MaltType grain = null;
        if (stage == KettleBlockEntity.STAGE_IDLE) {
            ItemStack wortStack = menu.getSlot(KettleBlockEntity.SLOT_WORT_IN).getItem();
            if (!wortStack.is(ModItems.WORT_BUCKET)) {
                return new PreviewData(false, 0xCF8A35, Component.empty(), 0, null);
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
        return new PreviewData(true, beerColor, styleName, hops, spiceId);
    }

    /** Shows the predicted beer style, colour and additions under the slots. */
    private void renderPreview(GuiGraphics graphics, PreviewData preview) {
        if (!preview.visible()) {
            return;
        }
        int styleW = font.width(preview.styleName());
        int styleX = leftPos + Math.max(0, (PANEL_W - (styleW + 11)) / 2);
        int afterSwatch = drawSwatch(graphics, styleX, topPos + 107, preview.color());
        graphics.drawString(font, preview.styleName(), afterSwatch, topPos + 107, 0x3A2A1A, false);

        BeerSpices.Spice spice = BeerSpices.get(preview.spiceId());
        Component spiceName = spice == null ? Component.translatable("gui.pivomod.kettle.no_spice") : spice.shortName();
        Component additions = Component.translatable("gui.pivomod.kettle.additions",
                preview.hops(), KettleBlockEntity.MAX_HOPS, spiceName);
        graphics.drawString(font, additions, leftPos + (PANEL_W - font.width(additions)) / 2,
                topPos + 117, 0x4A3A2A, false);
    }
}
