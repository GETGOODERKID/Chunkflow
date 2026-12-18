package dev.chunkflow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticlesMode;

/**
 * First working optimization: temporarily switches Minecraft's own particle
 * setting to MINIMAL. The user's previous setting is restored when disabled.
 *
 * This uses the vanilla option rather than replacing or deleting particle
 * systems, so it is compatible with both the vanilla renderer and Sodium.
 */
public final class ParticleOptimizer {
    private static boolean enabled;
    private static ParticlesMode previousMode;

    private ParticleOptimizer() {
    }

    public static void initialize() {
        enabled = false;
        previousMode = null;
    }

    public static boolean toggle(MinecraftClient client) {
        if (client == null) {
            return enabled;
        }

        if (!enabled) {
            previousMode = client.options.getParticles().getValue();
            client.options.getParticles().setValue(ParticlesMode.MINIMAL);
            enabled = true;
        } else {
            if (previousMode != null) {
                client.options.getParticles().setValue(previousMode);
            }
            previousMode = null;
            enabled = false;
        }

        return enabled;
    }

    public static boolean isEnabled() {
        return enabled;
    }
}
