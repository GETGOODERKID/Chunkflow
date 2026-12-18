package dev.chunkflow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.particle.ParticlesMode;

/**
 * Reversible low-overhead preset using vanilla's public graphics options.
 * Every changed option is captured and restored when the preset is disabled.
 */
public final class PerformancePreset {
    private static boolean enabled;

    private static CloudRenderMode previousCloudMode;
    private static Boolean previousEntityShadows;
    private static Integer previousBiomeBlend;
    private static ParticlesMode previousParticles;

    private PerformancePreset() {
    }

    public static void initialize() {
        enabled = false;
        previousCloudMode = null;
        previousEntityShadows = null;
        previousBiomeBlend = null;
        previousParticles = null;
    }

    public static boolean toggle(MinecraftClient client) {
        if (client == null) {
            return enabled;
        }

        if (!enabled) {
            previousCloudMode = client.options.getCloudRenderMode().getValue();
            previousEntityShadows = client.options.getEntityShadows().getValue();
            previousBiomeBlend = client.options.getBiomeBlendRadius().getValue();
            previousParticles = client.options.getParticles().getValue();

            client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            client.options.getEntityShadows().setValue(false);
            client.options.getBiomeBlendRadius().setValue(0);
            client.options.getParticles().setValue(ParticlesMode.MINIMAL);
            enabled = true;
        } else {
            if (previousCloudMode != null) {
                client.options.getCloudRenderMode().setValue(previousCloudMode);
            }
            if (previousEntityShadows != null) {
                client.options.getEntityShadows().setValue(previousEntityShadows);
            }
            if (previousBiomeBlend != null) {
                client.options.getBiomeBlendRadius().setValue(previousBiomeBlend);
            }
            if (previousParticles != null) {
                client.options.getParticles().setValue(previousParticles);
            }

            previousCloudMode = null;
            previousEntityShadows = null;
            previousBiomeBlend = null;
            previousParticles = null;
            enabled = false;
        }

        return enabled;
    }

    public static boolean isEnabled() {
        return enabled;
    }
}
