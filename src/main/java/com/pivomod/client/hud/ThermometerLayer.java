package com.pivomod.client.hud;

import com.pivomod.client.screen.MachineScreen;
import com.pivomod.temp.TemperatureSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.init.ModConfig;
import sereneseasons.init.ModTags;

import java.util.Locale;

/**
 * Always-visible thermometer in the top-left corner of the HUD: icon + current ambient
 * temperature in Celsius, coloured by range. Recomputed every 10 ticks or when the player
 * walks away. Temperature is a pure function of the world (TemperatureSystem), so no
 * server packets are needed.
 */
public class ThermometerLayer implements LayeredDraw.Layer {
    private float cachedTemp = 15.0F;
    private long lastCalc = Long.MIN_VALUE;
    private BlockPos lastPos;
    private ResourceKey<Level> lastDimension;
    private Component season = Component.empty();

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        ClientLevel level = minecraft.level;
        if (player == null || level == null || minecraft.options.hideGui) {
            return;
        }
        long gameTime = level.getGameTime();
        BlockPos pos = player.blockPosition();
        if (level.dimension() != lastDimension || gameTime < lastCalc || gameTime - lastCalc >= 10 || !pos.equals(lastPos)) {
            lastDimension = level.dimension();
            var biome = level.getBiome(pos);
            if (ModConfig.seasons.isDimensionWhitelisted(level.dimension()) && !biome.is(ModTags.Biomes.BLACKLISTED_BIOMES)) {
                var state = SeasonHelper.getSeasonState(level);
                String name = SeasonHelper.usesTropicalSeasons(biome)
                        ? state.getTropicalSeason().name().toLowerCase(Locale.ROOT)
                        : state.getSubSeason().getSerializedName();
                season = Component.translatable("desc.sereneseasons." + name);
            } else {
                season = Component.empty();
            }
            cachedTemp = TemperatureSystem.ambient(level, pos);
            lastCalc = gameTime;
            lastPos = pos;
        }

        int x = 6;
        int y = 6;
        String text = Math.round(cachedTemp) + "\u00B0C";
        int seasonStart = Math.max(55, 24 + minecraft.font.width(text));
        int width = season.getString().isEmpty() ? seasonStart : seasonStart + 5 + minecraft.font.width(season);
        int height = 22;
        int color = MachineScreen.hudColor(cachedTemp) | 0xFF000000;

        // Translucent pill with a subtle border
        graphics.fill(x, y, x + width, y + height, 0xA0100E0C);
        graphics.fill(x, y, x + width, y + 1, 0x40FFFFFF);
        graphics.fill(x, y + height - 1, x + width, y + height, 0x40000000);

        // Mini thermometer: tube, mercury and bulb
        graphics.fill(x + 9, y + 3, x + 12, y + 15, 0xFFE5E5E5);
        float fraction = Mth.clamp((cachedTemp + 10.0F) / 120.0F, 0.0F, 1.0F);
        int fillTop = y + 3 + Math.round((1.0F - fraction) * 10.0F);
        graphics.fill(x + 9, fillTop, x + 12, y + 15, color);
        graphics.fill(x + 7, y + 14, x + 14, y + 20, color);
        graphics.fill(x + 8, y + 13, x + 13, y + 21, color);

        graphics.drawString(minecraft.font, text, x + 19, y + 7, color, false);
        graphics.drawString(minecraft.font, season, x + seasonStart, y + 7, 0xFFEADAB9, false);
    }
}
