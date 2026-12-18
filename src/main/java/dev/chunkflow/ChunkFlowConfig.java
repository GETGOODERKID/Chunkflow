package dev.chunkflow;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ChunkFlowConfig {
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("chunkflow.properties");
    private static final int CONFIG_VERSION = 5;

    public static boolean entityOcclusionCulling = false;
    public static boolean entityDistanceCulling = true;
    public static boolean blockEntityDistanceCulling = true;
    public static boolean particleDistanceCulling = true;
    public static boolean leafFaceCulling = true;
    public static boolean adaptiveChunkUploads = true;

    public static int entityMaxDistance = 128;
    public static int blockEntityMaxDistance = 48;
    public static int particleMaxDistance = 64;

    private ChunkFlowConfig() {}

    public static void load() {
        Properties properties = new Properties();
        if (!Files.exists(PATH)) {
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(PATH)) {
            properties.load(reader);
            int storedVersion = clamp(properties.getProperty("configVersion"), 0, 0, CONFIG_VERSION);
            entityOcclusionCulling = Boolean.parseBoolean(properties.getProperty("entityOcclusionCulling", "false"));
            entityDistanceCulling = Boolean.parseBoolean(properties.getProperty("entityDistanceCulling", "true"));
            entityMaxDistance = clamp(properties.getProperty("entityMaxDistance"), 128, 64, 192);
            blockEntityDistanceCulling = Boolean.parseBoolean(properties.getProperty("blockEntityDistanceCulling", "true"));
            blockEntityMaxDistance = clamp(properties.getProperty("blockEntityMaxDistance"), 48, 16, 128);
            particleDistanceCulling = Boolean.parseBoolean(properties.getProperty("particleDistanceCulling", "true"));
            particleMaxDistance = clamp(properties.getProperty("particleMaxDistance"), 64, 16, 128);
            leafFaceCulling = Boolean.parseBoolean(properties.getProperty("leafFaceCulling", "true"));
            adaptiveChunkUploads = Boolean.parseBoolean(properties.getProperty("adaptiveChunkUploads", "true"));

            // Version 5 removes the experimental Bura-style compile scheduler setting.
            // Preserve the remaining settings and rewrite the config without the obsolete key.
            if (storedVersion < CONFIG_VERSION) save();
        } catch (IOException exception) {
            ChunkFlowClient.LOGGER.warn("Could not read ChunkFlow config", exception);
        }
    }

    private static int clamp(String value, int fallback, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(value)));
        } catch (RuntimeException exception) {
            return fallback;
        }
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty("configVersion", Integer.toString(CONFIG_VERSION));
        properties.setProperty("entityOcclusionCulling", Boolean.toString(entityOcclusionCulling));
        properties.setProperty("entityDistanceCulling", Boolean.toString(entityDistanceCulling));
        properties.setProperty("entityMaxDistance", Integer.toString(entityMaxDistance));
        properties.setProperty("blockEntityDistanceCulling", Boolean.toString(blockEntityDistanceCulling));
        properties.setProperty("blockEntityMaxDistance", Integer.toString(blockEntityMaxDistance));
        properties.setProperty("particleDistanceCulling", Boolean.toString(particleDistanceCulling));
        properties.setProperty("particleMaxDistance", Integer.toString(particleMaxDistance));
        properties.setProperty("leafFaceCulling", Boolean.toString(leafFaceCulling));
        properties.setProperty("adaptiveChunkUploads", Boolean.toString(adaptiveChunkUploads));

        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH)) {
                properties.store(writer, "ChunkFlow client configuration");
            }
        } catch (IOException exception) {
            ChunkFlowClient.LOGGER.warn("Could not save ChunkFlow config", exception);
        }
    }
}
