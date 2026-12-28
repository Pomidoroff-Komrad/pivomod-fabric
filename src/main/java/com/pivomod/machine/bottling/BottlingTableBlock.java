package com.pivomod.machine.bottling;

import com.mojang.serialization.MapCodec;
import com.pivomod.machine.MachineBlock;
import com.pivomod.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class BottlingTableBlock extends MachineBlock {
    public BottlingTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BottlingTableBlock> codec() {
        return simpleCodec(BottlingTableBlock::new);
    }

    @Override
    protected MachineBlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new BottlingTableBlockEntity(pos, state);
    }

    @Override
    protected int footprintWidth() {
        return 2;
    }

    @Override
    protected int footprintDepth() {
        return 1;
    }
}
