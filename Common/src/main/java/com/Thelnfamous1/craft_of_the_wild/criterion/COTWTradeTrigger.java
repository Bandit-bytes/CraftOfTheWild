package com.Thelnfamous1.craft_of_the_wild.criterion;

import com.Thelnfamous1.craft_of_the_wild.entity.COTWVillager;
import com.Thelnfamous1.craft_of_the_wild.init.CriterionInit;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.CriterionValidator;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.Optional;

/** Like vanilla's villager_trade trigger, for the mod's traders. */
public class COTWTradeTrigger extends SimpleCriterionTrigger<COTWTradeTrigger.TriggerInstance> {

   @Override
   public Codec<TriggerInstance> codec() {
      return TriggerInstance.CODEC;
   }

   public <T extends Entity & COTWVillager> void trigger(ServerPlayer pPlayer, T pVillager, ItemStack pStack) {
      LootContext lootcontext = EntityPredicate.createContext(pPlayer, pVillager);
      this.trigger(pPlayer, (triggerInstance) -> triggerInstance.matches(lootcontext, pStack));
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> villager,
                                 Optional<ItemPredicate> item) implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                      EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                      EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("villager").forGetter(TriggerInstance::villager),
                      ItemPredicate.CODEC.optionalFieldOf("item").forGetter(TriggerInstance::item))
              .apply(instance, TriggerInstance::new));

      public static Criterion<TriggerInstance> tradedWithVillager() {
         return CriterionInit.TRADE.get().createCriterion(new TriggerInstance(Optional.empty(), Optional.empty(), Optional.empty()));
      }

      public static Criterion<TriggerInstance> tradedWithVillager(EntityPredicate.Builder pVillager) {
         return CriterionInit.TRADE.get().createCriterion(new TriggerInstance(Optional.of(EntityPredicate.wrap(pVillager)), Optional.empty(), Optional.empty()));
      }

      public boolean matches(LootContext pContext, ItemStack pStack) {
         if (this.villager.isPresent() && !this.villager.get().matches(pContext)) {
            return false;
         }
         return this.item.isEmpty() || this.item.get().test(pStack);
      }

      @Override
      public void validate(CriterionValidator validator) {
         SimpleCriterionTrigger.SimpleInstance.super.validate(validator);
         validator.validateEntity(this.villager, ".villager");
      }
   }
}
