package com.pivomod.machine.mill;

import com.mojang.serialization.MapCodec;
import com.pivomod.machine.MachineBlock;
import com.pivomod.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class MillBlock extends MachineBlock {
    public MillBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends MillBlock> codec() {
        return simpleCodec(MillBlock::new);
    }

    @Override
    protected MachineBlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new MillBlockEntity(pos, state);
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
