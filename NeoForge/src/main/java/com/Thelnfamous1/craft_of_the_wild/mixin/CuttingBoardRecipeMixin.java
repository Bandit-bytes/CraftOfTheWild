package com.Thelnfamous1.craft_of_the_wild.mixin;

import com.Thelnfamous1.craft_of_the_wild.init.ItemInit;
import com.Thelnfamous1.craft_of_the_wild.recipe.PotionInfusionRecipe;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Carries a Monster Cake's infused potion over to the slices Farmer's Delight's Cutting Board cuts from it.
 * Farmer's Delight is optional: this only applies if its recipe class is ever loaded.
 */
@Pseudo
@Mixin(targets = "vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe", remap = false)
public abstract class CuttingBoardRecipeMixin {

    @Inject(method = "rollResults", at = @At("RETURN"), remap = false, require = 0)
    private void craft_of_the_wild$keepInfusedPotion(RandomSource random, int fortuneLevel, RecipeWrapper inventory, CallbackInfoReturnable<List<ItemStack>> cir) {
        ItemStack input = inventory.getItem(0);
        if (!input.is(ItemInit.MONSTER_CAKE.get())) {
            return;
        }
        // A placed cake's potion is copied back onto the item as a component when it is picked up
        Holder<Potion> potion = PotionInfusionRecipe.getInfusedPotion(input);
        if (potion == null) {
            return;
        }
        for (ItemStack result : cir.getReturnValue()) {
            if (result.is(ItemInit.MONSTER_CAKE_SLICE.get())) {
                PotionInfusionRecipe.setInfusedPotion(result, potion);
            }
        }
    }
}
