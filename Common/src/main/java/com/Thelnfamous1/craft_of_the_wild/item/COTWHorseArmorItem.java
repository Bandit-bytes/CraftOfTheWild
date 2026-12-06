package com.Thelnfamous1.craft_of_the_wild.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ArmorMaterial;

/** Horse armor with its own texture path, instead of vanilla's textures/entity/horse/armor/horse_armor_<material>.png. */
public class COTWHorseArmorItem extends AnimalArmorItem {
    private final ResourceLocation texture;

    public COTWHorseArmorItem(Holder<ArmorMaterial> material, ResourceLocation texture, Properties properties) {
        super(material, BodyType.EQUESTRIAN, false, properties);
        this.texture = texture;
    }

    @Override
    public ResourceLocation getTexture() {
        return this.texture;
    }
}
