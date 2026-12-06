package com.Thelnfamous1.craft_of_the_wild.init;

import com.Thelnfamous1.craft_of_the_wild.COTWCommon;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.decoration.PaintingVariant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Painting variants are a datapack registry since 1.21, so the mod's paintings are generated as data from {@link #bootstrap}.
 * Sizes are in blocks; each painting's texture is {@code textures/painting/<name>.png}.
 */
public class PaintingVariantInit {
    private static final List<Painting> PAINTINGS = new ArrayList<>();

    public record Painting(ResourceKey<PaintingVariant> key, int width, int height, String author) {
    }

    public static final ResourceKey<PaintingVariant> COOKIE_RECIPE = register("cookie_recipe", 2, 3, "backupcup");
    public static final ResourceKey<PaintingVariant> EGG_PUDDING_RECIPE = register("egg_pudding_recipe", 2, 3, "backupcup");
    public static final ResourceKey<PaintingVariant> PUMPKIN_PIE_RECIPE = register("pumpkin_pie_recipe", 2, 3, "backupcup");
    public static final ResourceKey<PaintingVariant> STABLES_SIGN = register("stables_sign", 3, 2, "backupcup");

    private static ResourceKey<PaintingVariant> register(String name, int width, int height, String author) {
        ResourceKey<PaintingVariant> key = ResourceKey.create(Registries.PAINTING_VARIANT, COTWCommon.getResourceLocation(name));
        PAINTINGS.add(new Painting(key, width, height, author));
        return key;
    }

    public static List<Painting> getPaintings() {
        return Collections.unmodifiableList(PAINTINGS);
    }

    public static void bootstrap(BootstrapContext<PaintingVariant> context) {
        for (Painting painting : PAINTINGS) {
            context.register(painting.key(), new PaintingVariant(painting.width(), painting.height(), painting.key().location()));
        }
    }

    public static void loadClass() {
    }
}
