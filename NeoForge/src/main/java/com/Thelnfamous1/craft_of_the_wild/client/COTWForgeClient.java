package com.Thelnfamous1.craft_of_the_wild.client;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

public class COTWForgeClient {

    public static void init(IEventBus modEventBus) {
        COTWCommonClient.init();
        modEventBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> COTWCommonClient.registerModelLayers(event::registerLayerDefinition));
        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> COTWCommonClient.registerRenderers(event::registerEntityRenderer));
        modEventBus.addListener((EntityRenderersEvent.AddLayers event) -> {
            COTWCommonClient.addEntityRenderLayers((et) -> event.getRenderer(et) instanceof LivingEntityRenderer<?, ?> renderer ? renderer : null, LivingEntityRenderer::addLayer, event.getContext());
        });
        modEventBus.addListener((RegisterColorHandlersEvent.Item event) -> COTWCommonClient.registerColorHandlers(event::register));
        modEventBus.addListener((FMLCommonSetupEvent event) -> {
            event.enqueueWork(COTWCommonClient::setup);
            event.enqueueWork(() -> COTWCommonClient.registerItemModelProperties(ItemProperties::register));
        });
        modEventBus.addListener((RegisterParticleProvidersEvent event) -> COTWCommonClient.registerParticles(((particleType, particleProvider) ->
                event.registerSpriteSet(particleType, sprites -> particleProvider))));
        modEventBus.addListener((RegisterColorHandlersEvent.Item event) -> {
            COTWCommonClient.registerItemColors(event::register);
        });
    }

}
