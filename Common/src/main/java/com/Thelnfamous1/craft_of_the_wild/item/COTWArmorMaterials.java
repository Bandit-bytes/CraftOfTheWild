package com.Thelnfamous1.craft_of_the_wild.item;

import com.Thelnfamous1.craft_of_the_wild.COTWCommon;
import com.Thelnfamous1.craft_of_the_wild.Constants;
import com.Thelnfamous1.craft_of_the_wild.init.ItemInit;
import com.Thelnfamous1.craft_of_the_wild.registration.RegistrationProvider;
import com.Thelnfamous1.craft_of_the_wild.registration.RegistryObject;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

/**
 * The mod's armor materials. Each one's id is also its armor texture name, as in
 * {@code craft_of_the_wild:textures/models/armor/radiant_layer_1.png}.
 */
public final class COTWArmorMaterials {
    public static final RegistrationProvider<ArmorMaterial> ARMOR_MATERIALS = RegistrationProvider.get(Registries.ARMOR_MATERIAL, Constants.MODID);

    // Armor durability is now set on each item: the piece's base durability (ArmorItem.Type#getDurability) times this multiplier
    public static final int RADIANT_DURABILITY_MULTIPLIER = 15;
    public static final int HYLIAN_DURABILITY_MULTIPLIER = 15;
    public static final int BOKOBLIN_DURABILITY_MULTIPLIER = 7;

    public static final RegistryObject<ArmorMaterial> RADIANT = register("radiant", 2, 5, 6, 2, 9,
            SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, () -> Ingredient.of(ItemInit.LUMINOUS_STONE.get()));
    public static final RegistryObject<ArmorMaterial> HYLIAN = register("hylian", 2, 5, 6, 2, 9,
            SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, () -> Ingredient.of(Items.IRON_INGOT));
    public static final RegistryObject<ArmorMaterial> BOKOBLIN = register("bokoblin", 1, 3, 5, 2, 9,
            SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, () -> Ingredient.of(Items.LEATHER));
    /** The Monster Horse Armor's material; horse armor only has a body slot. Its texture is set on the item itself. */
    public static final RegistryObject<ArmorMaterial> MONSTER_HORSE = ARMOR_MATERIALS.register("monster_horse", () -> {
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.BODY, 7);
        return new ArmorMaterial(defense, 9, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.EMPTY,
                List.of(new ArmorMaterial.Layer(COTWCommon.getResourceLocation("monster_horse"))), 0.0F, 0.0F);
    });

    private COTWArmorMaterials() {
    }

    private static RegistryObject<ArmorMaterial> register(String name, int boots, int leggings, int chestplate, int helmet,
                                                          int enchantmentValue, Holder<SoundEvent> equipSound,
                                                          float toughness, float knockbackResistance,
                                                          Supplier<Ingredient> repairIngredient) {
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.BOOTS, boots);
        defense.put(ArmorItem.Type.LEGGINGS, leggings);
        defense.put(ArmorItem.Type.CHESTPLATE, chestplate);
        defense.put(ArmorItem.Type.HELMET, helmet);
        return ARMOR_MATERIALS.register(name, () -> new ArmorMaterial(defense, enchantmentValue, equipSound, repairIngredient,
                List.of(new ArmorMaterial.Layer(COTWCommon.getResourceLocation(name))), toughness, knockbackResistance));
    }

    public static void loadClass() {
    }
}
