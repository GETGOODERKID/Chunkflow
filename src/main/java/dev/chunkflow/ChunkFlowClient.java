package dev.chunkflow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChunkFlowClient implements ClientModInitializer {
    public static final String MOD_ID = "chunkflow";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static boolean sodiumLoaded;

    @Override
    public void onInitializeClient() {
        sodiumLoaded = FabricLoader.getInstance().isModLoaded("sodium");
        ChunkFlowConfig.load();
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            ChunkFlowCompileController.beginTick(client);
            ChunkFlowCompileQueue.drain(client);
        });
        LOGGER.info("ChunkFlow initialized. Sodium detected: {}", sodiumLoaded);
    }

    public static boolean isSodiumLoaded() {
        return sodiumLoaded;
    }
}
