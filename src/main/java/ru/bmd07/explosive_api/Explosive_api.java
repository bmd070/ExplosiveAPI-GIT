package ru.bmd07.explosive_api;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;
import ru.bmd07.explosive_api.internal.ConfigWorker;
import ru.bmd07.explosive_api.init.Config;
import ru.bmd07.explosive_api.internal.*;
import ru.bmd07.explosive_api.server_packets.*;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Explosive_api.MODID)
public class Explosive_api {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "explosive_api";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public Explosive_api(IEventBus modEventBus, ModContainer modContainer) {
        // Register Config
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        modEventBus.register(ConfigWorker.class);
        // Register Commands
        NeoForge.EVENT_BUS.addListener(CommandsExplosive::register);
        // Register Updater
        if (FMLEnvironment.dist == Dist.CLIENT) {
            NeoForge.EVENT_BUS.register(new GunpowderUpdater());
        }
        // Register Counter
        NeoForge.EVENT_BUS.register(new GunpowderCounter());

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);
        // Register payloads
        modEventBus.addListener(this::registerPayloads);
        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (Explosive_api) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // Setup code
        LOGGER.info("ExplosiveAPI initialized in game");
    }

    // Just checker
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("ExplosiveAPI initialized on server");
    }

    // Register payloads for client
    private void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                SyncMapPayload.TYPE,
                SyncMapPayload.STREAM_CODEC,
                SyncMapPayload::handle
        );
    }

}
