package com.pivomod.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;

import java.util.Comparator;

/**
 * Keeps the chunk of an active machine loaded and block-ticking, so that processes keep
 * running while the player is away. The ticket lives only while the block entity ticks;
 * after a server restart it is re-acquired on the first tick of the loaded chunk.
 */
public final class MachineChunkLoader {
    private static final TicketType<BlockPos> MACHINE_TICKET =
            TicketType.create("pivomod_machine", Comparator.comparingLong(BlockPos::asLong));
    /** distance 2 -> ticket level 31 (entity ticking): the chunk fully ticks. */
    private static final int RADIUS = 2;

    private MachineChunkLoader() {
    }

    public static void acquire(ServerLevel level, BlockPos pos) {
        level.getChunkSource().addRegionTicket(MACHINE_TICKET, new ChunkPos(pos), RADIUS, pos.immutable());
    }

    public static void release(ServerLevel level, BlockPos pos) {
        level.getChunkSource().removeRegionTicket(MACHINE_TICKET, new ChunkPos(pos), RADIUS, pos.immutable());
    }
}
