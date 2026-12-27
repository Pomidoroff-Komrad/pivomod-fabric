package com.pivomod.machine.mash;

import com.mojang.serialization.MapCodec;
import com.pivomod.item.MashPaddleItem;
import com.pivomod.machine.MachineBlock;
import com.pivomod.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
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

    /** The mash paddle doughs in at 60 C: its useOn must win over opening the menu. */
    @Override
    protected boolean isHandledByItem(ItemStack stack) {
        return stack.getItem() instanceof MashPaddleItem;
    }
}
