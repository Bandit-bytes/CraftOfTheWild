package com.Thelnfamous1.craft_of_the_wild.init;

import com.Thelnfamous1.craft_of_the_wild.Constants;
import com.Thelnfamous1.craft_of_the_wild.criterion.COTWTradeTrigger;
import com.Thelnfamous1.craft_of_the_wild.criterion.KilledCountTrigger;
import com.Thelnfamous1.craft_of_the_wild.registration.RegistrationProvider;
import com.Thelnfamous1.craft_of_the_wild.registration.RegistryObject;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;

public class CriterionInit {
    public static final RegistrationProvider<CriterionTrigger<?>> TRIGGER_TYPES = RegistrationProvider.get(Registries.TRIGGER_TYPE, Constants.MODID);

    public static final RegistryObject<KilledCountTrigger> PLAYER_KILLED_ENTITY_COUNT = TRIGGER_TYPES.register("player_killed_entity_count", KilledCountTrigger::new);
    public static final RegistryObject<COTWTradeTrigger> TRADE = TRIGGER_TYPES.register("villager_trade", COTWTradeTrigger::new);

    public static void loadClass() {
    }
}
