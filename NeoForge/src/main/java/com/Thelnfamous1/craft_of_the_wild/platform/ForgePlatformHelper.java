package com.Thelnfamous1.craft_of_the_wild.platform;

import com.Thelnfamous1.craft_of_the_wild.Constants;
import com.Thelnfamous1.craft_of_the_wild.compat.CuriosCompat;
import com.Thelnfamous1.craft_of_the_wild.entity.COTWForgePartEntity;
import com.Thelnfamous1.craft_of_the_wild.entity.COTWMultipartEntity;
import com.Thelnfamous1.craft_of_the_wild.entity.PartEntityController;
import com.Thelnfamous1.craft_of_the_wild.platform.services.IPlatformHelper;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.network.PacketDistributor;


public class ForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {

        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return !FMLLoader.isProduction();
    }

    @Override
    public <P extends LivingEntity & COTWMultipartEntity> PartEntityController<P, ? extends Entity> makePartEntityController(P parent, PartEntityController.PartTicker<P, Entity> partTicker, PartEntityController.PartResizer<P> partResizer, PartEntityController.PartInfo... partInfos) {
        PartEntityController.Builder<P, COTWForgePartEntity<P>> builder = new PartEntityController.Builder<P, COTWForgePartEntity<P>>(parent)
                .useNameProvider(COTWForgePartEntity::getPartName);
        for(PartEntityController.PartInfo partInfo : partInfos){
            builder.addPart(new COTWForgePartEntity<>(parent, partInfo, partResizer), partInfo);
        }
        builder.universalTicker(COTWForgePartEntity.typedPartTicker(partTicker));
        return builder.build();
    }

    @Override
    public boolean canEntityGrief(Level level, Entity entity) {
        return EventHooks.canEntityGrief(level, entity);
    }

    @Override
    public void sendToAllPlayers(CustomPacketPayload payload) {
        PacketDistributor.sendToAllPlayers(payload);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    @Override
    public void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload, boolean includeSelf) {
        if (includeSelf) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, payload);
        } else {
            PacketDistributor.sendToPlayersTrackingEntity(entity, payload);
        }
    }

    @Override
    public void onFinalizeSpawn(Mob mob, ServerLevelAccessor level, DifficultyInstance currentDifficultyAt, MobSpawnType spawnType, SpawnGroupData spawnGroupData) {
        EventHooks.finalizeMobSpawn(mob, level, currentDifficultyAt, spawnType, spawnGroupData);
    }

    @Override
    public boolean hasCharmEquipped(LivingEntity entity, Item item, String charmSlotId) {
        if(isModLoaded(Constants.CURIOS_MODID)){
            return CuriosCompat.hasCharmEquipped(entity, item, charmSlotId);
        }
        return false;
    }
}
