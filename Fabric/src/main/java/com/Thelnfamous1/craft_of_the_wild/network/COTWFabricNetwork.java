package com.Thelnfamous1.craft_of_the_wild.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class COTWFabricNetwork {

    /** Registers the payload types; runs on both sides. */
    public static void registerPayloadTypes() {
        PayloadTypeRegistry.playS2C().register(CircleParticlesPayload.TYPE, CircleParticlesPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(SyncDisguiseEffectCooldownsPayload.TYPE, SyncDisguiseEffectCooldownsPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(SyncSaddlePayload.TYPE, SyncSaddlePayload.STREAM_CODEC);
    }

    /** Registers the client's handlers, which run on the client's main thread. */
    public static void registerClientPackets(){
        ClientPlayNetworking.registerGlobalReceiver(CircleParticlesPayload.TYPE, (payload, context) -> payload.handle());
        ClientPlayNetworking.registerGlobalReceiver(SyncDisguiseEffectCooldownsPayload.TYPE, (payload, context) -> payload.handle());
        ClientPlayNetworking.registerGlobalReceiver(SyncSaddlePayload.TYPE, (payload, context) -> payload.handle());
    }
}
