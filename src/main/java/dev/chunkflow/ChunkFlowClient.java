package dev.chunkflow;

import com.mojang.blaze3d.platform.InputUtil;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client entrypoint. Sodium remains optional; no Sodium classes are linked.
 */
public final class ChunkFlowClient implements ClientModInitializer {
    public static final String MOD_ID = "chunkflow";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static boolean sodiumLoaded;
    private static KeyBinding particleToggleKey;
    private static KeyBinding presetToggleKey;

    @Override
    public void onInitializeClient() {
        sodiumLoaded = FabricLoader.getInstance().isModLoaded("sodium");
        ChunkFlowConfig.load();
        ParticleOptimizer.initialize();
        PerformancePreset.initialize();

        KeyBinding.Category category = KeyBinding.Category.create(
                Identifier.of(MOD_ID, "main")
        );

        particleToggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.chunkflow.toggle_reduced_particles",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                category
        ));

        presetToggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.chunkflow.toggle_performance_preset",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (particleToggleKey.wasPressed()) {
                boolean enabled = ParticleOptimizer.toggle(client);
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("ChunkFlow: Reduced particles " + (enabled ? "ON" : "OFF")),
                            true
                    );
                }
            }

            while (presetToggleKey.wasPressed()) {
                boolean enabled = PerformancePreset.toggle(client);
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("ChunkFlow: Performance preset " + (enabled ? "ON" : "OFF")),
                            true
                    );
                }
            }
        });

        LOGGER.info("ChunkFlow initialized. Sodium detected: {}", sodiumLoaded);
    }

    public static boolean isSodiumLoaded() {
        return sodiumLoaded;
    }
}
