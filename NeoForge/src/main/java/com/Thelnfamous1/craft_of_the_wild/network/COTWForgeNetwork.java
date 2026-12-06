package com.Thelnfamous1.craft_of_the_wild.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class COTWForgeNetwork {
    private static final String PROTOCOL_VERSION = "1";

    /** Registered on the mod event bus. Handlers run on the client's main thread. */
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToClient(CircleParticlesPayload.TYPE, CircleParticlesPayload.STREAM_CODEC, (payload, context) -> payload.handle());
        registrar.playToClient(SyncDisguiseEffectCooldownsPayload.TYPE, SyncDisguiseEffectCooldownsPayload.STREAM_CODEC, (payload, context) -> payload.handle());
        registrar.playToClient(SyncSaddlePayload.TYPE, SyncSaddlePayload.STREAM_CODEC, (payload, context) -> payload.handle());
    }
}
