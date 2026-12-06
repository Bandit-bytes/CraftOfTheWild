package com.Thelnfamous1.craft_of_the_wild.network;

import com.Thelnfamous1.craft_of_the_wild.COTWCommon;
import com.Thelnfamous1.craft_of_the_wild.client.COTWCommonClient;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.effect.MobEffect;

import java.util.HashMap;
import java.util.Map;

/** Sends an entity's disguise effect cooldowns to the clients that can see it. */
public record SyncDisguiseEffectCooldownsPayload(int entityId, Map<Holder<MobEffect>, Integer> disguiseEffectCooldowns) implements CustomPacketPayload {
    public static final Type<SyncDisguiseEffectCooldownsPayload> TYPE = new Type<>(COTWCommon.getResourceLocation("sync_disguise_effect_cooldowns"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncDisguiseEffectCooldownsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SyncDisguiseEffectCooldownsPayload::entityId,
            ByteBufCodecs.map(HashMap::new, MobEffect.STREAM_CODEC, ByteBufCodecs.VAR_INT), SyncDisguiseEffectCooldownsPayload::disguiseEffectCooldowns,
            SyncDisguiseEffectCooldownsPayload::new);

    public SyncDisguiseEffectCooldownsPayload {
        disguiseEffectCooldowns = new HashMap<>(disguiseEffectCooldowns);
    }

    /** Runs on the client thread. */
    public void handle() {
        COTWCommonClient.getPacketHandler().handleSyncDisguiseEffectPacket(this.entityId, this.disguiseEffectCooldowns);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
