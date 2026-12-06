package com.Thelnfamous1.craft_of_the_wild.init;

import com.Thelnfamous1.craft_of_the_wild.COTWCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** A melee weapon with custom attack damage, speed, reach and knockback, such as the Spring-Loaded Hammer. */
public class COTWCustomWeaponItem extends Item {
    public static final ResourceLocation BASE_ATTACK_REACH_ID = COTWCommon.getResourceLocation("base_attack_reach");
    public static final ResourceLocation BASE_ATTACK_KNOCKBACK_ID = COTWCommon.getResourceLocation("base_attack_knockback");
    /** A player's base entity interaction range, which reach is measured against. */
    private static final float BASE_REACH = 3.0F;
    private final TagKey<Item> repairItemTag;

    public COTWCustomWeaponItem(Properties properties, TagKey<Item> repairItemTag, float attackDamage, float attackSpeed) {
        this(properties, repairItemTag, attackDamage, attackSpeed, BASE_REACH, 0);
    }

    public COTWCustomWeaponItem(Properties properties, TagKey<Item> repairItemTag, float attackDamage, float attackSpeed, float attackRange) {
        this(properties, repairItemTag, attackDamage, attackSpeed, attackRange, 0);
    }

    public COTWCustomWeaponItem(Properties properties, TagKey<Item> repairItemTag, float attackDamage, float attackSpeed, float attackReach, float attackKnockback) {
        super(properties.attributes(createAttributes(attackDamage, attackSpeed, attackReach, attackKnockback)));
        this.repairItemTag = repairItemTag;
    }

    public static ItemAttributeModifiers createAttributes(float attackDamage, float attackSpeed, float attackReach, float attackKnockback) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, attackDamage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, attackSpeed - 4.0F, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        if (attackReach - BASE_REACH != 0.0F) {
            builder.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(BASE_ATTACK_REACH_ID, attackReach - BASE_REACH, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        }
        if (attackKnockback != 0.0F) {
            builder.add(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(BASE_ATTACK_KNOCKBACK_ID, attackKnockback, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        }
        return builder.build();
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !player.isCreative();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(2, miner, EquipmentSlot.MAINHAND);
        }
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return 1;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return repairCandidate.is(this.repairItemTag);
    }
}
