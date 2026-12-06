package com.Thelnfamous1.craft_of_the_wild.duck;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import org.jetbrains.annotations.Nullable;

/**
 * Lets a living entity replace its hitbox for a pose. LivingEntity#getDimensions is final since 1.20.5 and always gives
 * sleeping entities the vanilla sleeping hitbox, so LivingEntityMixin asks this first.
 */
public interface CustomDimensionsEntity {

    /** The dimensions to use instead of vanilla's, already scaled, or null to keep vanilla's. */
    @Nullable
    EntityDimensions craft_of_the_wild$getCustomDimensions(Pose pose);
}
