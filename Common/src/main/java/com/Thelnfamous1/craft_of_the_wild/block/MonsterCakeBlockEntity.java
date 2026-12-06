package com.Thelnfamous1.craft_of_the_wild.block;

import com.Thelnfamous1.craft_of_the_wild.init.BlockInit;
import com.Thelnfamous1.craft_of_the_wild.init.DataComponentInit;
import com.Thelnfamous1.craft_of_the_wild.recipe.PotionInfusionRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Holds a placed Monster Cake's infused potion, taken from the cake item's infused_potion component. */
public class MonsterCakeBlockEntity extends BlockEntity {
    public static final String INFUSED_POTION_TAG_KEY = "InfusedPotion";
    @Nullable
    private Holder<Potion> potion;

    public MonsterCakeBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState) {
        super(blockEntityType, blockPos, blockState);
    }

    public MonsterCakeBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockInit.MONSTER_CAKE_BE.get(), blockPos, blockState);
    }

    @Nullable
    public Holder<Potion> getPotion() {
        return this.potion;
    }

    public void applyPotionEffects(Level level, LivingEntity entity) {
        PotionInfusionRecipe.applyPotionEffects(level, entity, this.potion);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.potion = null;
        if (tag.contains(INFUSED_POTION_TAG_KEY, Tag.TAG_STRING)) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString(INFUSED_POTION_TAG_KEY));
            if (id != null) {
                this.potion = BuiltInRegistries.POTION.getHolder(id).orElse(null);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.potion != null) {
            this.potion.unwrapKey().ifPresent(key -> tag.putString(INFUSED_POTION_TAG_KEY, key.location().toString()));
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        this.potion = input.get(DataComponentInit.INFUSED_POTION.get());
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (this.potion != null) {
            components.set(DataComponentInit.INFUSED_POTION.get(), this.potion);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove(INFUSED_POTION_TAG_KEY);
    }
}
