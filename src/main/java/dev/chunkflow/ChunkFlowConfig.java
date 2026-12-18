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

    public static boolean entityOcclusionCulling = true;
    public static boolean entityDistanceCulling = true;
    public static int entityMaxDistance = 128;
    public static boolean blockEntityDistanceCulling = true;
    public static int blockEntityMaxDistance = 48;
    public static int occlusionCheckInterval = 5;

    private ChunkFlowConfig() {}

    public static void load() {
        Properties p = new Properties();
        if (Files.exists(PATH)) {
            try (Reader r = Files.newBufferedReader(PATH)) {
                p.load(r);
                entityOcclusionCulling = Boolean.parseBoolean(p.getProperty("entityOcclusionCulling", "true"));
                entityDistanceCulling = Boolean.parseBoolean(p.getProperty("entityDistanceCulling", "true"));
                entityMaxDistance = clamp(p.getProperty("entityMaxDistance"), 128, 64, 192);
                blockEntityDistanceCulling = Boolean.parseBoolean(p.getProperty("blockEntityDistanceCulling", "true"));
                blockEntityMaxDistance = clamp(p.getProperty("blockEntityMaxDistance"), 48, 16, 128);
                occlusionCheckInterval = clamp(p.getProperty("occlusionCheckInterval"), 5, 1, 20);
            } catch (IOException e) {
                ChunkFlowClient.LOGGER.warn("Could not read ChunkFlow config", e);
            }
        } else {
            save();
        }
    }

    private static int clamp(String value, int fallback, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(value)));
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("entityOcclusionCulling", Boolean.toString(entityOcclusionCulling));
        p.setProperty("entityDistanceCulling", Boolean.toString(entityDistanceCulling));
        p.setProperty("entityMaxDistance", Integer.toString(entityMaxDistance));
        p.setProperty("blockEntityDistanceCulling", Boolean.toString(blockEntityDistanceCulling));
        p.setProperty("blockEntityMaxDistance", Integer.toString(blockEntityMaxDistance));
        p.setProperty("occlusionCheckInterval", Integer.toString(occlusionCheckInterval));
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer w = Files.newBufferedWriter(PATH)) {
                p.store(w, "ChunkFlow client configuration");
            }
        } catch (IOException e) {
            ChunkFlowClient.LOGGER.warn("Could not save ChunkFlow config", e);
        }
    }
}
