package com.Thelnfamous1.craft_of_the_wild.criterion;

import com.Thelnfamous1.craft_of_the_wild.init.CriterionInit;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.CriterionValidator;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.Optional;

/** Triggers when a player kills an entity, once they have killed at least kill_count entities of that type. */
public class KilledCountTrigger extends SimpleCriterionTrigger<KilledCountTrigger.TriggerInstance> {

   @Override
   public Codec<TriggerInstance> codec() {
      return TriggerInstance.CODEC;
   }

   public void trigger(ServerPlayer pPlayer, Entity pEntity) {
      LootContext lootcontext = EntityPredicate.createContext(pPlayer, pEntity);
      this.trigger(pPlayer, (instance) -> instance.matches(pPlayer, lootcontext));
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> entityPredicate,
                                 int killCount) implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                      EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                      EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("entity").forGetter(TriggerInstance::entityPredicate),
                      Codec.INT.fieldOf("kill_count").forGetter(TriggerInstance::killCount))
              .apply(instance, TriggerInstance::new));

      public static Criterion<TriggerInstance> playerKilledEntity(EntityPredicate pEntityPredicate, int amount) {
         return CriterionInit.PLAYER_KILLED_ENTITY_COUNT.get().createCriterion(
                 new TriggerInstance(Optional.empty(), Optional.of(EntityPredicate.wrap(pEntityPredicate)), amount));
      }

      public static Criterion<TriggerInstance> playerKilledEntity(EntityPredicate.Builder pEntityPredicateBuilder, int amount) {
         return CriterionInit.PLAYER_KILLED_ENTITY_COUNT.get().createCriterion(
                 new TriggerInstance(Optional.empty(), Optional.of(EntityPredicate.wrap(pEntityPredicateBuilder)), amount));
      }

      public boolean matches(ServerPlayer pPlayer, LootContext pContext) {
         return pPlayer.getStats().getValue(Stats.ENTITY_KILLED.get(pContext.getParam(LootContextParams.THIS_ENTITY).getType())) >= this.killCount
                 && (this.entityPredicate.isEmpty() || this.entityPredicate.get().matches(pContext));
      }

      @Override
      public void validate(CriterionValidator validator) {
         SimpleCriterionTrigger.SimpleInstance.super.validate(validator);
         validator.validateEntity(this.entityPredicate, ".entity");
      }
   }
}
