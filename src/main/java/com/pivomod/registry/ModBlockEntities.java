package com.pivomod.registry;

import com.pivomod.Pivomod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.pivomod.machine.bottling.BottlingTableBlockEntity;
import com.pivomod.machine.fermenter.FermenterBlockEntity;
import com.pivomod.machine.kettle.KettleBlockEntity;
import com.pivomod.machine.malthouse.MalthouseBlockEntity;
import com.pivomod.machine.mash.MashTunBlockEntity;
import com.pivomod.machine.mill.MillBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    /** Triggers class initialization and registers the static entries below. */
    public static void register() {}

    public static final BlockEntityType<MalthouseBlockEntity> MALTHOUSE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Pivomod.id("malthouse"), BlockEntityType.Builder.of(MalthouseBlockEntity::new, ModBlocks.MALTHOUSE).build(null));

    public static final BlockEntityType<MillBlockEntity> MILL =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Pivomod.id("mill"), BlockEntityType.Builder.of(MillBlockEntity::new, ModBlocks.MILL).build(null));

    public static final BlockEntityType<MashTunBlockEntity> MASH_TUN =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Pivomod.id("mash_tun"), BlockEntityType.Builder.of(MashTunBlockEntity::new, ModBlocks.MASH_TUN).build(null));

    public static final BlockEntityType<KettleBlockEntity> KETTLE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Pivomod.id("kettle"), BlockEntityType.Builder.of(KettleBlockEntity::new, ModBlocks.KETTLE).build(null));

    public static final BlockEntityType<FermenterBlockEntity> FERMENTER =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Pivomod.id("fermenter"), BlockEntityType.Builder.of(FermenterBlockEntity::new, ModBlocks.FERMENTER).build(null));

    public static final BlockEntityType<BottlingTableBlockEntity> BOTTLING_TABLE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Pivomod.id("bottling_table"), BlockEntityType.Builder.of(BottlingTableBlockEntity::new, ModBlocks.BOTTLING_TABLE).build(null));

    private ModBlockEntities() {
    }
}
