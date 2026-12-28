package com.pivomod.machine.fermenter;

import com.mojang.serialization.MapCodec;
import com.pivomod.machine.MachineBlock;
import com.pivomod.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class FermenterBlock extends MachineBlock {
    public FermenterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends FermenterBlock> codec() {
        return simpleCodec(FermenterBlock::new);
    }

    @Override
    protected MachineBlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new FermenterBlockEntity(pos, state);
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
