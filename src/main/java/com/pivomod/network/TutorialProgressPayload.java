package com.pivomod.network;

import com.pivomod.Pivomod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C: bitmask of completed quest steps ({@code com.pivomod.tutorial.TutorialSteps}).
 * {@code initial} marks the first packet of a session — the client adopts it silently instead
 * of announcing newly completed steps.
 */
public record TutorialProgressPayload(int mask, boolean initial) implements CustomPacketPayload {
    public static final Type<TutorialProgressPayload> TYPE = new Type<>(Pivomod.id("tutorial_progress"));

    public static final StreamCodec<ByteBuf, TutorialProgressPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TutorialProgressPayload::mask,
            ByteBufCodecs.BOOL, TutorialProgressPayload::initial,
            TutorialProgressPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

}
