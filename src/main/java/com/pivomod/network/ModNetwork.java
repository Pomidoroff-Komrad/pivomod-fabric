package com.pivomod.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class ModNetwork {
    public static void register() {
        PayloadTypeRegistry.playC2S().register(EditBookEntryPayload.TYPE, EditBookEntryPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(RestartTutorialPayload.TYPE, RestartTutorialPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(TutorialProgressPayload.TYPE, TutorialProgressPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(EditBookEntryPayload.TYPE, EditBookEntryPayload::handle);
        ServerPlayNetworking.registerGlobalReceiver(RestartTutorialPayload.TYPE, RestartTutorialPayload::handle);
    }
}
