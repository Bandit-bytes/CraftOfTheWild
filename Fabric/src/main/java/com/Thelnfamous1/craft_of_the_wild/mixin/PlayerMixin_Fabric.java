package com.Thelnfamous1.craft_of_the_wild.mixin;

import com.Thelnfamous1.craft_of_the_wild.item.MedalOfHonorTalusItem;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// The custom weapons' knockback needed a hook here before 1.21; players now apply the attack_knockback attribute themselves
@Mixin(Player.class)
public abstract class PlayerMixin_Fabric extends LivingEntity {

    protected PlayerMixin_Fabric(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @ModifyExpressionValue(method = "getDestroySpeed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAttributeValue(Lnet/minecraft/core/Holder;)D", ordinal = 0))
    private double modify_miningEfficiency_getDestroySpeed(double miningEfficiency){
        return MedalOfHonorTalusItem.applyEfficiencyBonus(this, miningEfficiency);
    }
}
