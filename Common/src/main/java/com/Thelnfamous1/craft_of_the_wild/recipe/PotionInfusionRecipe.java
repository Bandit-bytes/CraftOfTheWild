package com.Thelnfamous1.craft_of_the_wild.recipe;

import com.Thelnfamous1.craft_of_the_wild.init.DataComponentInit;
import com.Thelnfamous1.craft_of_the_wild.init.RecipeSerializerInit;
import com.Thelnfamous1.craft_of_the_wild.util.COTWTags;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

/** Crafts a potion-infusable item with a potion, storing the potion on the item as the infused_potion component. */
public class PotionInfusionRecipe extends CustomRecipe {
    public static final String POTION_EFFECT_TRANSLATION_KEY = "potion";

    public PotionInfusionRecipe(CraftingBookCategory category) {
        super(category);
    }

    public static void applyPotionEffects(Level level, LivingEntity entity, @Nullable Holder<Potion> potion) {
        if (!level.isClientSide && potion != null) {
            for (MobEffectInstance effectInstance : potion.value().getEffects()) {
                MobEffect effect = effectInstance.getEffect().value();
                if (effect.isInstantenous()) {
                    effect.applyInstantenousEffect(entity, entity, entity, effectInstance.getAmplifier(), 1.0);
                } else {
                    entity.addEffect(new MobEffectInstance(effectInstance));
                }
            }
        }
    }

    public static String extendDescriptionIdWithInfused(ItemStack stack) {
        return stack.getItem().getDescriptionId(stack) + ".infused";
    }

    public static String getPotionDescriptionId(Holder<Potion> infusedPotion) {
        String namespace = infusedPotion.unwrapKey().map(key -> key.location().getNamespace()).orElse("minecraft");
        return Potion.getName(Optional.of(infusedPotion), String.format("%s.%s.", POTION_EFFECT_TRANSLATION_KEY, namespace));
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack infusable = ItemStack.EMPTY;
        ItemStack potion = ItemStack.EMPTY;

        for (int slot = 0; slot < input.size(); ++slot) {
            ItemStack stackInSlot = input.getItem(slot);
            if (!stackInSlot.isEmpty()) {
                if (stackInSlot.is(COTWTags.POTION_INFUSABLE)) {
                    if (!infusable.isEmpty()) {
                        return false;
                    }
                    if (hasInfusedPotion(infusable)) {
                        return false;
                    }

                    infusable = stackInSlot;
                } else {
                    if (!isPotion(stackInSlot)) {
                        return false;
                    }
                    if (!potion.isEmpty()) {
                        return false;
                    }

                    potion = stackInSlot;
                }
            }
        }

        return !infusable.isEmpty() && !potion.isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack infusable = ItemStack.EMPTY;
        ItemStack potion = ItemStack.EMPTY;

        for (int slot = 0; slot < input.size(); ++slot) {
            ItemStack stackInSlot = input.getItem(slot);
            if (!stackInSlot.isEmpty()) {
                if (stackInSlot.is(COTWTags.POTION_INFUSABLE)) {
                    if (!infusable.isEmpty()) {
                        return ItemStack.EMPTY;
                    }
                    if (hasInfusedPotion(infusable)) {
                        return ItemStack.EMPTY;
                    }

                    infusable = stackInSlot.copy();
                } else {
                    if (!isPotion(stackInSlot)) {
                        if (!infusable.isEmpty()) {
                            return ItemStack.EMPTY;
                        }
                        if (potion.isEmpty()) {
                            return ItemStack.EMPTY;
                        }
                    }

                    potion = stackInSlot.copy();
                }
            }
        }

        if (!infusable.isEmpty() && !potion.isEmpty()) {
            return infusePotion(infusable, potion);
        } else {
            return ItemStack.EMPTY;
        }
    }

    private static ItemStack infusePotion(ItemStack infusable, ItemStack potion) {
        PotionContents contents = potion.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        return setInfusedPotion(infusable, contents.potion().orElse(null));
    }

    /** Sets the infused potion, or removes it when the potion is null. */
    public static ItemStack setInfusedPotion(ItemStack stack, @Nullable Holder<Potion> potion) {
        stack.set(DataComponentInit.INFUSED_POTION.get(), potion);
        return stack;
    }

    public static boolean hasInfusedPotion(ItemStack stack) {
        return stack.has(DataComponentInit.INFUSED_POTION.get());
    }

    private static boolean isPotion(ItemStack stack) {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.potion().isPresent();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializerInit.POTION_INFUSION.get();
    }

    @Nullable
    public static Holder<Potion> getInfusedPotion(ItemStack stack) {
        return stack.get(DataComponentInit.INFUSED_POTION.get());
    }

    public static void addInfusedPotionTooltip(ItemStack stack, List<Component> tooltip, float durationFactor, float ticksPerSecond) {
        PotionContents.addPotionTooltip(getInfusedMobEffects(stack), tooltip::add, durationFactor, ticksPerSecond);
    }

    public static List<MobEffectInstance> getInfusedMobEffects(ItemStack stack) {
        Holder<Potion> potion = getInfusedPotion(stack);
        return potion == null ? List.of() : potion.value().getEffects();
    }
}
