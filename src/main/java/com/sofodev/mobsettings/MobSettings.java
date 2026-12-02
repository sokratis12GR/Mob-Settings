package com.sofodev.mobsettings;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@Mod(MobSettings.MODID)
public final class MobSettings {
    public static final String MODID = "mobsettings";

    public MobSettings(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.LOCAL, MSConfig.SPEC, MODID + "-common.toml");
        modBus.addListener(ModConfigEvent.Loading.class, MSConfig::upgrade);
        modBus.addListener(ModConfigEvent.Reloading.class, MSConfig::upgrade);
        modBus.addListener(ModConfigEvent.Reloading.class, event -> MobLookups.clearCache());
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, event -> {
            // Fired with no player after /reload, which can change loot tables and biomes.
            if (event.getPlayer() == null) MobLookups.clearCache();
        });
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> {
            MobLookups.clearCache();
            MobNetwork.clearCooldowns();
        });
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, event -> MobNetwork.forget(event.getEntity()));
        NeoForge.EVENT_BUS.addListener(MobDrops::onLivingDrops);
        NeoForge.EVENT_BUS.addListener(MobAttributes::onEntityJoinLevel);
        // After attributes, so a mob's data is merged over what they set.
        NeoForge.EVENT_BUS.addListener(MobSpawnData::onEntityJoinLevel);
        // Lowest priority so the multiplier also covers experience other mods add through this event.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, MobExperience::onExperienceDrop);
        NeoForge.EVENT_BUS.addListener(MobDamage::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(MobDespawn::onMobDespawn);
        NeoForge.EVENT_BUS.addListener(MobSpawnLight::onFinalizeSpawn);
        NeoForge.EVENT_BUS.addListener(MobSpawns::onFinalizeSpawn);
        // Low priority so a spawn another listener cancels isn't given data.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, MobSpawnData::onFinalizeSpawn);
        // Low priority so dimension rules also see spawns other mods add through this event.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, MobSpawns::onPotentialSpawns);
        // Low priority so a result set by another mod is left alone.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, MobSpawns::onSpawnPlacementCheck);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, MobSpawns::onPositionCheck);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, MobSpawns::onSpawnClusterSize);
        NeoForge.EVENT_BUS.addListener(MobSettingsCommand::register);
        NeoForge.EVENT_BUS.addListener(MobSpawnsCommand::register);
        NeoForge.EVENT_BUS.addListener(MobInspectCommand::register);
        modBus.addListener(MobNetwork::register);
        MobSpawns.register(modBus);
    }
}
