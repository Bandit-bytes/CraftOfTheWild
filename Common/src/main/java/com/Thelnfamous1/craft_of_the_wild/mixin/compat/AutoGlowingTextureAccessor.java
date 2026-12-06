package com.Thelnfamous1.craft_of_the_wild.mixin.compat;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import software.bernie.geckolib.cache.texture.AutoGlowingTexture;

import java.util.function.BiFunction;

@Mixin(value = AutoGlowingTexture.class, remap = false)
public interface AutoGlowingTextureAccessor {

    /**
     * GeckoLib's glowing render type for a given emissive texture. The flag picks the outline variant, used for the
     * glowing effect; pass false for the normal one.
     */
    @Accessor("GLOWING_RENDER_TYPE")
    static BiFunction<ResourceLocation, Boolean, RenderType> craftofthewild$getGLOWING_RENDER_TYPE(){
        throw new AssertionError("AutoGlowingTexture mixin not applied!");
    }
}
