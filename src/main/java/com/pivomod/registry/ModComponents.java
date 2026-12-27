package com.pivomod.registry;

import com.pivomod.Pivomod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.pivomod.component.BeerData;
import com.pivomod.component.BookNotes;
import com.pivomod.component.GreenBeerData;
import com.pivomod.component.HoppedWortData;
import com.pivomod.component.WortData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;

/** Data components of the mod. */
public final class ModComponents {
    /** Triggers class initialization and registers the static entries below. */
    public static void register() {}

    public static final DataComponentType<WortData> WORT_DATA =
            Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Pivomod.id("wort_data"), DataComponentType.<WortData>builder()
                    .persistent(WortData.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(WortData.CODEC)).build());

    public static final DataComponentType<HoppedWortData> HOPPED_WORT_DATA =
            Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Pivomod.id("hopped_wort_data"), DataComponentType.<HoppedWortData>builder()
                    .persistent(HoppedWortData.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(HoppedWortData.CODEC)).build());

    public static final DataComponentType<GreenBeerData> GREEN_BEER_DATA =
            Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Pivomod.id("green_beer_data"), DataComponentType.<GreenBeerData>builder()
                    .persistent(GreenBeerData.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(GreenBeerData.CODEC)).build());

    public static final DataComponentType<BeerData> BEER_DATA =
            Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Pivomod.id("beer_data"), DataComponentType.<BeerData>builder()
                    .persistent(BeerData.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(BeerData.CODEC)).build());

    /** Optional spice added in the kettle; kept separate so base style predicates keep matching. */
    public static final DataComponentType<net.minecraft.resources.ResourceLocation> BEER_SPICE =
            Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Pivomod.id("beer_spice"), DataComponentType.<net.minecraft.resources.ResourceLocation>builder()
                    .persistent(net.minecraft.resources.ResourceLocation.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(net.minecraft.resources.ResourceLocation.CODEC)).build());

    public static final DataComponentType<BookNotes> BOOK_NOTES =
            Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Pivomod.id("book_notes"), DataComponentType.<BookNotes>builder()
                    .persistent(BookNotes.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(BookNotes.CODEC)).build());

    private ModComponents() {
    }
}
