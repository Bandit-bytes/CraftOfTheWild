package com.Thelnfamous1.craft_of_the_wild.duck;

import com.Thelnfamous1.craft_of_the_wild.init.MobEffectInit;
import com.Thelnfamous1.craft_of_the_wild.util.COTWTags;
import com.Thelnfamous1.craft_of_the_wild.util.COTWUtil;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public interface DisguiseEffectUser {
    int DEFAULT_DISGUISE_COOLDOWN_TICKS = COTWUtil.secondsToTicks(5);

    int craft_of_the_wild$getDisguiseEffectCooldownTicks(Holder<MobEffect> disguiseEffect);

    void craft_of_the_wild$setDisguiseEffectCooldownTicks(Holder<MobEffect> disguiseEffect, int disguiseCooldownTicks);

    default boolean craft_of_the_wild$canApplyDisguiseEffect(Holder<MobEffect> disguiseEffect){
         return this.craft_of_the_wild$getDisguiseEffectCooldownTicks(disguiseEffect) <= 0;
     }

     default void craft_of_the_wild$cooldownDisguiseEffect(Holder<MobEffect> mobEffect){
        this.craft_of_the_wild$setDisguiseEffectCooldownTicks(mobEffect, DEFAULT_DISGUISE_COOLDOWN_TICKS);
     }

     @Nullable
     default Holder<MobEffect> craft_of_the_wild$getAffectingDisguiseEffect(Entity target){
         return target.getType().is(COTWTags.RADIANT_DISGUISE_AFFECTS) ?
                 MobEffectInit.RADIANT_DISGUISE.asHolder() :
                 target.getType().is(COTWTags.BOKOLBIN_DISGUISE_AFFECTS) ?
                         MobEffectInit.BOKOBLIN_DISGUISE.asHolder() :
                         null;
     }

    void craft_of_the_wild$syncDisguiseEffectCooldowns(Map<Holder<MobEffect>, Integer> disguiseEffectCooldowns);

    void craft_of_the_wild$removeDisguiseEffect(Holder<MobEffect> disguiseEffect);
}
