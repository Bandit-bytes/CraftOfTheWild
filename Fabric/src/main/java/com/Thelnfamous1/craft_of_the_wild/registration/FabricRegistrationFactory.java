package com.Thelnfamous1.craft_of_the_wild.registration;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/** Fabric registration: entries are registered into the built-in registry immediately. */
public class FabricRegistrationFactory implements RegistrationProvider.Factory {

    @Override
    @SuppressWarnings("unchecked")
    public <T> RegistrationProvider<T> create(ResourceKey<? extends Registry<T>> registryKey, String modId) {
        Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.get(registryKey.location());
        if (registry == null) {
            throw new IllegalStateException("No built-in registry " + registryKey.location());
        }
        return new Provider<>(registry, modId);
    }

    private static final class Provider<T> implements RegistrationProvider<T> {
        private final Registry<T> registry;
        private final String modId;
        private final List<RegistryObject<T>> entries = new ArrayList<>();
        private final Collection<RegistryObject<T>> entriesView = Collections.unmodifiableList(this.entries);

        private Provider(Registry<T> registry, String modId) {
            this.registry = registry;
            this.modId = modId;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <I extends T> RegistryObject<I> register(String name, Supplier<? extends I> supplier) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(this.modId, name);
            ResourceKey<I> key = (ResourceKey<I>) ResourceKey.create(this.registry.key(), id);
            I value = supplier.get();
            Holder<T> holder = Registry.registerForHolder(this.registry, (ResourceKey<T>) key, value);
            RegistryObject<I> object = new RegistryObject<>() {
                @Override
                public ResourceKey<I> getResourceKey() {
                    return key;
                }

                @Override
                public ResourceLocation getId() {
                    return id;
                }

                @Override
                public I get() {
                    return value;
                }

                @Override
                public Holder<I> asHolder() {
                    return (Holder<I>) holder;
                }
            };
            this.entries.add((RegistryObject<T>) object);
            return object;
        }

        @Override
        public Collection<RegistryObject<T>> getEntries() {
            return this.entriesView;
        }

        @Override
        public ResourceKey<? extends Registry<T>> getRegistryKey() {
            return this.registry.key();
        }

        @Override
        public Registry<T> getRegistry() {
            return this.registry;
        }

        @Override
        public String getModId() {
            return this.modId;
        }
    }
}
