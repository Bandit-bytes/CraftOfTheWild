package com.Thelnfamous1.craft_of_the_wild.datagen;

import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import java.util.Optional;
import net.neoforged.neoforge.common.Tags;
import net.minecraft.advancements.Criterion;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderGetter;
import com.Thelnfamous1.craft_of_the_wild.COTWCommon;
import com.Thelnfamous1.craft_of_the_wild.criterion.COTWTradeTrigger;
import com.Thelnfamous1.craft_of_the_wild.criterion.KilledCountTrigger;
import com.Thelnfamous1.craft_of_the_wild.init.EntityInit;
import com.Thelnfamous1.craft_of_the_wild.init.ItemInit;
import com.Thelnfamous1.craft_of_the_wild.init.WorldGenInit;
import com.Thelnfamous1.craft_of_the_wild.util.COTWLootTables;
import com.Thelnfamous1.craft_of_the_wild.util.COTWTags;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.critereon.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.AdvancementProvider;

import java.util.function.Consumer;

public class ModAdventureAdvancements implements AdvancementProvider.AdvancementGenerator {

    public static final String ADVANCEMENTS_ROOT_TITLE = COTWCommon.makeDescriptionId("advancements", "adventure/root/title");
    public static final String ADVANCEMENTS_ROOT_DESCRIPTION = COTWCommon.makeDescriptionId("advancements", "adventure/root/description");
    public static final String KASS_QUEST_START_TITLE = COTWCommon.makeDescriptionId("advancements", "adventure/kass_quest_start/title");
    public static final String KASS_QUEST_START_DESCRIPTION = COTWCommon.makeDescriptionId("advancements", "adventure/kass_quest_start/description");
    public static final String KASS_QUEST_FINISH_TITLE = COTWCommon.makeDescriptionId("advancements", "adventure/kass_quest_finish/title");
    public static final String KASS_QUEST_FINISH_DESCRIPTION = COTWCommon.makeDescriptionId("advancements", "adventure/kass_quest_finish/description");
    public static final String DEFEAT_STONE_TALUS_TITLE = COTWCommon.makeDescriptionId("advancements", "adventure/defeat_stone_talus/title");
    public static final String DEFEAT_STONE_TALUS_DESCRIPTION = COTWCommon.makeDescriptionId("advancements", "adventure/defeat_stone_talus/description");
    public static final String DEFEAT_TWENTY_STONE_TALUS_TITLE = COTWCommon.makeDescriptionId("advancements", "adventure/defeat_twenty_stone_talus/title");
    public static final String DEFEAT_TWENTY_STONE_TALUS_DESCRIPTION = COTWCommon.makeDescriptionId("advancements", "adventure/defeat_twenty_stone_talus/description");
    public static final String TRADE_WITH_KILTON_TITLE = COTWCommon.makeDescriptionId("advancements", "adventure/trade_with_kilton/title");
    public static final String TRADE_WITH_KILTON_DESCRIPTION = COTWCommon.makeDescriptionId("advancements", "adventure/trade_with_kilton//description");

    /**
     * The root advancement, for finding a Stables, is hand-written in data/craft_of_the_wild/advancement/adventure/root.json:
     * the Stables structures are hand-written data too, so the generator's registries don't have them.
     */
    public static final ResourceLocation ROOT = COTWCommon.getResourceLocation("adventure/root");

    @Override
    public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper existingFileHelper) {
        HolderGetter<Biome> biomes = registries.lookupOrThrow(Registries.BIOME);
        AdvancementHolder rockHunter = Advancement.Builder.advancement()
                .parent(ROOT)
                .display(
                        Items.COBBLESTONE,
                        Component.translatable(DEFEAT_STONE_TALUS_TITLE),
                        Component.translatable(DEFEAT_STONE_TALUS_DESCRIPTION),
                        (ResourceLocation) null, AdvancementType.TASK, true, true, false)
                .addCriterion("defeat_stone_talus", KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().of(COTWTags.STONE_TALUSES)))
                .save(saver, COTWCommon.getResourceLocation("adventure/stone_talus_defeat"), existingFileHelper);
        Advancement.Builder.advancement()
                .parent(rockHunter)
                .display(
                        ItemInit.MEDAL_OF_HONOR_TALUS.get(),
                        Component.translatable(DEFEAT_TWENTY_STONE_TALUS_TITLE),
                        Component.translatable(DEFEAT_TWENTY_STONE_TALUS_DESCRIPTION),
                        null, AdvancementType.CHALLENGE, true, true, false)
                // Kills of every kind of Talus count together
                .addCriterion("defeat_twenty_stone_talus", KilledCountTrigger.TriggerInstance.playerKilledEntities(COTWTags.STONE_TALUSES, 20))
                .rewards(AdvancementRewards.Builder.loot(COTWLootTables.DEFEAT_TWENTY_STONE_TALUS))
                .save(saver, COTWCommon.getResourceLocation("adventure/stone_talus_defeat_twenty"), existingFileHelper);
        AdvancementHolder kassQuestStart = Advancement.Builder.advancement()
                .parent(ROOT)
                .display(
                        ItemInit.MUSIC_DISC_STABLES.get(),
                        Component.translatable(KASS_QUEST_START_TITLE),
                        Component.translatable(KASS_QUEST_START_DESCRIPTION),
                        (ResourceLocation)null, AdvancementType.TASK, true, false, false)
                .addCriterion("kass_play", kassMusicTrigger(Tags.Items.MUSIC_DISCS))
                .save(saver, COTWCommon.getResourceLocation("adventure/kass_quest_start"), existingFileHelper);
        Advancement.Builder.advancement()
                .parent(kassQuestStart)
                .display(
                        ItemInit.MUSIC_DISC_OF_THE_WILD.get(),
                        Component.translatable(KASS_QUEST_FINISH_TITLE),
                        Component.translatable(KASS_QUEST_FINISH_DESCRIPTION),
                        (ResourceLocation)null, AdvancementType.CHALLENGE, true, true, false)
                .requirements(AdvancementRequirements.Strategy.AND)
                .addCriterion("kass_play_c418", kassMusicTriggerInBiome(biomes, COTWTags.C418_MUSIC_DISCS))
                .addCriterion("kass_play_relic", kassMusicTriggerInBiome(biomes, Items.MUSIC_DISC_RELIC))
                .addCriterion("kass_play_otherside", kassMusicTriggerInBiome(biomes, Items.MUSIC_DISC_OTHERSIDE))
                .addCriterion("kass_play_pigstep", kassMusicTriggerInBiome(biomes, Items.MUSIC_DISC_PIGSTEP))
                .addCriterion("kass_play_5", kassMusicTriggerInBiome(biomes, Items.MUSIC_DISC_5))
                .addCriterion("kass_play_stables", kassMusicTriggerInBiome(biomes, ItemInit.MUSIC_DISC_STABLES.get()))
                .addCriterion("kass_play_lost_city", kassMusicTriggerInBiome(biomes, ItemInit.MUSIC_DISC_LOST_CITY.get()))
                .addCriterion("kass_play_a_rocky_ballad", kassMusicTriggerInBiome(biomes, ItemInit.MUSIC_DISC_A_ROCKY_BALLAD.get()))
                .rewards(AdvancementRewards.Builder.loot(COTWLootTables.KASS_QUEST_FINISH))
                .save(saver, COTWCommon.getResourceLocation("adventure/kass_quest_finish"), existingFileHelper);
        Advancement.Builder.advancement()
                .parent(ROOT)
                .display(
                        ItemInit.MON.get(),
                        Component.translatable(TRADE_WITH_KILTON_TITLE),
                        Component.translatable(TRADE_WITH_KILTON_DESCRIPTION),
                        (ResourceLocation) null, AdvancementType.TASK, true, true, false)
                .addCriterion("trade_with_kilton", COTWTradeTrigger.TriggerInstance.tradedWithVillager(EntityPredicate.Builder.entity().of(EntityInit.KILTON.get())))
                .save(saver, COTWCommon.getResourceLocation("adventure/trade_with_kilton"), existingFileHelper);

    }

    private static Criterion<PlayerInteractTrigger.TriggerInstance> kassMusicTrigger(TagKey<Item> musicDiscs) {
        return PlayerInteractTrigger.TriggerInstance.itemUsedOnEntity(
                ItemPredicate.Builder.item().of(musicDiscs),
                Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().of(EntityInit.KASS.get()))));
    }

    private static Criterion<PlayerInteractTrigger.TriggerInstance> kassMusicTriggerInBiome(HolderGetter<Biome> biomes, TagKey<Item> musicDiscs) {
        return PlayerInteractTrigger.TriggerInstance.itemUsedOnEntity(
                ItemPredicate.Builder.item().of(musicDiscs),
                Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().of(EntityInit.KASS.get()).located(LocationPredicate.Builder.inBiome(biomes.getOrThrow(Biomes.MEADOW))))));
    }

    private static Criterion<PlayerInteractTrigger.TriggerInstance> kassMusicTriggerInBiome(HolderGetter<Biome> biomes, Item musicDisc) {
        return PlayerInteractTrigger.TriggerInstance.itemUsedOnEntity(
                ItemPredicate.Builder.item().of(musicDisc),
                Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().of(EntityInit.KASS.get()).located(LocationPredicate.Builder.inBiome(biomes.getOrThrow(Biomes.MEADOW))))));
    }
}
