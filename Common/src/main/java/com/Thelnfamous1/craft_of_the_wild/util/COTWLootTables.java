package com.Thelnfamous1.craft_of_the_wild.util;

import com.Thelnfamous1.craft_of_the_wild.COTWCommon;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public class COTWLootTables {

    public static final ResourceKey<LootTable> KASS_QUEST_FINISH = key("advancement_reward/kass_quest_finish");
    public static final ResourceKey<LootTable> DEFEAT_TWENTY_STONE_TALUS = key("advancement_reward/defeat_twenty_stone_talus");
    public static final ResourceKey<LootTable> STABLES_V1_MAIN = key("chests/stables/v1/main");
    public static final ResourceKey<LootTable> STABLES_V1_MUSIC_DISC = key("chests/stables/v1/music_disc");
    public static final ResourceKey<LootTable> STABLES_V1_BOX = key("chests/stables/v1/box");
    public static final ResourceKey<LootTable> STABLES_V2_MAIN = key("chests/stables/v2/main");
    public static final ResourceKey<LootTable> STABLES_V2_MUSIC_DISC = key("chests/stables/v2/music_disc");
    public static final ResourceKey<LootTable> STABLES_V2_BOX = key("chests/stables/v2/box");
    public static final ResourceKey<LootTable> STABLES_V3_MAIN = key("chests/stables/v3/main");
    public static final ResourceKey<LootTable> STABLES_V3_MUSIC_DISC = key("chests/stables/v3/music_disc");
    public static final ResourceKey<LootTable> STABLES_V3_BOX = key("chests/stables/v3/box");
    public static final ResourceKey<LootTable> STABLES_V4_MAIN = key("chests/stables/v4/main");
    public static final ResourceKey<LootTable> STABLES_V4_MUSIC_DISC = key("chests/stables/v4/music_disc");
    public static final ResourceKey<LootTable> STABLES_V4_BOX = key("chests/stables/v4/box");
    public static final ResourceKey<LootTable> STABLES_V4_WELL = key("chests/stables/v4/well");
    // SNOWY STABLES
    public static final ResourceKey<LootTable> STABLES_V1_SNOWY_MAIN = key("chests/stables/v1_snowy/main");
    public static final ResourceKey<LootTable> STABLES_V1_SNOWY_MUSIC_DISC = key("chests/stables/v1_snowy/music_disc");
    public static final ResourceKey<LootTable> STABLES_V1_SNOWY_BOX = key("chests/stables/v1_snowy/box");
    public static final ResourceKey<LootTable> STABLES_V2_SNOWY_MAIN = key("chests/stables/v2_snowy/main");
    public static final ResourceKey<LootTable> STABLES_V2_SNOWY_MUSIC_DISC = key("chests/stables/v2_snowy/music_disc");
    public static final ResourceKey<LootTable> STABLES_V2_SNOWY_BOX = key("chests/stables/v2_snowy/box");
    public static final ResourceKey<LootTable> STABLES_V3_SNOWY_MAIN = key("chests/stables/v3_snowy/main");
    public static final ResourceKey<LootTable> STABLES_V3_SNOWY_MUSIC_DISC = key("chests/stables/v3_snowy/music_disc");
    public static final ResourceKey<LootTable> STABLES_V3_SNOWY_BOX = key("chests/stables/v3_snowy/box");
    public static final ResourceKey<LootTable> STABLES_V4_SNOWY_MAIN = key("chests/stables/v4_snowy/main");
    public static final ResourceKey<LootTable> STABLES_V4_SNOWY_MUSIC_DISC = key("chests/stables/v4_snowy/music_disc");
    public static final ResourceKey<LootTable> STABLES_V4_SNOWY_BOX = key("chests/stables/v4_snowy/box");
    public static final ResourceKey<LootTable> STABLES_V4_SNOWY_WELL = key("chests/stables/v4_snowy/well");

    private static ResourceKey<LootTable> key(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, COTWCommon.getResourceLocation(path));
    }
}
