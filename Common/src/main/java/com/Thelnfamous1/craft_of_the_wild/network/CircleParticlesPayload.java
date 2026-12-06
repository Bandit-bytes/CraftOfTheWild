package com.Thelnfamous1.craft_of_the_wild.network;

import com.Thelnfamous1.craft_of_the_wild.COTWCommon;
import com.Thelnfamous1.craft_of_the_wild.client.COTWCommonClient;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Spawns a ring of particles on the client, such as the dust from a smash attack. */
public record CircleParticlesPayload(ParticleOptions particle, double x, double y, double z, double xZRadius, int count) implements CustomPacketPayload {
    public static final Type<CircleParticlesPayload> TYPE = new Type<>(COTWCommon.getResourceLocation("circle_particles"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CircleParticlesPayload> STREAM_CODEC = StreamCodec.composite(
            ParticleTypes.STREAM_CODEC, CircleParticlesPayload::particle,
            ByteBufCodecs.DOUBLE, CircleParticlesPayload::x,
            ByteBufCodecs.DOUBLE, CircleParticlesPayload::y,
            ByteBufCodecs.DOUBLE, CircleParticlesPayload::z,
            ByteBufCodecs.DOUBLE, CircleParticlesPayload::xZRadius,
            ByteBufCodecs.VAR_INT, CircleParticlesPayload::count,
            CircleParticlesPayload::new);

    /** Runs on the client thread. */
    public void handle() {
        COTWCommonClient.getPacketHandler().handleCircleParticlesPacket(this.particle, this.x, this.y, this.z, this.xZRadius, this.count);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
