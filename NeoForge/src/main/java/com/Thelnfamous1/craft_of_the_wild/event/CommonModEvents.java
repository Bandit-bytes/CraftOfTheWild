package com.Thelnfamous1.craft_of_the_wild.event;

import com.Thelnfamous1.craft_of_the_wild.COTWCommon;
import com.Thelnfamous1.craft_of_the_wild.Constants;
import com.Thelnfamous1.craft_of_the_wild.entity.talus.*;
import com.Thelnfamous1.craft_of_the_wild.init.EntityInit;
import com.Thelnfamous1.craft_of_the_wild.network.COTWForgeNetwork;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD, modid = Constants.MODID)
public class CommonModEvents {


    @SubscribeEvent
    static void attribs(EntityAttributeCreationEvent e) {
        EntityInit.attributeSuppliers.forEach(p -> e.put(p.entityTypeSupplier().get(), p.factory().get().build()));
    }

    @SubscribeEvent
    static void commonSetup(FMLCommonSetupEvent event){
        event.enqueueWork(COTWCommon::registerSpawnEggs);
    }

    @SubscribeEvent
    static void registerPayloads(RegisterPayloadHandlersEvent event){
        COTWForgeNetwork.register(event);
    }

    @SubscribeEvent
    static void onSpawnPlacementRegistration(RegisterSpawnPlacementsEvent event){
        event.register(EntityInit.STONE_TALUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                StoneTalus::checkStoneTalusSpawnRules, RegisterSpawnPlacementsEvent.Operation.OR);
        event.register(EntityInit.FROST_TALUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                FrostTalus::checkFrostTalusSpawnRules, RegisterSpawnPlacementsEvent.Operation.OR);
        event.register(EntityInit.IGNEO_TALUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                IgneoTalus::checkIgneoTalusSpawnRules, RegisterSpawnPlacementsEvent.Operation.OR);
        event.register(EntityInit.STONE_TALUS_RARE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                StoneTalusRare::checkRareTalusSpawnRules, RegisterSpawnPlacementsEvent.Operation.OR);
        event.register(EntityInit.STONE_TALUS_LUMINOUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                StoneTalusLuminous::checkLuminousTalusSpawnRules, RegisterSpawnPlacementsEvent.Operation.OR);
    }
}
