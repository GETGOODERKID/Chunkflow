package dev.chunkflow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client entrypoint for ChunkFlow.
 *
 * Sodium is deliberately optional. ChunkFlow detects it at runtime and must
 * remain loadable when Sodium is absent.
 */
public final class ChunkFlowClient implements ClientModInitializer {
    public static final String MOD_ID = "chunkflow";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static boolean sodiumLoaded;

    @Override
    public void onInitializeClient() {
        sodiumLoaded = FabricLoader.getInstance().isModLoaded("sodium");

        LOGGER.info("ChunkFlow initialized for Minecraft 1.21.11.");
        LOGGER.info("Sodium detected: {}", sodiumLoaded);

        ChunkFlowConfig.load();
    }

    public static boolean isSodiumLoaded() {
        return sodiumLoaded;
    }
}
