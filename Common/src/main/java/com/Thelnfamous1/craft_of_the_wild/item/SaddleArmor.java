package com.Thelnfamous1.craft_of_the_wild.item;

import com.Thelnfamous1.craft_of_the_wild.COTWCommon;
import net.minecraft.resources.ResourceLocation;

public interface SaddleArmor {
    ResourceLocation SADDLE_ARMOR_MODIFIER_ID = COTWCommon.getResourceLocation("saddle_armor");

    int getProtection();
}
