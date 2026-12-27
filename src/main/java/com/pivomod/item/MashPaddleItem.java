package com.pivomod.item;

import com.pivomod.machine.mash.MashTunBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Mash paddle: doughs in the mash tun once the mash has reached 60 C. */
public class MashPaddleItem extends Item {
    public MashPaddleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!(level.getBlockEntity(pos) instanceof MashTunBlockEntity mash)) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        if (!level.isClientSide && player != null) {
            if (mash.doughIn()) {
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.7F, 0.8F);
                player.displayClientMessage(Component.translatable("message.pivomod.paddle.started"), true);
            } else {
                String key = switch (mash.getStage()) {
                    case MashTunBlockEntity.STAGE_HEATING -> "message.pivomod.paddle.heating";
                    case MashTunBlockEntity.STAGE_MASHING -> "message.pivomod.paddle.mashing";
                    case MashTunBlockEntity.STAGE_LAUTERING -> "message.pivomod.paddle.lautering";
                    case MashTunBlockEntity.STAGE_OUTPUT -> "message.pivomod.paddle.output";
                    default -> "message.pivomod.paddle.idle";
                };
                player.displayClientMessage(Component.translatable(key, (int) MashTunBlockEntity.STRIKE_TEMP), true);
                // Not ready yet: open the tun so the temperature and stage are visible at a glance.
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.openMenu(mash);
                }
            }
        }
        if (player != null) {
            player.swing(context.getHand());
        }
        return InteractionResult.SUCCESS;
    }
}
