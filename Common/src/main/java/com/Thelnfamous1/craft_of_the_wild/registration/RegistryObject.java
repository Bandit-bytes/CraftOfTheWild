package com.Thelnfamous1.craft_of_the_wild.registration;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

/** An entry registered through a {@link RegistrationProvider}. */
public interface RegistryObject<T> extends Supplier<T> {

    ResourceKey<T> getResourceKey();

    ResourceLocation getId();

    @Override
    T get();

    Holder<T> asHolder();
}
