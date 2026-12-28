package com.pivomod.machine.malthouse;

import com.pivomod.machine.MachineBlock;
import com.pivomod.machine.MachineBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class MalthouseBlock extends MachineBlock {
    public MalthouseBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends MalthouseBlock> codec() {
        return simpleCodec(MalthouseBlock::new);
    }

    @Override
    protected MachineBlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new MalthouseBlockEntity(pos, state);
    }

    @Override
    public float heatOutput() {
        return 3.0F;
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
