package com.Thelnfamous1.craft_of_the_wild;

import com.Thelnfamous1.craft_of_the_wild.client.COTWForgeClient;
import com.Thelnfamous1.craft_of_the_wild.datagen.*;
import com.Thelnfamous1.craft_of_the_wild.duck.SaddleEquipper;
import com.Thelnfamous1.craft_of_the_wild.entity.trader.Beedle;
import com.Thelnfamous1.craft_of_the_wild.init.DamageTypeInit;
import com.Thelnfamous1.craft_of_the_wild.init.DispenseItemBehaviorInit;
import com.Thelnfamous1.craft_of_the_wild.init.JukeboxSongInit;
import com.Thelnfamous1.craft_of_the_wild.init.PaintingVariantInit;
import com.Thelnfamous1.craft_of_the_wild.init.WorldGenInit;
import com.Thelnfamous1.craft_of_the_wild.platform.Services;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Mod(Constants.MODID)
public class COTWForge {

    public COTWForge(IEventBus modEventBus) {
        COTWCommon.init();
        if(FMLEnvironment.dist == Dist.CLIENT){
            COTWForgeClient.init(modEventBus);
        }
        modEventBus.addListener(COTWForge::onLoadComplete);
        modEventBus.addListener(COTWForge::onGatherData);
        // Lets Beedle keep sleeping without a bed
        NeoForge.EVENT_BUS.addListener((CanContinueSleepingEvent event) -> {
            if(event.getEntity() instanceof Beedle){
                event.setContinueSleeping(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.StartTracking event) -> {
            Entity target = event.getTarget();
            if(target instanceof SaddleEquipper saddleEquipper){
                Services.PLATFORM.sendSyncSaddlePacket((ServerPlayer) event.getEntity(), target, saddleEquipper.craft_of_the_wild$getSaddle());
            }
        });
    }

    private static void onLoadComplete(FMLLoadCompleteEvent event){
        event.enqueueWork(DispenseItemBehaviorInit::bootstrap);
    }

    private static void onGatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        boolean includeServer = event.includeServer();
        boolean includeClient = event.includeClient();

        // The mod's datapack registry entries; providers that look them up, such as tags, use the lookup that includes them
        DatapackBuiltinEntriesProvider datapackEntries = generator.addProvider(includeServer,
                new DatapackBuiltinEntriesProvider(packOutput, event.getLookupProvider(), createRegistrySetBuilder(), Set.of(Constants.MODID)));
        CompletableFuture<HolderLookup.Provider> lookupProvider = datapackEntries.getRegistryProvider();

        generator.addProvider(includeServer, new ModRecipeProvider(packOutput, lookupProvider));
        generator.addProvider(includeServer, new ModLootTableProvider(packOutput, lookupProvider));
        generator.addProvider(includeServer, new ModSoundProvider(packOutput, existingFileHelper));
        generator.addProvider(includeServer, new ModTagProvider.BlockTagsProvider(packOutput, lookupProvider, existingFileHelper));
        generator.addProvider(includeServer, new ModTagProvider.ItemTags(packOutput, lookupProvider, existingFileHelper));
        generator.addProvider(includeClient, new ModItemModelProvider(packOutput, existingFileHelper));
        generator.addProvider(includeClient, new ModBlockStateProvider(packOutput, existingFileHelper));
        generator.addProvider(includeClient, new ModLangProvider(packOutput));
        generator.addProvider(includeServer, new ModTagProvider.COTWBiomeTags(packOutput, lookupProvider, existingFileHelper));
        generator.addProvider(includeServer, new ModAdvancementProvider(packOutput, lookupProvider, existingFileHelper));
        generator.addProvider(includeServer, new ModPaintingVariantTagsProvider(packOutput, lookupProvider, existingFileHelper));
        generator.addProvider(includeServer, new ModTagProvider.EntityTags(packOutput, lookupProvider, existingFileHelper));
        generator.addProvider(includeServer, new ModTagProvider.ModFluidTags(packOutput, lookupProvider, existingFileHelper));
        generator.addProvider(includeServer, new ModTagProvider.DamageTypes(packOutput, lookupProvider, existingFileHelper));
    }

    private static RegistrySetBuilder createRegistrySetBuilder() {
        return new RegistrySetBuilder()
                .add(Registries.DAMAGE_TYPE, DamageTypeInit::bootstrap)
                .add(Registries.JUKEBOX_SONG, JukeboxSongInit::bootstrap)
                .add(Registries.PAINTING_VARIANT, PaintingVariantInit::bootstrap)
                .add(Registries.CONFIGURED_FEATURE, WorldGenInit::configuredFeature)
                .add(Registries.PLACED_FEATURE, WorldGenInit::placedFeatures)
                .add(Registries.TEMPLATE_POOL, WorldGenInit::templatePools)
                .add(Registries.STRUCTURE, WorldGenInit::structures)
                .add(Registries.STRUCTURE_SET, WorldGenInit::structureSets);
    }
}
