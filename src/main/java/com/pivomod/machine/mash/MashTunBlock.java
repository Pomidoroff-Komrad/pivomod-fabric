package com.pivomod.machine.mash;

import com.mojang.serialization.MapCodec;
import com.pivomod.machine.MachineBlock;
import com.pivomod.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class MashTunBlock extends MachineBlock {
    public MashTunBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends MashTunBlock> codec() {
        return simpleCodec(MashTunBlock::new);
    }

    @Override
    protected MachineBlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new MashTunBlockEntity(pos, state);
    }

    @Override
    public float heatOutput() {
        return 4.0F;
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
