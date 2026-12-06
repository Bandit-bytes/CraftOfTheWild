package com.Thelnfamous1.craft_of_the_wild.init;

import com.Thelnfamous1.craft_of_the_wild.Constants;
import com.Thelnfamous1.craft_of_the_wild.registration.RegistrationProvider;
import com.Thelnfamous1.craft_of_the_wild.registration.RegistryObject;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.alchemy.Potion;

/** Item data the mod stores on stacks, which before 1.20.5 lived in the item's NBT. */
public class DataComponentInit {
    public static final RegistrationProvider<DataComponentType<?>> DATA_COMPONENT_TYPES = RegistrationProvider.get(Registries.DATA_COMPONENT_TYPE, Constants.MODID);

    /** The potion infused into a Monster Stew, Monster Cake or Monster Cake Slice. */
    public static final RegistryObject<DataComponentType<Holder<Potion>>> INFUSED_POTION = DATA_COMPONENT_TYPES.register("infused_potion",
            () -> DataComponentType.<Holder<Potion>>builder().persistent(Potion.CODEC).networkSynchronized(Potion.STREAM_CODEC).build());

    /** Whether alternate armor, such as the Hylian Hood, shows its alternate look. */
    public static final RegistryObject<DataComponentType<Boolean>> USE_ALTERNATE = DATA_COMPONENT_TYPES.register("use_alternate",
            () -> DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

    public static void loadClass() {
    }
}
