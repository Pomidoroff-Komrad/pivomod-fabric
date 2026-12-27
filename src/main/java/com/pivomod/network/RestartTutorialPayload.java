package com.pivomod.network;

import com.pivomod.Pivomod;
import com.pivomod.tutorial.TutorialEvents;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S: the player pressed "Replay tutorial" in the brewer's book. The server restarts the
 * completed quest; the book must be in the player's hand (the same rule as editing entries).
 */
public record RestartTutorialPayload() implements CustomPacketPayload {
    public static final Type<RestartTutorialPayload> TYPE = new Type<>(Pivomod.id("restart_tutorial"));
    public static final RestartTutorialPayload INSTANCE = new RestartTutorialPayload();
    public static final StreamCodec<ByteBuf, RestartTutorialPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RestartTutorialPayload payload, net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.Context context) {
        ServerPlayer player = context.player();
        if (EditBookEntryPayload.findBook(player).isEmpty()) {
            return;
        }
        TutorialEvents.restart(player);
    }
}
