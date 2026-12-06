package com.Thelnfamous1.craft_of_the_wild.recipe;

import com.Thelnfamous1.craft_of_the_wild.init.RecipeSerializerInit;
import com.Thelnfamous1.craft_of_the_wild.item.AlternateArmor;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class AlternateArmorRecipe extends CustomRecipe {
   public AlternateArmorRecipe(CraftingBookCategory pCategory) {
      super(pCategory);
   }

   @Override
   public boolean matches(CraftingInput pInv, Level pLevel) {
      ItemStack itemstack = ItemStack.EMPTY;

      for(int i = 0; i < pInv.size(); ++i) {
         ItemStack stackInSlot = pInv.getItem(i);
         if (!stackInSlot.isEmpty()) {
            if (stackInSlot.getItem() instanceof AlternateArmor) {
               if (!itemstack.isEmpty()) {
                  return false;
               }

               itemstack = stackInSlot;
            } else {
               return false;
            }
         }
      }

      return !itemstack.isEmpty();
   }

   @Override
   public ItemStack assemble(CraftingInput pContainer, HolderLookup.Provider pRegistries) {
      ItemStack itemstack = ItemStack.EMPTY;

      for(int i = 0; i < pContainer.size(); ++i) {
         ItemStack stackInSlot = pContainer.getItem(i);
         if (!stackInSlot.isEmpty()) {
            Item item = stackInSlot.getItem();
            if (item instanceof AlternateArmor) {
               if (!itemstack.isEmpty()) {
                  return ItemStack.EMPTY;
               }

               itemstack = stackInSlot.copy();
               AlternateArmor.setUseAlternate(itemstack, !AlternateArmor.usingAlternate(stackInSlot));
            } else {
               return ItemStack.EMPTY;
            }
         }
      }

      return itemstack;
   }

   @Override
   public boolean canCraftInDimensions(int pWidth, int pHeight) {
      return pWidth * pHeight >= 2;
   }

   @Override
   public RecipeSerializer<?> getSerializer() {
      return RecipeSerializerInit.ALTERNATE_ARMOR.get();
   }
}