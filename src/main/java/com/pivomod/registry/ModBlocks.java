package com.pivomod.registry;

import com.pivomod.Pivomod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.pivomod.block.BarleyCropBlock;
import com.pivomod.block.HeatLampBlock;
import com.pivomod.block.HopCropBlock;
import com.pivomod.block.JuniperBushBlock;
import com.pivomod.block.OrangeSaplingBlock;
import com.pivomod.block.WildPlantBlock;
import com.pivomod.machine.bottling.BottlingTableBlock;
import com.pivomod.machine.fermenter.FermenterBlock;
import com.pivomod.machine.kettle.KettleBlock;
import com.pivomod.machine.malthouse.MalthouseBlock;
import com.pivomod.machine.mash.MashTunBlock;
import com.pivomod.machine.mill.MillBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
    /** Triggers class initialization and registers the static entries below. */
    public static void register() {}

    // Machines (multiblock footprints: malthouse/mash tun/kettle/fermenter 2x2, mill/bottling table 2x1).
    // The models have legs, gaps and protruding parts, so the blocks never occlude their neighbours:
    // the floor under a tank or the wall behind a chimney stays visible.
    public static final MalthouseBlock MALTHOUSE = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("malthouse"),
            new MalthouseBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F, 3.5F).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.BLOCK)));

    public static final MillBlock MILL = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("mill"),
            new MillBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(3.5F, 6.0F).sound(SoundType.STONE).noOcclusion().pushReaction(PushReaction.BLOCK)));

    public static final MashTunBlock MASH_TUN = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("mash_tun"),
            new MashTunBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(3.0F, 6.0F).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.BLOCK)));

    public static final KettleBlock KETTLE = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("kettle"),
            new KettleBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(3.5F, 6.0F).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.BLOCK)));

    public static final FermenterBlock FERMENTER = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("fermenter"),
            new FermenterBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(3.0F, 6.0F).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.BLOCK)));

    public static final BottlingTableBlock BOTTLING_TABLE = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("bottling_table"),
            new BottlingTableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.5F).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.BLOCK)));

    // Crops (no block items: planted with seeds/rhizome)
    public static final HopCropBlock HOP_CROP = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("hop_crop"),
            new HopCropBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)));

    public static final BarleyCropBlock BARLEY_CROP = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("barley_crop"),
            new BarleyCropBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)));

    // Heat lamp: full light, local warmth and a growth speed / quality bonus for crops nearby;
    // a magenta LED grow-light bar that mounts on a floor, ceiling or wall like a fixture.
    public static final HeatLampBlock HEAT_LAMP = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("heat_lamp"),
            new HeatLampBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(1.5F, 3.0F).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(state -> HeatLampBlock.LIGHT_LEVEL)));

    // Wild plants (no block items: drop rhizome/seeds)
    public static final WildPlantBlock WILD_HOPS = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("wild_hops"),
            new WildPlantBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY)));

    public static final WildPlantBlock WILD_BARLEY = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("wild_barley"),
            new WildPlantBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY)));

    // Juniper bush: right-click to pick berries, regrows and reacts to bone meal
    public static final JuniperBushBlock JUNIPER_BUSH = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("juniper_bush"),
            new JuniperBushBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY)));

    // Orange tree: naturally generated in temperate biomes, grows from saplings
    public static final RotatedPillarBlock ORANGE_LOG = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("orange_log"),
            new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)));

    public static final LeavesBlock ORANGE_LEAVES = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("orange_leaves"),
            new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)));

    public static final OrangeSaplingBlock ORANGE_SAPLING = Registry.register(BuiltInRegistries.BLOCK, Pivomod.id("orange_sapling"),
            new OrangeSaplingBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)));

    private ModBlocks() {
    }
}
