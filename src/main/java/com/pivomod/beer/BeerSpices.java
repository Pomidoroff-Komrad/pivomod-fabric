package com.pivomod.beer;

import com.pivomod.Pivomod;
import com.pivomod.item.SpiceItem;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Brewing spices added to the kettle. A spice changes the colour, SRM and display name
 * of the finished beer; the base beer style is still chosen by malt, hops and fermentation.
 */
public final class BeerSpices {
    public static final ResourceLocation CORIANDER_ID = Pivomod.id("coriander");
    public static final ResourceLocation ORANGE_PEEL_ID = Pivomod.id("orange_peel");
    public static final ResourceLocation JUNIPER_BERRIES_ID = Pivomod.id("juniper_berries");

    private static final Map<ResourceLocation, Spice> REGISTRY = new LinkedHashMap<>();

    public static final Spice CORIANDER = register(new Spice(CORIANDER_ID, 0xE3D16B, -1));
    public static final Spice ORANGE_PEEL = register(new Spice(ORANGE_PEEL_ID, 0xE88A2B, 1));
    public static final Spice JUNIPER_BERRIES = register(new Spice(JUNIPER_BERRIES_ID, 0x9A4F38, 4));

    private BeerSpices() {
    }

    /**
     * One spice. {@code accentColor} is mixed into the beer colour; {@code srmDelta}
     * shifts the colour value shown in the beer tooltip.
     */
    public record Spice(ResourceLocation id, int accentColor, int srmDelta) {
        public Component displayName() {
            return Component.translatable("item." + id.getNamespace() + "." + id.getPath());
        }

        public Component shortName() {
            return Component.translatable("spice." + id.getNamespace() + "." + id.getPath());
        }

        public String flavorKey() {
            return "tooltip.pivomod.spice." + id.getPath();
        }
    }

    private static Spice register(Spice spice) {
        REGISTRY.put(spice.id(), spice);
        return spice;
    }

    @Nullable
    public static Spice get(@Nullable ResourceLocation id) {
        return id == null ? null : REGISTRY.get(id);
    }

    public static Map<ResourceLocation, Spice> all() {
        return Collections.unmodifiableMap(REGISTRY);
    }

    @Nullable
    public static Spice byStack(ItemStack stack) {
        if (stack.getItem() instanceof SpiceItem item) {
            return get(item.spiceId());
        }
        return null;
    }

    public static boolean isSpice(ItemStack stack) {
        return byStack(stack) != null;
    }

    /** One-based index for menu data sync; 0 means no spice. */
    public static int indexOf(@Nullable ResourceLocation id) {
        int index = 1;
        for (ResourceLocation spiceId : REGISTRY.keySet()) {
            if (spiceId.equals(id)) {
                return index;
            }
            index++;
        }
        return 0;
    }

    @Nullable
    public static Spice byIndex(int index) {
        if (index <= 0) {
            return null;
        }
        int current = 1;
        for (Spice spice : REGISTRY.values()) {
            if (current == index) {
                return spice;
            }
            current++;
        }
        return null;
    }

    /** Mixes the spice accent into the base RGB colour (75% spice, 25% base). */
    public static int tint(int baseColor, @Nullable ResourceLocation spiceId) {
        Spice spice = get(spiceId);
        if (spice == null) {
            return baseColor;
        }
        int baseR = (baseColor >> 16) & 0xFF;
        int baseG = (baseColor >> 8) & 0xFF;
        int baseB = baseColor & 0xFF;
        int accent = spice.accentColor();
        int accentR = (accent >> 16) & 0xFF;
        int accentG = (accent >> 8) & 0xFF;
        int accentB = accent & 0xFF;
        int r = Math.round(baseR * 0.25F + accentR * 0.75F);
        int g = Math.round(baseG * 0.25F + accentG * 0.75F);
        int b = Math.round(baseB * 0.25F + accentB * 0.75F);
        return (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    public static int srm(int baseSrm, @Nullable ResourceLocation spiceId) {
        Spice spice = get(spiceId);
        return spice == null ? baseSrm : Math.max(1, baseSrm + spice.srmDelta());
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
