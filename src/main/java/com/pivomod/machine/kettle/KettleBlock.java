package com.pivomod.machine.kettle;

import com.mojang.serialization.MapCodec;
import com.pivomod.machine.MachineBlock;
import com.pivomod.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class KettleBlock extends MachineBlock {
    public KettleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends KettleBlock> codec() {
        return simpleCodec(KettleBlock::new);
    }

    @Override
    protected MachineBlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new KettleBlockEntity(pos, state);
    }

    @Override
    public float heatOutput() {
        return 5.0F;
    }

    @Override
    protected int footprintWidth() {
        return 2;
    }

    @Override
    protected int footprintDepth() {
        return 2;
    }
}
