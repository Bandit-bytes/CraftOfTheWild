package com.Thelnfamous1.craft_of_the_wild.platform.services;

import com.Thelnfamous1.craft_of_the_wild.entity.COTWMultipartEntity;
import com.Thelnfamous1.craft_of_the_wild.entity.PartEntityController;
import com.Thelnfamous1.craft_of_the_wild.network.CircleParticlesPayload;
import com.Thelnfamous1.craft_of_the_wild.network.SyncDisguiseEffectCooldownsPayload;
import com.Thelnfamous1.craft_of_the_wild.network.SyncSaddlePayload;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public interface IPlatformHelper {

    /**
     * Gets the name of the current platform
     *
     * @return The name of the current platform.
     */
    String getPlatformName();

    /**
     * Checks if a mod with the given id is loaded.
     *
     * @param modId The mod to check if it is loaded.
     * @return True if the mod is loaded, false otherwise.
     */
    boolean isModLoaded(String modId);

    /**
     * Check if the game is currently in a development environment.
     *
     * @return True if in a development environment, false otherwise.
     */
    boolean isDevelopmentEnvironment();

    /**
     * Gets the name of the environment type as a string.
     *
     * @return The name of the environment type.
     */
    default String getEnvironmentName() {

        return isDevelopmentEnvironment() ? "development" : "production";
    }

    <P extends LivingEntity & COTWMultipartEntity> PartEntityController<P, ? extends Entity> makePartEntityController(P parent, PartEntityController.PartTicker<P, Entity> partTicker, PartEntityController.PartResizer<P> partResizer, PartEntityController.PartInfo... partInfos);

    boolean canEntityGrief(Level level, Entity entity);

    void sendToAllPlayers(CustomPacketPayload payload);

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    /** Sends to every player tracking the entity, and to the entity itself if it is a player and includeSelf is set. */
    void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload, boolean includeSelf);

    default <T extends ParticleOptions> void sendCircleParticlesPacket(T particle, double x, double y, double z, double xZRadius, int count) {
        this.sendToAllPlayers(new CircleParticlesPayload(particle, x, y, z, xZRadius, count));
    }

    void onFinalizeSpawn(Mob mob, ServerLevelAccessor level, DifficultyInstance currentDifficultyAt, MobSpawnType spawnType, SpawnGroupData spawnGroupData);

    default void sendSyncDisguiseEffectPacket(Entity entity, Map<Holder<MobEffect>, Integer> disguiseEffectCooldowns) {
        this.sendToPlayersTrackingEntity(entity, new SyncDisguiseEffectCooldownsPayload(entity.getId(), disguiseEffectCooldowns), true);
    }

    boolean hasCharmEquipped(LivingEntity entity, Item item, String charmSlotId);

    default void sendSyncSaddlePacket(@Nullable ServerPlayer player, Entity entity, ItemStack saddle) {
        SyncSaddlePayload payload = new SyncSaddlePayload(entity.getId(), saddle);
        if (player != null) {
            this.sendToPlayer(player, payload);
        } else {
            this.sendToPlayersTrackingEntity(entity, payload, false);
        }
    }

    default void sendSyncSaddlePacket(Entity entity, ItemStack saddle){
        this.sendSyncSaddlePacket(null, entity, saddle);
    }
}