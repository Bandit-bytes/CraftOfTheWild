package com.Thelnfamous1.craft_of_the_wild.network;

import com.Thelnfamous1.craft_of_the_wild.COTWCommon;
import com.Thelnfamous1.craft_of_the_wild.client.COTWCommonClient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

/** Sends the saddle a horse wears to clients, so they can render it. */
public record SyncSaddlePayload(int entityId, ItemStack saddle) implements CustomPacketPayload {
    public static final Type<SyncSaddlePayload> TYPE = new Type<>(COTWCommon.getResourceLocation("sync_saddle"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncSaddlePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SyncSaddlePayload::entityId,
            ItemStack.OPTIONAL_STREAM_CODEC, SyncSaddlePayload::saddle,
            SyncSaddlePayload::new);

    /** Runs on the client thread. */
    public void handle() {
        COTWCommonClient.getPacketHandler().handleSyncSaddlePacket(this.entityId, this.saddle);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
