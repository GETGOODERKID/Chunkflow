package dev.chunkflow.mixin;

import dev.chunkflow.ChunkFlowClient;
import dev.chunkflow.ChunkFlowConfig;
import dev.chunkflow.ChunkFlowStats;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.DebugHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(DebugHud.class)
public abstract class DebugHudMixin {
    @Inject(method = "drawText", at = @At("HEAD"))
    private void chunkflow$addDebugInfo(DrawContext context, List<String> lines, boolean left, CallbackInfo ci) {
        if (!left) return;

        String version = FabricLoader.getInstance()
                .getModContainer(ChunkFlowClient.MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
        ChunkFlowStats.Snapshot stats = ChunkFlowStats.snapshot();

        lines.add(0, "§cChunkFlow alpha " + version);
        lines.add(1, entityLine(stats));
        lines.add(2, "§7Block entities: §f" + (ChunkFlowConfig.blockEntityDistanceCulling
                ? stats.distantBlockEntities() + " culled/s" : "OFF")
                + " §8| §7Particles: §f" + (ChunkFlowConfig.particleDistanceCulling
                ? stats.distantParticles() + " skipped/s" : "OFF"));
        lines.add(3, chunkLine(stats));
    }

    private static String entityLine(ChunkFlowStats.Snapshot stats) {
        String distance = ChunkFlowConfig.entityDistanceCulling
                ? stats.distantEntities() + " distance-culled/s" : "distance OFF";
        String occlusion = ChunkFlowConfig.entityOcclusionCulling
                ? stats.occludedEntities() + " occlusion-culled/s" : "occlusion OFF";
        return "§7Entities: §f" + distance + " §8| §f" + occlusion;
    }

    private static String chunkLine(ChunkFlowStats.Snapshot stats) {
        if (!ChunkFlowConfig.adaptiveChunkUploads) {
            return "§7Chunk uploads: §fadaptive pacing OFF";
        }
        return "§7Chunk meshes: §f" + stats.chunkUploads() + " uploaded/s"
                + " §8| §f" + stats.pendingChunkUploads() + " waiting"
                + (stats.lastUploadBudget() > 0 ? " §8| §f" + stats.lastUploadBudget() + "/frame cap" : "");
    }
}
