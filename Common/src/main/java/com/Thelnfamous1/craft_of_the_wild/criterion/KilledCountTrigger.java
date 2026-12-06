package com.Thelnfamous1.craft_of_the_wild.criterion;

import com.Thelnfamous1.craft_of_the_wild.init.CriterionInit;
import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;

/**
 * Triggers when a player kills an entity, once they have killed at least kill_count entities of that type.
 * With counted_entities, an entity type tag such as "#craft_of_the_wild:stone_taluses", kills of all the types in it count together instead.
 */
public class KilledCountTrigger extends SimpleCriterionTrigger<KilledCountTrigger.TriggerInstance> {
   final ResourceLocation id;

   public KilledCountTrigger(ResourceLocation pId) {
      this.id = pId;
   }

   @Override
   public ResourceLocation getId() {
      return this.id;
   }

   @Override
   public KilledCountTrigger.TriggerInstance createInstance(JsonObject pJson, ContextAwarePredicate pPredicate, DeserializationContext pDeserializationContext) {
      TagKey<EntityType<?>> countedEntities = null;
      if (pJson.has("counted_entities")) {
         String tag = GsonHelper.getAsString(pJson, "counted_entities");
         countedEntities = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(tag.startsWith("#") ? tag.substring(1) : tag));
      }
      return new KilledCountTrigger.TriggerInstance(this.id, pPredicate, EntityPredicate.fromJson(pJson, "entity", pDeserializationContext), pJson.get("kill_count").getAsInt(), countedEntities);
   }

   public void trigger(ServerPlayer pPlayer, Entity pEntity) {
      LootContext lootcontext = EntityPredicate.createContext(pPlayer, pEntity);
      this.trigger(pPlayer, (instance) -> instance.matches(pPlayer, lootcontext));
   }

   public static class TriggerInstance extends AbstractCriterionTriggerInstance {
      private final ContextAwarePredicate entityPredicate;
      private final int killCount;
      @Nullable
      private final TagKey<EntityType<?>> countedEntities;

      public TriggerInstance(ResourceLocation pCriterion, ContextAwarePredicate pPlayer, ContextAwarePredicate pEntityPredicate, int pKillCount) {
         this(pCriterion, pPlayer, pEntityPredicate, pKillCount, null);
      }

      public TriggerInstance(ResourceLocation pCriterion, ContextAwarePredicate pPlayer, ContextAwarePredicate pEntityPredicate, int pKillCount, @Nullable TagKey<EntityType<?>> countedEntities) {
         super(pCriterion, pPlayer);
         this.entityPredicate = pEntityPredicate;
         this.killCount = pKillCount;
         this.countedEntities = countedEntities;
      }

      public static KilledCountTrigger.TriggerInstance playerKilledEntity(EntityPredicate pEntityPredicate, int amount) {
         return new KilledCountTrigger.TriggerInstance(CriterionInit.PLAYER_KILLED_ENTITY_COUNT.id, ContextAwarePredicate.ANY, EntityPredicate.wrap(pEntityPredicate), amount);
      }

      public static KilledCountTrigger.TriggerInstance playerKilledEntity(EntityPredicate.Builder pEntityPredicateBuilder, int amount) {
         return new KilledCountTrigger.TriggerInstance(CriterionInit.PLAYER_KILLED_ENTITY_COUNT.id, ContextAwarePredicate.ANY, EntityPredicate.wrap(pEntityPredicateBuilder.build()), amount);
      }

      /** Matches a kill of any type in the tag, once the player has killed at least amount entities of those types in all. */
      public static KilledCountTrigger.TriggerInstance playerKilledEntities(TagKey<EntityType<?>> countedEntities, int amount) {
         return new KilledCountTrigger.TriggerInstance(CriterionInit.PLAYER_KILLED_ENTITY_COUNT.id, ContextAwarePredicate.ANY,
                 EntityPredicate.wrap(EntityPredicate.Builder.entity().of(countedEntities).build()), amount, countedEntities);
      }


      public boolean matches(ServerPlayer pPlayer, LootContext pContext) {
         return this.killedCount(pPlayer, pContext.getParam(LootContextParams.THIS_ENTITY).getType()) >= this.killCount
                 && this.entityPredicate.matches(pContext);
      }

      private int killedCount(ServerPlayer player, EntityType<?> killedType) {
         if (this.countedEntities == null) {
            return player.getStats().getValue(Stats.ENTITY_KILLED.get(killedType));
         }
         int total = 0;
         for (Holder<EntityType<?>> type : BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(this.countedEntities)) {
            total += player.getStats().getValue(Stats.ENTITY_KILLED.get(type.value()));
         }
         return total;
      }

      @Override
      public JsonObject serializeToJson(SerializationContext pConditions) {
         JsonObject jsonobject = super.serializeToJson(pConditions);
         jsonobject.add("entity", this.entityPredicate.toJson(pConditions));
         jsonobject.addProperty("kill_count", this.killCount);
         if (this.countedEntities != null) {
            jsonobject.addProperty("counted_entities", "#" + this.countedEntities.location());
         }
         return jsonobject;
      }
   }
}