package com.Thelnfamous1.craft_of_the_wild.registration;

import com.Thelnfamous1.craft_of_the_wild.platform.Services;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.Collection;
import java.util.function.Supplier;

/**
 * Registers entries into a registry from common code. Each loader provides a {@link Factory} through
 * {@code META-INF/services}: NeoForge uses a DeferredRegister on the mod event bus, Fabric registers immediately.
 */
public interface RegistrationProvider<T> {

    static <T> RegistrationProvider<T> get(ResourceKey<? extends Registry<T>> registryKey, String modId) {
        return Factory.INSTANCE.create(registryKey, modId);
    }

    <I extends T> RegistryObject<I> register(String name, Supplier<? extends I> supplier);

    /** Every entry registered through this provider, in registration order. */
    Collection<RegistryObject<T>> getEntries();

    ResourceKey<? extends Registry<T>> getRegistryKey();

    Registry<T> getRegistry();

    String getModId();

    interface Factory {
        Factory INSTANCE = Services.load(Factory.class);

        <T> RegistrationProvider<T> create(ResourceKey<? extends Registry<T>> registryKey, String modId);
    }
}
