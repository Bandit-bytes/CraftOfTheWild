package com.Thelnfamous1.craft_of_the_wild.init;

import com.Thelnfamous1.craft_of_the_wild.Constants;
import com.Thelnfamous1.craft_of_the_wild.registration.RegistrationProvider;
import com.Thelnfamous1.craft_of_the_wild.registration.RegistryObject;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.function.Function;

public class ParticleInit {
    private static final RegistrationProvider<ParticleType<?>> PARTICLE_TYPES = RegistrationProvider.get(Registries.PARTICLE_TYPE, Constants.MODID);

    public static final RegistryObject<ParticleType<BlockParticleOption>> DUST_PILLAR = registerComplexParticleType("dust_pillar",
            BlockParticleOption::codec, BlockParticleOption::streamCodec);

    private static <T extends ParticleOptions> RegistryObject<ParticleType<T>> registerComplexParticleType(
            String name, Function<ParticleType<T>, MapCodec<T>> codecFactory,
            Function<ParticleType<T>, StreamCodec<? super RegistryFriendlyByteBuf, T>> streamCodecFactory) {
        return PARTICLE_TYPES.register(name, () -> new ParticleType<T>(false) {
            @Override
            public MapCodec<T> codec() {
                return codecFactory.apply(this);
            }

            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
                return streamCodecFactory.apply(this);
            }
        });
    }

    public static void loadClass() {
    }
}
