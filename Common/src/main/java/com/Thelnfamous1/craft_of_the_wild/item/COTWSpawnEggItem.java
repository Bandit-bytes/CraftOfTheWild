package com.Thelnfamous1.craft_of_the_wild.item;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public class COTWSpawnEggItem extends SpawnEggItem {
    private static final List<COTWSpawnEggItem> EGGS = new ArrayList<>();
    // Same as SpawnEggItem's, which is private
    private static final MapCodec<EntityType<?>> ENTITY_TYPE_FIELD_CODEC = BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("id");
    private final Supplier<? extends EntityType<? extends Mob>> typeSupplier;

    public COTWSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor, Properties properties) {
        //noinspection ConstantConditions
        super(null, backgroundColor, highlightColor, properties);
        this.typeSupplier = type;
        EGGS.add(this);
    }

    public static List<COTWSpawnEggItem> getEggs() {
        return Collections.unmodifiableList(EGGS);
    }

    public EntityType<? extends Mob> type(){
        return this.typeSupplier.get();
    }

    @Override
    public EntityType<?> getType(ItemStack stack) {
        CustomData entityData = stack.getOrDefault(DataComponents.ENTITY_DATA, CustomData.EMPTY);
        return !entityData.isEmpty() ? entityData.read(ENTITY_TYPE_FIELD_CODEC).result().orElse(this.type()) : this.type();
    }

    /**
     * The eggs have their own textures, so they are never tinted: white leaves them as drawn.
     * Vanilla tints every egg in SpawnEggItem.BY_ID with this, and item/generated models take tints on every layer.
     */
    @Override
    public int getColor(int tintIndex) {
        return 0xFFFFFF;
    }

    @Override
    public FeatureFlagSet requiredFeatures() {
        return this.type().requiredFeatures();
    }
}