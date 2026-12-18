package dev.chunkflow;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Small dependency-free configuration foundation.
 *
 * Feature switches will be connected as their implementations are added.
 */
public final class ChunkFlowConfig {
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("chunkflow.properties");

    public static boolean startupInfo = true;

    private ChunkFlowConfig() {
    }

    public static void load() {
        Properties properties = new Properties();

        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                properties.load(reader);
                startupInfo = Boolean.parseBoolean(
                        properties.getProperty("startupInfo", Boolean.toString(startupInfo))
                );
            } catch (IOException exception) {
                ChunkFlowClient.LOGGER.warn("Could not read ChunkFlow configuration.", exception);
            }
        } else {
            save();
        }

        if (startupInfo) {
            ChunkFlowClient.LOGGER.info(
                    "Config loaded. Sodium compatibility mode: {}",
                    ChunkFlowClient.isSodiumLoaded() ? "available" : "vanilla renderer"
            );
        }
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty("startupInfo", Boolean.toString(startupInfo));

        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                properties.store(writer, "ChunkFlow client configuration");
            }
        } catch (IOException exception) {
            ChunkFlowClient.LOGGER.warn("Could not save ChunkFlow configuration.", exception);
        }
    }
}
