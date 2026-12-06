package com.Thelnfamous1.craft_of_the_wild.mixin;

import net.minecraft.core.Holder;
import com.Thelnfamous1.craft_of_the_wild.item.AlternateArmor;
import com.Thelnfamous1.craft_of_the_wild.item.HylianAlternateArmorItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(HylianAlternateArmorItem.class)
public abstract class HylianAlternateArmorItemMixin_Forge extends HylianArmorItemMixin_Forge {
    public HylianAlternateArmorItemMixin_Forge(Holder<ArmorMaterial> pMaterial, Type pType, Properties pProperties) {
        super(pMaterial, pType, pProperties);
    }

    @Override
    public @Nullable ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        if(AlternateArmor.usingAlternate(stack)){
            return AlternateArmor.getArmorTextureResource(stack, null);
        }
        return super.getArmorTexture(stack, entity, slot, layer, innerModel);
    }
}
