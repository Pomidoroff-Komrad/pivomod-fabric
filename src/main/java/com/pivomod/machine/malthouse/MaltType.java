package com.pivomod.machine.malthouse;

import com.pivomod.beer.BeerStyles;
import com.pivomod.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Kiln mode of the malthouse: drying temperature, duration and the malt it produces. */
public enum MaltType {
    PALE("pale", 55.0F, 85.0F, 72.0F, 2400, 0xD9A441),
    DARK("dark", 86.0F, 100.0F, 93.0F, 3000, 0x9A5A24),
    ROASTED("roasted", 101.0F, 120.0F, 110.0F, 3600, 0x3D2418);

    public final String key;
    public final float minTemp;
    public final float maxTemp;
    public final float targetTemp;
    public final int durationTicks;
    public final int swatchColor;

    MaltType(String key, float minTemp, float maxTemp, float targetTemp, int durationTicks, int swatchColor) {
        this.key = key;
        this.minTemp = minTemp;
        this.maxTemp = maxTemp;
        this.targetTemp = targetTemp;
        this.durationTicks = durationTicks;
        this.swatchColor = swatchColor;
    }

    public Component displayName() {
        return Component.translatable("gui.pivomod.malthouse.mode." + key);
    }

    public String durationText() {
        int seconds = durationTicks / 20;
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    public ItemStack maltStack(int count) {
        return new ItemStack(maltItem(), count);
    }

    public Item maltItem() {
        return switch (this) {
            case PALE -> ModItems.MALT;
            case DARK -> ModItems.DARK_MALT;
            case ROASTED -> ModItems.ROASTED_MALT;
        };
    }

    public Item crushedItem() {
        return switch (this) {
            case PALE -> ModItems.CRUSHED_MALT;
            case DARK -> ModItems.CRUSHED_DARK_MALT;
            case ROASTED -> ModItems.CRUSHED_ROASTED_MALT;
        };
    }

    public ResourceLocation grainId() {
        return switch (this) {
            case PALE -> BeerStyles.GRAIN_PALE_MALT;
            case DARK -> BeerStyles.GRAIN_DARK_MALT;
            case ROASTED -> BeerStyles.GRAIN_ROASTED_MALT;
        };
    }

    public MaltType next() {
        MaltType[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

    @Nullable
    public static MaltType byMalt(ItemStack stack) {
        if (stack.is(ModItems.MALT)) return PALE;
        if (stack.is(ModItems.DARK_MALT)) return DARK;
        if (stack.is(ModItems.ROASTED_MALT)) return ROASTED;
        return null;
    }

    @Nullable
    public static MaltType byCrushed(ItemStack stack) {
        if (stack.is(ModItems.CRUSHED_MALT)) return PALE;
        if (stack.is(ModItems.CRUSHED_DARK_MALT)) return DARK;
        if (stack.is(ModItems.CRUSHED_ROASTED_MALT)) return ROASTED;
        return null;
    }

    @Nullable
    public static MaltType byGrainId(@Nullable ResourceLocation id) {
        if (id == null) return null;
        if (id.equals(BeerStyles.GRAIN_PALE_MALT)) return PALE;
        if (id.equals(BeerStyles.GRAIN_DARK_MALT)) return DARK;
        if (id.equals(BeerStyles.GRAIN_ROASTED_MALT)) return ROASTED;
        return null;
    }

    public static MaltType byName(String name) {
        for (MaltType type : values()) {
            if (type.key.equals(name)) {
                return type;
            }
        }
        return PALE;
    }
}
