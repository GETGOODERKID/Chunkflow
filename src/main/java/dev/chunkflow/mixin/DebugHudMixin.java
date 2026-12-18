package dev.chunkflow.mixin;

import dev.chunkflow.ChunkFlowClient;
import dev.chunkflow.ChunkFlowConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.DebugHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

@Mixin(DebugHud.class)
public abstract class DebugHudMixin {
    @Inject(method = "drawText", at = @At("HEAD"))
    private void chunkflow$addDebugInfo(DrawContext context, List<String> lines, boolean left, CallbackInfo ci) {
        if (!left) {
            return;
        }

        String version = FabricLoader.getInstance()
                .getModContainer(ChunkFlowClient.MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");

        lines.add(0, "§cChunkFlow alpha." + version);
        lines.add(1, "§7Working: §f" + getActiveFeatures());
    }

    private static String getActiveFeatures() {
        List<String> active = new ArrayList<>();
        if (ChunkFlowConfig.entityDistanceCulling) active.add("entity distance culling");
        if (ChunkFlowConfig.entityOcclusionCulling) active.add("experimental entity occlusion");
        if (ChunkFlowConfig.blockEntityDistanceCulling) active.add("block-entity culling");
        if (ChunkFlowConfig.particleDistanceCulling) active.add("particle culling");
        if (ChunkFlowConfig.adaptiveChunkUploads) active.add("adaptive chunk uploads");

        if (active.isEmpty()) {
            return "idle (all ChunkFlow features are disabled)";
        }

        StringJoiner joiner = new StringJoiner(", ");
        for (String feature : active) {
            joiner.add(feature);
        }
        return joiner.toString();
    }
}
