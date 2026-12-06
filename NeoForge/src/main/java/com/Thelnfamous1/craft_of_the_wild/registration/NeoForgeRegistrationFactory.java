package com.Thelnfamous1.craft_of_the_wild.registration;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/** NeoForge registration: a DeferredRegister registered on the mod's event bus. Providers must be created during mod construction. */
public class NeoForgeRegistrationFactory implements RegistrationProvider.Factory {

    @Override
    public <T> RegistrationProvider<T> create(ResourceKey<? extends Registry<T>> registryKey, String modId) {
        ModContainer container = ModList.get().getModContainerById(modId)
                .orElseThrow(() -> new IllegalStateException("No mod with id " + modId));
        IEventBus modBus = container.getEventBus();
        if (modBus == null) {
            throw new IllegalStateException("Mod " + modId + " has no event bus");
        }
        DeferredRegister<T> register = DeferredRegister.create(registryKey, modId);
        register.register(modBus);
        return new Provider<>(register, modId);
    }

    private static final class Provider<T> implements RegistrationProvider<T> {
        private final DeferredRegister<T> register;
        private final String modId;
        private final List<RegistryObject<T>> entries = new ArrayList<>();
        private final Collection<RegistryObject<T>> entriesView = Collections.unmodifiableList(this.entries);

        private Provider(DeferredRegister<T> register, String modId) {
            this.register = register;
            this.modId = modId;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <I extends T> RegistryObject<I> register(String name, Supplier<? extends I> supplier) {
            DeferredHolder<T, I> holder = this.register.register(name, supplier);
            RegistryObject<I> object = new RegistryObject<>() {
                @Override
                public ResourceKey<I> getResourceKey() {
                    return (ResourceKey<I>) holder.getKey();
                }

                @Override
                public ResourceLocation getId() {
                    return holder.getId();
                }

                @Override
                public I get() {
                    return holder.get();
                }

                @Override
                public Holder<I> asHolder() {
                    // Once registered, hand out the registry's own holder: a DeferredHolder hashes differently from a
                    // Holder.Reference, so maps keyed by holders (such as active mob effects) would not find it
                    return (Holder<I>) holder.getDelegate();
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
            return this.register.getRegistryKey();
        }

        @Override
        public Registry<T> getRegistry() {
            return this.register.getRegistry().get();
        }

        @Override
        public String getModId() {
            return this.modId;
        }
    }
}
